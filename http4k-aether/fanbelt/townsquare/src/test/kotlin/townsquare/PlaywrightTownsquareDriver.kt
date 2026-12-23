package townsquare

import com.microsoft.playwright.Page
import com.microsoft.playwright.Playwright
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.testing.Verdict
import org.http4k.fanbelt.testing.infrastructure.TestScheduler
import org.http4k.fanbelt.testing.playwright.newPage
import org.http4k.fanbelt.testing.playwright.verdictAt
import org.http4k.playwright.Http4kBrowser
import org.http4k.server.Jetty
import org.http4k.server.asServer
import org.http4k.server.uri
import townsquare.domain.Direction
import townsquare.domain.Tile
import townsquare.domain.Viewer
import townsquare.domain.ViewerId
import townsquare.web.viewerCookie
import java.time.Duration
import java.time.Instant

class PlaywrightTownsquareDriver : TownsquareDriver, AutoCloseable {
    private val scheduler = TestScheduler(Instant.now())
    private val pump = scheduler.pumping()
    private val runtime = AppRuntime(clock = scheduler.clock, scheduler = scheduler)
    private val infra = AppInfra(runtime)
    private val server = App(runtime, SQUARE) { infra }.asServer(Jetty(0))
    private val playwright = Playwright.create()
    private val browser: Http4kBrowser

    init {
        server.start()
        openSpace(infra, "acme")
        browser = Http4kBrowser(playwright.chromium().launch(), server.uri())
    }

    override fun person(name: String): Person = PlaywrightPerson(viewerNamed(name))

    override fun tick(by: Duration) = scheduler.tick(by)

    override fun close() {
        pump.close()
        playwright.close()
        server.stop()
    }

    private inner class PlaywrightPerson(private val id: ViewerId) : Person {
        override val name = Viewer(id).name
        private val tabs = ArrayDeque<Page>()

        private val page get() = tabs.last()

        override fun arrives() {
            val tab = browser.newPage(viewerCookie(id))
            tab.navigate("/spaces/acme/")
            tab.locator("body[data-init]").waitFor()
            tabs.addLast(tab)
        }

        override fun leaves() {
            tabs.removeLast().context().close()
            scheduler.noticeClosedTabs()
        }

        override fun steps(direction: Direction) = page.verdictAt("p.error") { page.keyboard().press(keyFor(direction)) }

        override fun standsOn() = page.locator("#square .p.me").all().firstOrNull()?.getAttribute("data-tile")?.let(Tile::of)

        override fun sees() = page.locator("#square .p").all().associate { it.locator(".tag").innerText() to Tile.of(it.getAttribute("data-tile")!!) }

        override fun seesNearby() = page.locator("#nearby .name").allInnerTexts().toSet()

        override fun says(text: String): Verdict {
            page.locator("form.say input").fill(text)
            return page.verdictAt("p.error") { page.locator("form.say input").press("Enter") }
        }

        override fun hears() = page.locator("#zone .lines li").all().map { LineHeard(it.locator(".by").innerText(), it.locator(".text").innerText()) }

        override fun standsIn() = page.locator("#zone").getAttribute("data-zone")?.takeIf { it.isNotEmpty() }

        private fun keyFor(direction: Direction) = when (direction) {
            Direction.NORTH -> "ArrowUp"
            Direction.SOUTH -> "ArrowDown"
            Direction.WEST -> "ArrowLeft"
            Direction.EAST -> "ArrowRight"
        }
    }
}
