# Design patterns experiment

## Scope

Work only on these files:

- `backend/src/main/java/ir/ac/sharif/selab/service/AnnouncementService.java`
- `backend/src/main/java/ir/ac/sharif/selab/service/GradeScale.java`

Behavior is protected by:

- `backend/src/test/java/ir/ac/sharif/selab/regression/AnnouncementFanoutRegressionTest.java`
- `backend/src/test/java/ir/ac/sharif/selab/regression/GradeScaleRegressionTest.java`

## Task

Introduce abstractions where they reduce coupling or make a concept explicit.
Keep the public behavior and the Persian response text unchanged. Justify each
abstraction in a short design note: what varies, what stays fixed, and why the
chosen structure fits.

Keep the regression tests unchanged. Do not add patterns that the current
behavior does not need.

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
