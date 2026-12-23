package townsquare

import org.http4k.fanbelt.infrastructure.AppInfra
import org.http4k.fanbelt.infrastructure.AppRuntime
import org.http4k.fanbelt.tenancy.TenantId
import org.http4k.server.Jetty
import org.http4k.server.asServer
import townsquare.domain.Actor
import townsquare.feature.Spaces
import townsquare.feature.WalkingFeature

fun main() {
    val runtime = AppRuntime()
    val infra = AppInfra(runtime)
    val server = App(runtime) { infra }.asServer(Jetty(9000)).start()
    Spaces(WalkingFeature(SEED_MAP, runtime.clock)).open(infra, TenantId.of("demo"), Actor.System, Unit)
    Runtime.getRuntime().addShutdownHook(Thread { server.stop() })
    println("Fanbelt town square on http://localhost:${server.port()}/spaces/demo/")
}
