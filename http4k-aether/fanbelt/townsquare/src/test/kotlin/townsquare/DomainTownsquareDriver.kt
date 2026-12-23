package townsquare

import org.http4k.fanbelt.bus.Subscription
import org.http4k.fanbelt.testing.TestTenant
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import townsquare.domain.Actor
import townsquare.domain.Direction
import townsquare.domain.Viewer
import townsquare.domain.ViewerId
import townsquare.feature.Spaces
import townsquare.feature.WalkingFeature
import townsquare.feature.ZoneChatFeature
import java.time.Duration

class DomainTownsquareDriver : TownsquareDriver {
    private val runtime = TestRuntime()
    private val walking = WalkingFeature(SQUARE, runtime.clock)
    private val chat = ZoneChatFeature(walking, SQUARE, runtime.clock, runtime.random)
    private val tenant = TestTenant(runtime).apply { given(Spaces(walking).open, Actor.System, Unit) }

    override fun person(name: String): Person = DomainPerson(viewerNamed(name))

    override fun tick(by: Duration) = tenant.tick(by)

    private inner class DomainPerson(private val id: ViewerId) : Person {
        override val name = Viewer(id).name
        private val actor = Actor.Person(id)

        private val tabs = ArrayDeque<Subscription>()

        override fun arrives() {
            tabs.addLast(tenant.open(walking.walk, actor))
        }

        override fun leaves() {
            tabs.removeLast().close()
        }

        override fun steps(direction: Direction) = tenant.execute(walking.step, actor, direction)

        override fun standsOn() = tenant.read(walking.square).firstOrNull { it.person == id }?.id

        override fun sees() = tenant.read(walking.square).associate { Viewer(it.person).name to it.id }

        override fun seesNearby() = tenant.read(walking.nearby, id).map { Viewer(it).name }.toSet()
    
        override fun says(text: String) = tenant.execute(chat.say, actor, text)

        override fun hears() = tenant.read(chat.heard, id).lines.map { LineHeard(Viewer(it.by).name, it.text.value) }
    
        override fun standsIn() = tenant.read(chat.heard, id).zone?.value
    }
}
