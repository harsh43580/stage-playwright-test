# stage-playwright-test

Java + Playwright real-device test suite for LambdaTest (Android via `chromium.connect()`, iOS via `webkit.connect()`). PROD only.

Tests run with **TestNG** and **Apache Maven** (`maven-compiler-plugin` + `maven-surefire-plugin`).

## Structure

```
stage-playwright-test/
├── pom.xml
├── .gitignore
└── src/test/
    ├── java/com/lambdatest/
    │   ├── AndroidTest.java          (29 Playwright commands, Android real device)
    │   ├── IosTest.java              (25 Playwright commands, iOS real device)
    │   └── HarryAndDavidTest.java    (Harry & David UAT popup handling)
    └── resources/
        └── testng.xml
```

## Prerequisites

- Java 11+
- Maven

## Setup

Credentials are read from environment variables (not hardcoded — rotate any keys that were
ever pasted into chat or committed in plaintext, since they're compromised the moment they leave your machine).

**PowerShell:**
```powershell
$env:LT_USERNAME = "your-lambdatest-username"
$env:LT_ACCESS_KEY = "your-lambdatest-access-key"
```
These only last for the current terminal session. To persist across sessions (new terminals only, current one won't pick it up):
```powershell
[System.Environment]::SetEnvironmentVariable("LT_USERNAME", "your-lambdatest-username", "User")
[System.Environment]::SetEnvironmentVariable("LT_ACCESS_KEY", "your-lambdatest-access-key", "User")
```

**bash/macOS/Linux:**
```bash
export LT_USERNAME="your-lambdatest-username"
export LT_ACCESS_KEY="your-lambdatest-access-key"
```

Then compile:

```bash
mvn clean test-compile
```

## Run

### TestNG (recommended)

Apache Surefire runs the suite in `src/test/resources/testng.xml`.

**PowerShell** — use `--%` (stop-parsing token) so Maven receives `-D` flags correctly; without it, PowerShell mangles the quoting and Maven throws "Unknown lifecycle phase" errors:
```powershell
mvn --% clean test
mvn --% test -DsuiteXmlFile=src/test/resources/testng.xml
```

**bash/macOS/Linux:**
```bash
mvn clean test
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

To run a single class, comment out the other `<test>` blocks in `testng.xml`, or use exec (below).

### exec:java (single class)

**PowerShell:**
```powershell
mvn --% exec:java -Dexec.mainClass=com.lambdatest.AndroidTest -q
mvn --% exec:java -Dexec.mainClass=com.lambdatest.IosTest -q
mvn --% exec:java -Dexec.mainClass=com.lambdatest.HarryAndDavidTest -q
```

**bash/macOS/Linux:**
```bash
mvn exec:java -Dexec.mainClass="com.lambdatest.AndroidTest" -q
mvn exec:java -Dexec.mainClass="com.lambdatest.IosTest" -q
mvn exec:java -Dexec.mainClass="com.lambdatest.HarryAndDavidTest" -q
```

No `-Dexec.args` needed anymore — stage/prod switching has been removed, both scripts connect straight to LambdaTest prod (`wss://cdp.lambdatest.com/playwright`).

## Test target

`https://myweb-two-tawny-vazidpw.vercel.app/forms`

## Notification popup handling

Both scripts run a `dismissNotificationPrompt` step right after `goto`. It waits up to 4s for
Chrome's native "Notifications make things easier" priming dialog and clicks **No thanks** if
it appears. If the popup never shows, it logs that and the run continues normally — it's a
safe no-op, not a hard dependency.

If you point either script at a different site and the popup text/wording differs (e.g. "Not now"
instead of "No thanks"), update the `getByText("No thanks")` call in `dismissChromeNotificationPrompt`
accordingly.

## Notes

- Tests live under `src/test/java` and are driven by TestNG (`org.testng`) plus Apache Maven
  plugins (`maven-compiler-plugin`, `maven-surefire-plugin`).
- `pom.xml` adds `com.google.code.gson:gson:2.11.0` as an explicit dependency — the original
  source imports `com.google.gson.*` but the pom you shared didn't declare it, which would have
  failed at compile time.
- Android reuses the existing LambdaTest-provided context/page; iOS opens a fresh context/page
  and closes it in a `finally` block.
- Stage environment (`stage-cdp.lambdatestinternal.com`) has been removed entirely — if you need
  it back later, it required different/internal credentials than prod, which was the source of
  the earlier 401 errors.