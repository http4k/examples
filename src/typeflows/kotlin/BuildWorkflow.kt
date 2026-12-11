import io.typeflows.github.workflow.GitHub
import io.typeflows.github.workflow.Job
import io.typeflows.github.workflow.RunsOn.Companion.UBUNTU_LATEST
import io.typeflows.github.workflow.Workflow
import io.typeflows.github.workflow.step.RunCommand
import io.typeflows.github.workflow.step.marketplace.Checkout
import io.typeflows.github.workflow.step.marketplace.SetupGradle
import io.typeflows.github.workflow.step.marketplace.SetupJava
import io.typeflows.github.workflow.trigger.Branches
import io.typeflows.github.workflow.trigger.Push
import io.typeflows.github.workflow.trigger.WorkflowDispatch
import io.typeflows.util.Builder
import org.http4k.typeflows.GithubActionConstants.CHECKOUT
import org.http4k.typeflows.GithubActionConstants.JAVA_VERSION
import org.http4k.typeflows.GithubActionConstants.JDK
import org.http4k.typeflows.GithubActionConstants.SETUP_GRADLE
import org.http4k.typeflows.GithubActionConstants.SETUP_JAVA
import org.http4k.typeflows.GithubActionConstants.http4kMavenCredentials

class BuildWorkflow : Builder<Workflow> {
    override fun build() = Workflow("build") {
        displayName = "Build Examples"

        on += Push {
            branches = Branches.Only("*")
        }
        on += WorkflowDispatch()

        val buildModules = BuildModules(credentials = true)
        jobs += buildModules.jobs

        jobs += Job("deploy-sl4k", UBUNTU_LATEST) {
            needs += buildModules.build
            condition = GitHub.ref.isEqualTo("refs/heads/master")

            steps += Checkout(CHECKOUT)
            steps += SetupJava(JDK, JAVA_VERSION, SETUP_JAVA)
            steps += SetupGradle(SETUP_GRADLE)
            steps += RunCommand("./gradlew :http4k-aether-fanbelt-sl4k:installDist") {
                name = "Package sl4k"
                env.http4kMavenCredentials()
            }
            steps += RunCommand(
                $$"""
                mkdir -p slug/build
                cp -r http4k-aether/fanbelt/sl4k/build/install slug/build/
                cp http4k-aether/fanbelt/sl4k/Procfile http4k-aether/fanbelt/sl4k/system.properties slug/
                cd slug
                git init -b main
                git add -A
                git -c user.name=github-actions -c user.email=github-actions@github.com commit -qm "Deploy ${{ github.sha }}"
                git push --force https://heroku:${{ secrets.HEROKU_API_KEY }}@git.heroku.com/http4k-demo.git main
            """.trimIndent()) { name = "Deploy sl4k to Heroku" }
        }
    }
}
