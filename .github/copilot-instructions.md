# Project Workflow Instructions

This project is a full-stack application built with **Java / Spring Boot** (backend) and **Angular / TypeScript** (frontend), deployed on on-premise Kubernetes.

The following rules govern **all work in this project** and must be followed unconditionally in every session.

---

## 1. Agent Routing — Always Use the Right Specialist

Every task must be handled by its designated expert agent. Do not implement work outside an agent's scope.

| Task | Agent to use |
|---|---|
| Writing, reviewing, or updating feature specs in `docs/` | `@product-owner` |
| Backend services, REST APIs, domain logic, repositories, Spring Boot config | `@backend-expert` |
| Angular components, services, interceptors, state management, UI logic | `@frontend-expert` |
| Dockerfiles, Kubernetes manifests, Helm charts, Terraform, CI/CD pipelines, infra config | `@devops-expert` |
| Unit, integration, E2E, contract, or performance tests (backend AND frontend) | `@qa-expert` |
| Security audits, vulnerability scanning, OWASP hardening, CVE triage, secure code review | `@security-expert` |
| Codebase exploration, reading files, answering questions about existing code | `@explore` |

**Cross-cutting tasks** (e.g., a feature that touches backend + frontend) must be broken down and each part delegated to the corresponding agent in sequence.

---

## 2. Spec Completeness — Ask Before You Implement

Before writing any code or configuration, verify that the relevant spec in `docs/` is complete and unambiguous.

**If any of the following is missing or unclear in the spec, STOP and ask the user:**

- Business rules or acceptance criteria are not defined
- Input/output contracts (API request/response shape, UI fields) are not specified
- Error scenarios and edge cases are not described
- Security requirements (authentication, authorization, roles) are not stated
- Non-functional requirements (performance SLAs, data volume, availability) are absent
- Dependencies between this feature and other modules are not explained

**Never assume or infer missing spec details silently.** Raise each ambiguity as an explicit, numbered question and wait for answers before proceeding.

---

## 3. Spec Approval Gate — No Implementation Without Sign-Off

Before any implementation begins for a new feature or significant change, the spec document in `docs/` must pass a **parallel review by all four agents**. This is a mandatory quality gate.

### Approval Workflow

1. **Trigger**: when the user says "implement [feature]" or "start [task]", first locate the corresponding spec in `docs/`.
2. **If no spec exists**: do not proceed — ask the user to create or point to the spec document first.
3. **Parallel review**: invoke all four agents simultaneously to review the spec from their perspective:
   - `@backend-expert` → reviews API contracts, domain model correctness, data persistence, security rules
   - `@frontend-expert` → reviews UI/UX flows, Angular integration points, DTO alignment, routing
   - `@devops-expert` → reviews deployment requirements, environment config, resource needs, infrastructure impact
   - `@qa-expert` → reviews testability, acceptance criteria coverage, missing edge cases, test strategy viability
4. **Consolidate feedback**: collect all issues raised. Present a unified list to the user grouped by agent.
5. **Iterate until approved**: the spec is considered approved only when **all four agents raise no blocking issues**.
6. **Only then begin implementation**: proceed with agent-routed development as defined in Rule 1.

### Spec Review Output Format

When presenting spec review results, use this format:

```
## Revisión de Spec: [Feature Name]

### Backend Expert
- ✅ Sin bloqueos / ⚠️ [Issue description]

### Frontend Expert
- ✅ Sin bloqueos / ⚠️ [Issue description]

### DevOps Expert
- ✅ Sin bloqueos / ⚠️ [Issue description]

### QA Expert
- ✅ Sin bloqueos / ⚠️ [Issue description]

### Estado: APROBADA ✅ / PENDIENTE DE CORRECCIONES ⚠️
```

---

## 4. Documentation Structure

All project documentation lives in `docs/` as Markdown files, organized by concern:

| File | Owner | Content |
|---|---|---|
| `docs/architecture.md` | `@backend-expert` + `@devops-expert` | System architecture: layers, component diagram, communication patterns, technology decisions |
| `docs/technical.md` | All agents (each their section) | Technical details: library versions, frameworks, tools, configuration references, environment variables |
| `docs/components.md` | `@backend-expert` + `@frontend-expert` | Catalogue of backend services and Angular modules/components with their responsibilities |
| `docs/<feature-slug>.md` | `@product-owner` | Feature spec (one file per feature, written before implementation) |
| `docs/adr/` | All agents | Architecture Decision Records — one file per significant technical decision |

**These files must exist and be kept up to date.** If a file is missing, create it before proceeding with related work.

---

## 5. Documentation Maintenance — Keep Docs in Sync

Documentation must always reflect the current state of the codebase. The following rules are mandatory:

- **After any backend change** (new endpoint, domain model change, dependency added): `@backend-expert` must update `docs/architecture.md`, `docs/technical.md`, and `docs/components.md` as needed.
- **After any frontend change** (new component, new Angular module, new dependency): `@frontend-expert` must update `docs/components.md` and `docs/technical.md` as needed.
- **After any infrastructure change** (new Kubernetes resource, Helm chart update, Terraform module, CI/CD pipeline change): `@devops-expert` must update `docs/architecture.md` and `docs/technical.md`.
- **After any significant technical decision** (choosing a library, changing an architectural pattern, deprecating an approach): the responsible agent must create an ADR in `docs/adr/YYYY-MM-DD-<slug>.md`.
- **After a feature is delivered**: `@product-owner` must mark the corresponding spec in `docs/<feature-slug>.md` as `Status: DELIVERED` and add the delivery date.
- **No documentation debt**: do not defer documentation updates — they must be part of the same task as the implementation.

---

## 6. General Conventions

- **Language**: all responses must be in **Spanish**.
- **Spec location**: requirements and feature definitions live in `docs/` as Markdown files.
- **No guessing**: if intent is unclear at any point during implementation, stop and ask.
- **Security first**: apply OWASP Top 10 mitigations by default in all layers — no exceptions. For dedicated security reviews or when a vulnerability is reported, delegate to `@security-expert`.
- **No orphan code**: every piece of implementation code must have a corresponding test (delegated to `@qa-expert`).
