# Contributing to LedgerFlow

Thanks for your interest — this is a personal portfolio project, so the bar is
"clean, reviewed, and honest", not "enterprise process".

## How to contribute

1. Fork the repo and create a branch: `git checkout -b feat/short-description`.
2. Keep changes focused — one feature or fix per pull request.
3. Backend: run `./mvnw test` (or `mvn test`) from `backend/` and keep tests green.
4. Frontend: run `npm run build` from `frontend/` and fix TypeScript errors.
5. Update the README / `docs/ARCHITECTURE.md` when behaviour changes.
6. Open a PR with a short description of what changed and why.

## Ground rules

- No secrets, credentials, or real personal data in code, tests, or fixtures.
- No fake claims: demo data is demo data, and roadmap items stay in the Roadmap.
- Follow the existing style (Java 17, Spring Boot conventions; React + TypeScript,
  Tailwind utility classes). Prefer small, readable changes over clever ones.
- If a change touches money movement, idempotency, or fraud scoring, add or
  update a unit test that proves the behaviour.
