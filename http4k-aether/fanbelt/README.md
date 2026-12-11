# Fanbelt examples

Example apps for [Fanbelt](https://www.http4k.org/ecosystem/aether/reference/fanbelt/), a framework for live, multi-user web apps on http4k. Fanbelt is in early access, through the http4k Enterprise Edition. These examples need http4k EE credentials: see [http4k EE examples](../../README.md#http4k-ee-examples).

| Example | What it shows |
|---|---|
| [Todos](./todo) | The smallest app: operations, validation, one region. Each list is a tenant. |
| [Box office](./boxoffice) | The tutorial's app: fans racing for seats, reservations that lapse, who's watching, and payment taken by a job. |
| [Features](./features) | A team's project space, with one small tool per concept. It runs on one node, as a cluster, or on Postgres and Redis. |
| [Chat (sl4k)](./sl4k) | A team chat: unread counts, typing indicators, private channels, threads, reactions, search, attachments and link previews. |

Each example has [the shape of an app](https://www.http4k.org/ecosystem/aether/reference/fanbelt/reference/#the-shape-of-an-app). Open an example in two browsers, or in a normal and a private window, to see changes go live.

Each example's tests run its scenarios through the domain, an emulated browser and headless Chromium, with Playwright. Playwright downloads Chromium the first time it runs.

[http4k-patches](./http4k-patches) holds fixes to http4k that are not released yet. The examples' tests run with these fixes.

## Learn Fanbelt

- [the tutorial](https://www.http4k.org/tutorial/building_with_fanbelt/part1/), which builds the box office one concept at a time;
- [the reference](https://www.http4k.org/ecosystem/aether/reference/fanbelt/reference/): the API of every concept;
- [the how-to guides](https://www.http4k.org/howto/): common patterns;
- [the theory](https://www.http4k.org/ecosystem/aether/reference/fanbelt/theory/) and [the glossary](https://www.http4k.org/ecosystem/aether/reference/fanbelt/glossary/);
- [the presentation](https://www.http4k.org/fanbelt/presentation/).
