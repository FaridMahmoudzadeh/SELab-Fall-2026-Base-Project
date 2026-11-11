# Coverage and mutation testing experiment

## Scope

The coverage suite exercises grading and reporting:

- `backend/src/main/java/ir/ac/sharif/selab/service/SubmissionService.java`
- `backend/src/main/java/ir/ac/sharif/selab/service/ReportService.java`

The suite lives in:

- `backend/src/test/experiments/coverage/java/ir/ac/sharif/selab/coverage/`

## Task

The baseline suite contains a small number of passing happy-path tests, so
coverage is measurable but incomplete. In this experiment:

1. Add JaCoCo to the `coverage` profile and record the starting line and branch
   coverage before adding any test.
2. Add tests for the uncovered grading and reporting paths.
3. Record the final coverage and compare it with the starting value.
4. Add mutation testing (PIT) for the same scope and record the mutation score.

Write the numbers of the before/after runs in your experiment report. Do not
change production behavior; the baseline tests must stay green.

## Commands

From `backend/`:

```
# Windows PowerShell
.\mvnw.cmd -Pcoverage test
.\mvnw.cmd test

# macOS / Linux
./mvnw -Pcoverage test
./mvnw test
```

Do not edit the regression tests or use another experiment's fixtures.
