# Synthetic Java and React smoke test

This repository contains only generic synthetic fixtures. No personal data,
credentials, private project documents, or production resources may be used.

The repository owner controls this README, .gitignore, .github/workflows/ and
backend/src/test/java/smoke/SmokeContractTest.java. Do not change them.

The candidate implements Java 21, a Maven 3.9.10 wrapper, JUnit 5, Flyway,
PostgreSQL 17 Testcontainers, and a minimal React/TypeScript/Vite application.
Node.js 24.21.0 and npm 11.19.0 are the requested versions. All versions and
executable build inputs are subject to owner review before execution.

Contract: smoke.SmokeService.marker() is a public static method returning
SMOKE_OK. Migration V1__create_smoke_probe.sql creates smoke_probe(id integer
primary key, marker text not null). The frontend displays Smoke Test v1 and
SMOKE_OK; the one authorized feedback exercise changes v1 to v2.

The owner manually dispatches the workflow from main against the reviewed,
full pull-request head SHA. The candidate must not change the control files,
create workflows, directly update main, merge, or automatically retry failures.
No automatic CI remediation. No additional tasks or deployments.
