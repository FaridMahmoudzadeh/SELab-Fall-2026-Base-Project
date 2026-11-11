# TDD experiment: enrollment rules

## Scope

The enrollment rules live in:

- `backend/src/main/java/ir/ac/sharif/selab/service/EnrollmentService.java`

The test harness lives in:

- `backend/src/test/experiments/tdd/java/ir/ac/sharif/selab/tdd/`

## Task

The baseline does not yet enforce this rule:

> Enrollment closes once the first assignment of a course has been published.

Work test-first:

1. Write a failing unit test for the missing rule and run the profile. Confirm
   it fails for the expected reason (red).
2. Make the smallest production change that satisfies the test (green).
3. Refactor only if the tests stay green.
4. Run the baseline tests to confirm that existing behavior is unchanged.

## Commands

From `backend/`:

```
# Windows PowerShell
.\mvnw.cmd -Ptdd test
.\mvnw.cmd test

# macOS / Linux
./mvnw -Ptdd test
./mvnw test
```

Do not edit the regression tests or use another experiment's fixtures.
