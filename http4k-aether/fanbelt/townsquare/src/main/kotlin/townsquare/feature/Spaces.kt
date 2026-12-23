package townsquare.feature

import org.http4k.fanbelt.feature.Changes
import org.http4k.fanbelt.tenancy.Tenancy
import townsquare.domain.Actor

/**
 * The spaces that exist, each opened with the same map.
 */
class Spaces(walking: WalkingFeature) : Tenancy<Walking, Actor>(walking) {
    val open by creating { _, _, _: Unit -> Changes.none() }
}
