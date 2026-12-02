# AI Agent Instructions

THis is Git repository for Brennon application. Brennon is a helpdesk platform.
This file provides guidance on how to work with code in this repository.

## Project overview

* Spring Boot 4 MVC Thymeleaf + HTMX. 
* PostgreSQL as a database.
* Gradle as a build system.

## Git conventions

* Each commit MUST follow Conventional Commits 1.0.0 specification.
* Branches MUST be named as follows:
    - For new features: `feature/feature-name-with-hyphens`
    - For bug fixes: `bug/bug-name-with-hyphens`
    - For other tasks: `task/task-name-with-hyphens`

NO changes allowed in `main` branch.
DO NOT push.

## Development Workflow

When asked to implement a new feature or change existing code act as an orchestrator rather than doing everything in the main session, use the following workflow with subagents:

Understand → Plan → Implement → Review → Commit

The steps are described below:

* Understand: Read the task thoroughly before writing any code. Clarify scope, acceptance criteria, and edge cases. If the issue is ambiguous, ask the user for clarification rather than guessing. Read the relevant docs in `.dev/agent_docs` folder (if available) to get project-specific guidelines — do not read them all upfront.
* Plan:
    * Use "scout" sub-agent to survey the codebase and identify identify affected packages/modules/files in the repository and outline the approach.
    * Then ask "oracle" sub-agent to review the scout's findings and challenge assumptions.
    * Produce a specific implementation plan based on the above.
* Implement: have "worker" sub-agent implement according to the plan, remember, NO changes allowed in `main` branch.
* Review: Before committing, delegate the review to the "reviewer" sub-agent (if available). The sub-agent has its own context window and reviews the uncommitted diff without bias from the implementation history. Maximum one round of review. Fix reported issues and proceed to commit.
* Commit: see "Git conventions" above