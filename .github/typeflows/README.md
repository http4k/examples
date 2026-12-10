# Workflows

```mermaid
flowchart LR
    push(["📤 push"])
    pullrequest(["🔀 pull_request"])
    workflowdispatch(["👤 workflow_dispatch"])
    schedule(["⏰ schedule"])
    buildyml["Build Examples"]
    deploysl4kyml["Deploy sl4k"]
    createprforhttp4kupgradeyml["Create PR for http4k upgrade"]
    handleprforhttp4kupgradeyml["Handle PR for http4k upgrade"]
    updatedependenciesyml["Update Dependencies"]
    repositorydispatchgithubrepository(["🔔 repository_dispatch<br/>→ this repo"])
    push -->|"branches(only: 1)"|buildyml
    push -->|"branches(only: 1)"|deploysl4kyml
    pullrequest -->|"(*), branches(only: 1)"|buildyml
    pullrequest -->|"(labeled)"|handleprforhttp4kupgradeyml
    workflowdispatch --> deploysl4kyml
    workflowdispatch --> updatedependenciesyml
    schedule -->|"0 08 * * 1"|updatedependenciesyml
    repositorydispatchgithubrepository -->|"http4k-release"|createprforhttp4kupgradeyml
```

## Workflows

- [Build Examples](./build/)
- [Create PR for http4k upgrade](./create_pr_for_http4k_upgrade/)
- [Deploy sl4k](./deploy-sl4k/)
- [Handle PR for http4k upgrade](./handle_pr_for_http4k_upgrade/)
- [Update Dependencies](./update-dependencies/)