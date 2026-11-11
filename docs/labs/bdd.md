# BDD experiment: submission and review scenarios

## Scope

The executable feature files are in:

- `backend/src/test/experiments/bdd/resources/features/`

The glue code is in:

- `backend/src/test/experiments/bdd/java/ir/ac/sharif/selab/bdd/`

Today every scenario passes. Some of them are intentionally poor examples of
Gherkin and step design.

## Task

1. Read every scenario and identify the problematic ones.
2. Explain each problem in a short analysis document (for example, imperative
   UI wording, several behaviors in one scenario, vague outcomes, misuse of
   `Background`, weak data variation, or implementation details in steps).
3. Rewrite the poor scenarios so that `Given` states a precondition, `When`
   states the single action under test, and `Then` states an observable
   outcome. Use `Background` only for genuinely shared preconditions and keep
   scenarios independent.
4. Add at least one new scenario or `Scenario Outline` with the required step
   definitions. Use an outline only when data variations justify it.
5. Keep every scenario green and do not change production behavior.

## Commands

From `backend/`:

```
# Windows PowerShell
.\mvnw.cmd -Pbdd test
.\mvnw.cmd test

# macOS / Linux
./mvnw -Pbdd test
./mvnw test
```

Do not edit the regression tests or use another experiment's fixtures.
