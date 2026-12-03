# spice-route
spice-route

## CI

GitHub Actions runs Gitleaks over the full Git history, scans backend Maven
dependencies with Trivy, and compiles/packages the backend before running its
tests and enforcing an 80% JaCoCo line-coverage minimum. Maven Central HTTP 429
responses are retried with bounded backoff. Coverage reports are generated at
`backend/target/site/jacoco/`.

Run the backend checks locally from `backend/`:

```shell
mvn clean package -DskipTests
mvn test
mvn verify -DskipTests
```
