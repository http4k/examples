import io.typeflows.github.workflow.GitHub
import io.typeflows.github.workflow.Job
import io.typeflows.github.workflow.Output
import io.typeflows.github.workflow.RunsOn
import io.typeflows.github.workflow.RunsOn.Companion.UBUNTU_LATEST
import io.typeflows.github.workflow.Strategy
import io.typeflows.github.workflow.Workflow
import io.typeflows.github.workflow.step.RunCommand
import io.typeflows.github.workflow.step.UseAction
import io.typeflows.github.workflow.step.marketplace.Checkout
import io.typeflows.github.workflow.step.marketplace.SetupJava
import io.typeflows.github.workflow.trigger.Branches
import io.typeflows.github.workflow.trigger.PullRequest
import io.typeflows.github.workflow.trigger.Push
import io.typeflows.util.Builder
import Actions.PR_LABELER
import org.http4k.typeflows.GithubActionConstants.CHECKOUT
import org.http4k.typeflows.GithubActionConstants.JAVA_VERSION
import org.http4k.typeflows.GithubActionConstants.JDK
import org.http4k.typeflows.GithubActionConstants.SETUP_JAVA
import org.http4k.typeflows.GithubActionConstants.http4kMavenCredentials

class BuildWorkflow : Builder<Workflow> {
    override fun build() = Workflow("build") {
        displayName = "Build Examples"

        on += Push {
            branches = Branches.Only("*")
        }
        on += PullRequest {
            branches = Branches.Only("*")
        }

        val discover = Job("discover_modules", RunsOn.of("ubuntu-latest")) {

            steps += Checkout(CHECKOUT)
            steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
            steps += RunCommand(
                $$"""
                  ./gradlew --quiet listModules
                  echo "modules=$(cat build/modules.json)" >> $GITHUB_OUTPUT
                  echo "Found modules: $(cat build/modules.json)"
                """.trimIndent(),
            ) {
                name = "List the modules the build includes"
                id = "set-modules"
                env.http4kMavenCredentials()
            }

            outputs += Output.string("modules", $$"""${{ steps.set-modules.outputs.modules }}""")

        }
        jobs += discover

        jobs += Job("build", UBUNTU_LATEST) {
            needs += discover

            strategy = Strategy(mapOf("module" to listOf($$"""${{ fromJson(needs.discover_modules.outputs.modules) }}"""))) {
                this.failFast = false
            }

            steps += Checkout(CHECKOUT)
            steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
            steps += RunCommand($$"./gradlew ${{ matrix.module }}:build") {
                name = "Build and test module"
                env.http4kMavenCredentials()
            }
            steps += UseAction(PR_LABELER) {
                condition = GitHub.event_name.isEqualTo("pull_request")
                name = "Tag automerge branch"
                with += mapOf("configuration-path" to ".github/pr-labeler.yml")
                env += "GITHUB_TOKEN" to $$"${{ secrets.ORG_PUBLIC_REPO_RELEASE_TRIGGERING }}"
            }
        }
    }
}
