# NOTICE

## Upstream Source

This repository is derived from [BaSui01/smart-campus](https://github.com/BaSui01/smart-campus) ("BaSui" and contributors, as recorded in commit metadata).

The full git history prior to 2025-10-25 was squashed into a single base commit (`chore(repo)!: 🧱 基座初始化`) by the upstream project. As a result, individual authorship for earlier changes cannot be reconstructed from the commit log.

## What This Repository Contains

Campus Copilot is a derivative work that trims, integrates, and refactors the upstream codebase. Key changes made in this repository include:

- Retaining 10 of the original 25+ backend Maven modules (common, auth, system, dorm, ai, file, notice, library, feedback, app) and 3 frontend packages (admin, student, common)
- Integrating AI-assisted student-service workflows across the retained modules
- Rewriting project documentation and README for public portfolio presentation
- Cleaning up internal development notes, TODO lists, and process documentation
- Adjusting JDK target from 21 to 17

This repository was initialized on 2026-07-03. It is not a GitHub fork — the git remote does not trace to the upstream repository.

## Third-Party Components

This project depends on numerous open-source libraries and frameworks — including but not limited to Spring Boot, MyBatis-Plus, Vue.js, Element Plus, PostgreSQL, Redis, RabbitMQ, MongoDB, Flyway, Druid, Knife4j, Prometheus, Grafana, and SkyWalking — each governed by its own license terms. No claim is made that alters or supersedes those licenses.

## License

The upstream repository README indicates MIT licensing and requests preservation of original copyright notices. The upstream LICENSE file could not be independently retrieved at the time of this update. This derivative repository does not assert its own project-level license. All rights in the original and derivative works are reserved by their respective copyright holders, subject to the terms of the upstream license and any licenses governing included third-party components.

Original third-party copyright and license notices, where present in source files or dependency manifests, are retained.
