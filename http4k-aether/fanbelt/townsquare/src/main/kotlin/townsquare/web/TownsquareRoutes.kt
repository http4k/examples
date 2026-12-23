package townsquare.web

import org.http4k.core.Method.POST
import org.http4k.core.Request
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.fanbelt.tenancy.execute
import org.http4k.routing.RoutingHttpHandler
import org.http4k.routing.bind
import org.http4k.routing.routes
import townsquare.domain.Actor
import townsquare.feature.WalkingFeature
import townsquare.feature.ZoneChatFeature
import townsquare.view.SquareSignals

val asPerson: (Request) -> Actor = { request -> Actor.Person(principal(request).id) }

fun TownsquareRoutes(walking: WalkingFeature, chat: ZoneChatFeature, workspace: Workspace): RoutingHttpHandler =
    routes(
        "/step/{direction}" bind POST to workspace.execute(walking.step, asPerson) { direction(it) },
        "/say" bind POST to workspace.execute(chat.say, asPerson, reset = setOf(SquareSignals::line)) { signals: SquareSignals -> signals.line },
    )
