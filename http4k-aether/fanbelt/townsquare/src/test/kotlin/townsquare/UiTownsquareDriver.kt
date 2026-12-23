package townsquare

import org.http4k.core.then
import org.http4k.events.Events
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.infrastructure.TestRuntime
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.webdriver.asFanbeltWebDriver
import org.http4k.fanbelt.testing.webdriver.verdictAt
import org.http4k.filter.ClientFilters
import org.http4k.testing.RecordingEvents
import org.http4k.testing.toHttpHandler
import org.http4k.webdriver.datastar.DatastarWebDriver
import org.openqa.selenium.By
import townsquare.domain.Direction
import townsquare.domain.Tile
import townsquare.domain.Viewer
import townsquare.domain.ViewerId
import townsquare.web.viewerCookie
import java.time.Duration

class UiTownsquareDriver(
    private val scheduler: TestScheduler = TestScheduler(),
    events: Events = RecordingEvents(),
) : TownsquareDriver {
    private val runtime = TestRuntime(scheduler).withEvents(events)
    val infra = AppInfra(runtime)
    private val node = App(runtime, SQUARE) { infra }

    init {
        node.start()
        openSpace(infra, "acme")
    }

    override fun person(name: String): Person = UiPerson(viewerNamed(name), "acme")

    override fun tick(by: Duration) {
        scheduler.tick(by)
        scheduler.runUntilIdle()
    }

    private inner class UiPerson(private val id: ViewerId, private val space: String) : Person {
        override val name = Viewer(id).name
        private val tabs = ArrayDeque<DatastarWebDriver>()

        private val browser get() = tabs.last()

        override fun arrives() {
            val tab = ClientFilters.SetCookie(viewerCookie(id)).then(node.handler.toHttpHandler()).asFanbeltWebDriver(scheduler)
            tab.get("http://localhost/spaces/$space/")
            tabs.addLast(tab)
        }

        override fun leaves() {
            tabs.removeLast().close()
            tick(Duration.ofMinutes(1))
        }

        override fun steps(direction: Direction): Verdict {
            browser.findElement(By.id("step-${direction.name.lowercase()}")).click()
            return browser.verdictAt(By.cssSelector("p.error"))
        }

        override fun standsOn() = browser.findElements(By.cssSelector("#square .p.me")).firstOrNull()?.getAttribute("data-tile")?.let(Tile::of)

        override fun sees() = browser.findElements(By.cssSelector("#square .p")).associate {
            it.findElement(By.className("tag")).text to Tile.of(it.getAttribute("data-tile")!!)
        }

        override fun seesNearby() = browser.findElements(By.cssSelector("#nearby .name")).map { it.text }.toSet()

        override fun says(text: String): Verdict {
            browser.findElement(By.cssSelector("form.say input")).run {
                clear()
                sendKeys(text)
                submit()
            }
            return browser.verdictAt(By.cssSelector("p.error"))
        }

        override fun hears() = browser.findElements(By.cssSelector("#zone .lines li")).map {
            LineHeard(it.findElement(By.className("by")).text, it.findElement(By.className("text")).text)
        }

        override fun standsIn() = browser.findElement(By.id("zone")).getAttribute("data-zone")?.takeIf { it.isNotEmpty() }
    }
}
