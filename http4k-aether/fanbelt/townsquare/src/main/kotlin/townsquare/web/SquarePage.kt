package townsquare.web

import org.http4k.core.Request
import org.http4k.fanbelt.page.Layout
import org.http4k.fanbelt.page.Page
import org.http4k.fanbelt.page.Region
import org.http4k.fanbelt.page.Viewing
import org.http4k.fanbelt.tenancy.Workspace
import org.http4k.template.TemplateRenderer
import townsquare.domain.TownMap
import townsquare.feature.WalkingFeature
import townsquare.feature.ZoneChatFeature
import townsquare.view.NearbyView
import townsquare.view.SquarePageView
import townsquare.view.SquareSignals
import townsquare.view.face
import townsquare.view.mapView
import townsquare.view.zoneView

fun SquarePage(workspace: Workspace, walking: WalkingFeature, chat: ZoneChatFeature, map: TownMap, renderer: TemplateRenderer): Page {
    val viewer = { request: Request -> principal(request).id }
    val square = Region("square", renderer, viewer, chat.scene) { scene, me -> mapView(map, scene, me) }
    val zone = Region("zone", renderer, viewer, chat.heard) { hearing, me -> zoneView(hearing, me) }
    val nearby = Region("nearby", renderer, viewer, walking.nearby) { people, me -> NearbyView(people.map { face(it, me) }.sortedBy { it.name }) }

    return Page(
        workspace,
        Layout(listOf(square, zone, nearby), renderer, signals = SquareSignals()) { shell, _ -> SquarePageView(shell) },
        Viewing(asPerson, walking.person, onConnect = walking.walk),
    )
}
