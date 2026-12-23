package townsquare

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.eventually
import org.junit.jupiter.api.Test
import townsquare.domain.Direction.EAST
import townsquare.domain.Direction.SOUTH
import townsquare.domain.Direction.WEST

interface NearbyContract {
    val driver: TownsquareDriver

    @Test
    fun `people within two tiles of each other see each other nearby`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()
        bob.arrives()

        eventually { assertThat(ann.seesNearby(), equalTo(setOf(bob.name))) }
        eventually { assertThat(bob.seesNearby(), equalTo(setOf(ann.name))) }
    }

    @Test
    fun `a person three tiles away is not nearby, and comes nearby as they walk back`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()
        bob.arrives()

        bob.steps(EAST)
        eventually { assertThat(ann.seesNearby(), equalTo(emptySet())) }

        bob.steps(WEST)
        eventually { assertThat(ann.seesNearby(), equalTo(setOf(bob.name))) }
    }

    @Test
    fun `a person two tiles away on the diagonal is nearby`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        ann.arrives()
        bob.arrives()

        bob.steps(SOUTH)
        bob.steps(SOUTH)

        eventually { assertThat(ann.seesNearby(), equalTo(setOf(bob.name))) }
    }
}
