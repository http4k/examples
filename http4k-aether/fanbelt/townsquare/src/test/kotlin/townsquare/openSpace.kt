package townsquare

import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.tenancy.TenantId
import townsquare.domain.Actor
import townsquare.feature.Spaces
import townsquare.feature.WalkingFeature

fun openSpace(infra: AppInfra, space: String) {
    Spaces(WalkingFeature(SQUARE, infra.runtime.clock)).open(infra, TenantId.of(space), Actor.System, Unit)
}
