package townsquare

import com.natpryce.hamkrest.assertion.assertThat
import com.natpryce.hamkrest.equalTo
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.eventually
import org.junit.jupiter.api.Test
import townsquare.domain.Direction.EAST
import townsquare.domain.Direction.SOUTH

interface ZoneChatContract {
    val driver: TownsquareDriver

    @Test
    fun `people in the same zone hear each other`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        listOf(ann, bob).forEach { it.arrives() }
        listOf(ann, bob).forEach { it.steps(SOUTH) }

        assertThat(ann.says("hello"), equalTo(Verdict.Accepted))

        eventually { assertThat(bob.hears(), equalTo(listOf(LineHeard(ann.name, "hello")))) }
    }

    @Test
    fun `a person outside every zone is told to stand in one to talk`() {
        val ann = driver.person("ann")
        ann.arrives()

        assertThat(ann.says("hello"), equalTo(Verdict.Rejected("Stand in a zone to talk")))
        assertThat(ann.hears(), equalTo(emptyList()))
    }

    @Test
    fun `a line said in one zone is not heard in another`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        listOf(ann, bob).forEach { it.arrives() }
        ann.steps(SOUTH)
        repeat(2) { bob.steps(EAST) }

        ann.says("hello")

        eventually { assertThat(ann.hears(), equalTo(listOf(LineHeard(ann.name, "hello")))) }
        assertThat(bob.hears(), equalTo(emptyList()))
    }

    @Test
    fun `a person who walks into a zone hears what was said there before`() {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        listOf(ann, bob).forEach { it.arrives() }
        ann.steps(SOUTH)
        ann.says("first")
        ann.says("second")

        bob.steps(SOUTH)

        eventually { assertThat(bob.hears(), equalTo(listOf(LineHeard(ann.name, "first"), LineHeard(ann.name, "second")))) }
    }

    @Test
    fun `a blank line is refused`() {
        val ann = driver.person("ann")
        ann.arrives()
        ann.steps(SOUTH)

        assertThat(ann.says("   "), equalTo(Verdict.Rejected("Say something first")))
    }

    @Test
    fun `a person sees the name of the zone they stand in`() {
        val ann = driver.person("ann")
        ann.arrives()
        assertThat(ann.standsIn(), equalTo(null))

        ann.steps(SOUTH)

        eventually { assertThat(ann.standsIn(), equalTo("Lounge")) }
    }
}
