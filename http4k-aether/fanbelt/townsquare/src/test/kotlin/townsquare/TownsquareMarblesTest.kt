package townsquare

import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.visualisation.HtmlMarbles
import org.http4k.fanbelt.testing.visualisation.MarbleEvents
import org.http4k.testing.ApprovalTest
import org.http4k.testing.Approver
import org.http4k.testing.assertApproved
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.RegisterExtension
import townsquare.domain.Actor
import townsquare.domain.Direction.EAST
import townsquare.domain.Direction.SOUTH
import townsquare.domain.Direction.WEST

@ExtendWith(ApprovalTest::class)
class TownsquareMarblesTest {
    @RegisterExtension
    val marbles = MarbleEvents()

    private val driver = UiTownsquareDriver(TestScheduler(), events = marbles)

    @Test
    fun `two people step onto the same tile, and the one who loses steps elsewhere`(approver: Approver) {
        val ann = driver.person("ann")
        val bob = driver.person("bob")
        listOf(ann, bob).forEach { it.arrives() }
        nameThePeople("ann", "bob")

        marbles.record {
            bob.steps(WEST)
            ann.steps(EAST)
            ann.steps(SOUTH)
        }

        approver.assertApproved(
            HtmlMarbles.render("Two people step onto the same tile, and the one who loses steps elsewhere", marbles.timeline()).content
        )
    }

    private fun nameThePeople(vararg people: String) = people.forEach {
        marbles.alias(Actor.Person(viewerNamed(it)), it)
        marbles.alias(viewerNamed(it), it)
    }
}
