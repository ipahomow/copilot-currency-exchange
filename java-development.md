# Java Development Workflow

This workflow must be followed for ALL code changes in Java projects.

## Workflow Steps

### Step 1: Implement Code
- Write the implementation code
- Follow existing code patterns and architecture
- Ensure code compiles without errors

### Step 2: Write Tests
- Write unit tests for new logic
- Write integration tests if the change affects external integrations
- Follow existing test patterns in the project

### Step 3: Run Tests
- Run the specific test(s) for the new code:
  ```bash
  ./mvnw test -Dtest=TestClassName
  ```
- Or run all tests:
  ```bash
  ./mvnw clean verify
  ```

### Step 4: Handle Test Results

**If tests PASS:**
- Proceed to commit and push
- Use descriptive commit message

**If tests FAIL:**
- Analyze the failure
- Fix the code or test (whichever is incorrect)
- Return to Step 3 and run tests again
- Repeat until all tests pass

### Step 5: Commit and Push
- Only commit when ALL tests for the new logic pass
- Never commit broken code
- Never push with failing tests

## Critical Rules

1. **NO COMMIT WITHOUT GREEN TESTS** - Do not commit or push until all related tests pass
2. **TEST BEFORE COMMIT** - Always verify tests pass immediately before committing
3. **FIX AND RETRY** - If a test fails, fix it and run again; do not skip or ignore failures
4. **ITERATIVE FIXING** - Continue the fix-run cycle until success

## Test Commands Reference

```bash
# Run single test class
./mvnw test -Dtest=MyTest

# Run single test method
./mvnw test -Dtest=MyTest#methodName

# Run all unit tests
./mvnw test

# Run all tests including integration
./mvnw verify

# Run with output
./mvnw test -Dtest=MyTest -X
```

## Commit Only After

- [ ] Implementation complete
- [ ] Tests written
- [ ] All tests pass
- [ ] No compilation errors
