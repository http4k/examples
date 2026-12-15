import io.typeflows.github.workflow.Job
import io.typeflows.github.workflow.Output
import io.typeflows.github.workflow.RunsOn.Companion.UBUNTU_LATEST
import io.typeflows.github.workflow.Strategy
import io.typeflows.github.workflow.step.RunCommand
import io.typeflows.github.workflow.step.marketplace.Checkout
import io.typeflows.github.workflow.step.marketplace.SetupGradle
import io.typeflows.github.workflow.step.marketplace.SetupJava
import org.http4k.typeflows.GithubActionConstants.CHECKOUT
import org.http4k.typeflows.GithubActionConstants.JAVA_VERSION
import org.http4k.typeflows.GithubActionConstants.JDK
import org.http4k.typeflows.GithubActionConstants.SETUP_GRADLE
import org.http4k.typeflows.GithubActionConstants.SETUP_JAVA
import org.http4k.typeflows.GithubActionConstants.http4kMavenCredentials

/**
 * Lists the ecosystems the build includes, then builds each in a job of its own. Without credentials, the
 * build leaves out the http4k EE modules, and no step gets a secret.
 */
class BuildModules(credentials: Boolean) {
    val discover = Job("discover_ecosystems", UBUNTU_LATEST) {
        steps += Checkout(CHECKOUT)
        steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
        steps += SetupGradle(SETUP_GRADLE)
        steps += RunCommand(
            $$"""
              ./gradlew --quiet listEcosystems
              echo "ecosystems=$(cat build/ecosystems.json)" >> $GITHUB_OUTPUT
              echo "Found ecosystems: $(cat build/ecosystems.json)"
            """.trimIndent(),
        ) {
            name = "List the ecosystems the build includes"
            id = "set-ecosystems"
            if (credentials) env.http4kMavenCredentials()
        }

        outputs += Output.string("ecosystems", $$"""${{ steps.set-ecosystems.outputs.ecosystems }}""")
    }

    val build = Job("build", UBUNTU_LATEST) {
        needs += discover

        strategy = Strategy(mapOf("ecosystem" to listOf($$"""${{ fromJson(needs.discover_ecosystems.outputs.ecosystems) }}"""))) {
            this.failFast = false
        }

        steps += Checkout(CHECKOUT)
        steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
        steps += SetupGradle(SETUP_GRADLE)
        steps += RunCommand($$"./gradlew build-${{ matrix.ecosystem }} --continue") {
            name = "Build and test the ecosystem"
            if (credentials) env.http4kMavenCredentials()
        }
    }

    val jobs = listOf(discover, build)
}
