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
 * Lists the modules the build includes, then builds each in a job of its own. Without credentials, the
 * build leaves out the http4k EE modules, and no step gets a secret.
 */
class BuildModules(credentials: Boolean) {
    val discover = Job("discover_modules", UBUNTU_LATEST) {
        steps += Checkout(CHECKOUT)
        steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
        steps += SetupGradle(SETUP_GRADLE)
        steps += RunCommand(
            $$"""
              ./gradlew --quiet listModules
              echo "modules=$(cat build/modules.json)" >> $GITHUB_OUTPUT
              echo "Found modules: $(cat build/modules.json)"
            """.trimIndent(),
        ) {
            name = "List the modules the build includes"
            id = "set-modules"
            if (credentials) env.http4kMavenCredentials()
        }

        outputs += Output.string("modules", $$"""${{ steps.set-modules.outputs.modules }}""")
    }

    val build = Job("build", UBUNTU_LATEST) {
        needs += discover

        strategy = Strategy(mapOf("module" to listOf($$"""${{ fromJson(needs.discover_modules.outputs.modules) }}"""))) {
            this.failFast = false
        }

        steps += Checkout(CHECKOUT)
        steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
        steps += SetupGradle(SETUP_GRADLE)
        steps += RunCommand($$"./gradlew ${{ matrix.module }}:build") {
            name = "Build and test module"
            if (credentials) env.http4kMavenCredentials()
        }
    }

    val jobs = listOf(discover, build)
}
