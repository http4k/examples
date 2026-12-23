package townsquare

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.eventually
import org.junit.jupiter.api.Test
import townsquare.domain.Direction.EAST
import townsquare.domain.Direction.NORTH
import townsquare.domain.Direction.SOUTH
import townsquare.domain.Direction.WEST
import townsquare.domain.Tile
import java.time.Duration

private val B2 = Tile.of("B2")
private val B3 = Tile.of("B3")
private val C2 = Tile.of("C2")
private val D2 = Tile.of("D2")

interface WalkingContract {
    val driver: TownsquareDriver

    @Test
    fun `a person who arrives stands on a spawn tile`() {
        val ann = driver.person("ann")

        ann.arrives()

        assertThat(ann.standsOn(), equalTo(B2))
    }

    @Test
    fun `a step moves a person one tile, and everyone in the square sees it`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()
        bob.arrives()

        assertThat(ann.steps(SOUTH), equalTo(Verdict.Accepted))

        eventually { assertThat(bob.sees(), equalTo(mapOf(ann.name to B3, bob.name to D2))) }
    }

    @Test
    fun `a wall refuses a step, and the person stays put`() {
        val ann = driver.person("ann")
        ann.arrives()

        assertThat(ann.steps(NORTH), equalTo(Verdict.Rejected("There is a wall that way")))
        assertThat(ann.standsOn(), equalTo(B2))
    }

    @Test
    fun `when two people go for the same tile, the second is told someone is already on it`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()
        bob.arrives()

        assertThat(bob.steps(WEST), equalTo(Verdict.Accepted))
        assertThat(ann.steps(EAST), equalTo(Verdict.Rejected("Someone is already on C2")))
        assertThat(ann.standsOn(), equalTo(B2))
    }

    @Test
    fun `a person who leaves frees their tile for the next to arrive`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()

        ann.leaves()
        bob.arrives()

        eventually { assertThat(bob.sees(), equalTo(mapOf(bob.name to B2))) }
    }

    @Test
    fun `a position lapses after thirty minutes standing still, and the tile is free for someone else`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()

        driver.tick(Duration.ofMinutes(31))
        bob.arrives()

        assertThat(ann.standsOn(), equalTo(null))
        assertThat(bob.standsOn(), equalTo(B2))
    }

    @Test
    fun `a person who arrives when every spawn tile is taken stands nowhere, and cannot step`() {
        listOf("ann", "bob").forEach { driver.person(it).arrives() }
        val cat = driver.person("cat")

        cat.arrives()

        assertThat(cat.standsOn(), equalTo(null))
        assertThat(cat.steps(SOUTH), equalTo(Verdict.Rejected("You are not standing anywhere")))
    }

    @Test
    fun `a person who arrives in a second tab keeps the tile they stand on`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()

        ann.arrives()
        bob.arrives()

        eventually { assertThat(bob.sees(), equalTo(mapOf(ann.name to B2, bob.name to D2))) }
    }

    @Test
    fun `a person who closes one of two tabs keeps the tile they stand on`() {
        val ann = driver.person("ann")
        ann.arrives()
        ann.arrives()

        ann.leaves()

        assertThat(ann.standsOn(), equalTo(B2))
    }

    @Test
    fun `each step renews a position, so a person who keeps walking keeps their tile`() {
        val ann = driver.person("ann")
        ann.arrives()

        driver.tick(Duration.ofMinutes(20))
        ann.steps(SOUTH)
        driver.tick(Duration.ofMinutes(20))

        assertThat(ann.standsOn(), equalTo(B3))
    }
}
