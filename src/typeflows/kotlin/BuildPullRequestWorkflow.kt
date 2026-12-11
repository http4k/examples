import Actions.PR_LABELER
import io.typeflows.github.workflow.GitHub
import io.typeflows.github.workflow.Job
import io.typeflows.github.workflow.RunsOn.Companion.UBUNTU_LATEST
import io.typeflows.github.workflow.StrExp
import io.typeflows.github.workflow.Workflow
import io.typeflows.github.workflow.step.UseAction
import io.typeflows.github.workflow.trigger.Branches
import io.typeflows.github.workflow.trigger.PullRequest
import io.typeflows.util.Builder

class BuildPullRequestWorkflow : Builder<Workflow> {
    override fun build() = Workflow("build-pr") {
        displayName = "Build Pull Request"

        on += PullRequest {
            branches = Branches.Only("*")
        }

        val buildModules = BuildModules(credentials = false)
        jobs += buildModules.jobs

        // The labeler holds a token, so it runs in a job of its own, which runs no code from the pull request.
        jobs += Job("label", UBUNTU_LATEST) {
            needs += buildModules.build
            condition = StrExp.of("github.event.pull_request.head.repo.full_name").isEqualTo(GitHub.repository)

            steps += UseAction(PR_LABELER) {
                name = "Tag automerge branch"
                with += mapOf("configuration-path" to ".github/pr-labeler.yml")
                env += "GITHUB_TOKEN" to $$"${{ secrets.ORG_PUBLIC_REPO_RELEASE_TRIGGERING }}"
            }
        }
    }
}
