package townsquare

import org.http4k.core.Method.GET
import org.http4k.core.Response
import org.http4k.core.Status.Companion.SEE_OTHER
import org.http4k.core.then
import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.infrastructure.Node
import org.http4k.fanbelt.page.bind
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.lens.location
import org.http4k.routing.ResourceLoader
import org.http4k.routing.bind
import org.http4k.routing.poly
import org.http4k.routing.static
import org.http4k.template.HandlebarsTemplates
import townsquare.domain.TownMap
import townsquare.feature.WalkingFeature
import townsquare.feature.ZoneChatFeature
import townsquare.web.EnsureViewer
import townsquare.web.SquarePage
import townsquare.web.TownsquareRoutes
import townsquare.web.identified

fun App(runtime: AppRuntime = AppRuntime(), map: TownMap = SEED_MAP, infrastructure: (AppRuntime) -> AppInfra = ::AppInfra): Node {
    val infra = infrastructure(runtime)
    val walking = WalkingFeature(map, runtime.clock)
    val chat = ZoneChatFeature(walking, map, runtime.clock, runtime.random)
    val workspace = Workspace(infra, "/spaces/{space}")
    val renderer = HandlebarsTemplates().CachingClasspath()

    val oneSpace = poly(
        listOf(TownsquareRoutes(walking, chat, workspace)),
        "/" bind SquarePage(workspace, walking, chat, map, renderer),
    )

    val home = poly(
        "/public" bind static(ResourceLoader.Classpath("public")),
        EnsureViewer(runtime.random).then("/" bind GET to { Response(SEE_OTHER).location(workspace.uri(TenantId.of("demo"))) }),
    )

    return Node(poly(home, workspace.routes(identified.then(oneSpace))), infra)
}
