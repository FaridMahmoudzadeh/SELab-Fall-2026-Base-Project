# Refactoring experiment

## Scope

Work only on these files:

- `backend/src/main/java/ir/ac/sharif/selab/service/SubmissionService.java`
- `backend/src/main/java/ir/ac/sharif/selab/service/AssignmentService.java`

Behavior is protected by:

- `backend/src/test/java/ir/ac/sharif/selab/regression/SubmissionValidationRegressionTest.java`
- `backend/src/test/java/ir/ac/sharif/selab/regression/AssignmentVisibilityRegressionTest.java`

## Task

Improve the internal structure of the two services without changing any
observable behavior: keep the same HTTP status codes, Persian messages, and
domain outcomes. Apply the SOLID principles where they genuinely simplify the
code, and keep the result small and readable.

Keep the regression tests unchanged. Add a short design note describing the
problems you found and the refactorings you applied.

## Commands

From `backend/`:

```
# Windows PowerShell
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

The four deliberate teaching areas are the only intentionally rough parts of
the codebase. Do not spread changes to unrelated files.
