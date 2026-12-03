# spice-route
spice-route

## CI

GitHub Actions runs Gitleaks over the full Git history, scans backend Maven
dependencies with Trivy, and compiles/packages the backend before running its
tests and enforcing an 80% JaCoCo line-coverage minimum. Maven Central HTTP 429
responses are retried with bounded backoff. Coverage reports are generated at
`backend/target/site/jacoco/` in HTML, XML, and CSV formats. Maven logs are
written to `backend/ci-logs/`. CI uploads both directories as the
`backend-report-and-logs-<run-id>` artifact, even when a build step fails.

Run the backend checks locally from `backend/` using Git Bash. These commands
write separate Maven logs to `ci-logs/`:

```shell
MAVEN_LOG_FILE=ci-logs/compile-package.log bash ../.github/scripts/maven-retry.sh --batch-mode --no-transfer-progress clean package -DskipTests
MAVEN_LOG_FILE=ci-logs/tests.log bash ../.github/scripts/maven-retry.sh --batch-mode --no-transfer-progress test
MAVEN_LOG_FILE=ci-logs/jacoco-coverage.log bash ../.github/scripts/maven-retry.sh --batch-mode --no-transfer-progress verify -DskipTests
```
