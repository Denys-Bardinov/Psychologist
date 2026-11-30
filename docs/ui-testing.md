# UI test framework: infrastructure description

**Status: base structure created (phase 1 skeleton, compiled but not yet run end to end). Everything marked "planned" is not implemented.** Decisions marked "open" need the owner's answer.

Stack: Java 25, Selenium WebDriver, JUnit 5, Allure Report, fluent Page Object Model, Maven.

## 1. Goals
- Give a Jira key, a Jira link or a written User Story (for example `Automate KAN-123`) and get working UI tests, a run, and a report.
- Tests read as business scenarios. Locators and Selenium details stay out of the tests.
- One reliable end-to-end test first, then grow coverage without rebuilding the foundation.

## 2. Current state (verified in the repository)
- App: Spring Boot 3.5.16, Java 25, Thymeleaf, one-page site (`/uk/`, `/ru/`), booking form as JSON API (`POST /api/booking`).
- Existing tests: `src/test/java/com/psychologist/site/SiteTests.java`, 8 MockMvc tests (redirects, sections, translations, privacy page, 404, booking API). No browser tests.
- CI: `.github/workflows/ci.yml` runs `./mvnw -B verify` on Temurin 25 and uploads the jar on pull requests.
- `CLAUDE.md` forbids changes under the root `src/test/` and test dependencies in the app `pom.xml`; the Selenium framework is to be "built and owned separately".
- Stable hooks already in the templates: ids `f-name`, `f-contact`, `f-type`, `f-time`, `f-msg`, `f-consent`; attributes `data-booking`, `data-submit`, `data-error-summary`, `data-state="success|fail"`, `data-retry`, `data-again`, `data-menu-open`, `data-cookie-choice`, `data-lang-switcher`; section ids `about`, `services`, `portfolio`, `reviews`, `faq`, `booking`, `contacts`.
- Not verified yet: Selenium and Allure on Java 25, Selenium Manager driver download in CI, Chrome on the CI runner, network interception support.

## 3. Location and build (decided by the owner)
The UI framework lives in the app's own test tree: `src/test/java/com/psychologist/uitests/` (framework, page objects and tests together), with resources in `src/test/resources/`.

- The root `pom.xml` has `selenium-java` and `allure-jupiter` as test dependencies. JUnit 5 and AssertJ come from `spring-boot-starter-test`, which manages JUnit 5.12.2, so the framework code must work on that version.
- Tests tagged `ui` need a running site and a browser. The default build skips them (`excludedGroups` = `ui`), so `./mvnw -B verify` in CI is unaffected. The Maven profile `ui-tests` turns the exclusion off.
- `CLAUDE.md` and the review skill still say that `src/test/` is off-limits and that tests are a separate framework. They must be updated by the owner to match this decision.
- Pinned versions (checked on Maven Central): Selenium 4.53.0, Allure 2.35.6.

## 4. Directory tree
```
src/test/java/com/psychologist/uitests/      NEW (all UI test code)
  config/Browser.java, UiConfig.java         immutable settings        (created)
  driver/WebDriverFactory.java               builds one driver         (created)
  junit/BrowserExtension.java                lifecycle, injection, failure artifacts (created)
  pages/                                     Site, Language, HomePage  (created); PrivacyPage (planned)
  components/                                SiteHeader (created); LanguageSwitcher, CookieBanner, BookingForm (planned)
  data/BookingData.java                      synthetic test data       (planned)
  tests/smoke/HomePageSmokeTest.java         (created); tests/regression/ (planned)
src/test/resources/                          junit-platform.properties, allure.properties (created)
pom.xml                                      EDIT: selenium + allure test dependencies, surefire exclusion, profile ui-tests
src/test/java/com/psychologist/site/         existing app tests folder
.github/workflows/ci.yml                     EXISTS, unchanged
.github/workflows/ui-tests.yml               NEW (needs owner approval)
.claude/skills/automate-story/SKILL.md       NEW
docs/ui-testing.md                           NEW (this file)
CLAUDE.md                                    EDIT (short rules and a pointer)
```

## 5. WebDriver lifecycle and Singleton
- `BrowserExtension` (JUnit 5: `ParameterResolver`, `BeforeEachCallback`, `AfterTestExecutionCallback`) creates one browser per test and keeps it in the method-level `ExtensionContext.Store` as a `CloseableResource`, so the browser closes even when setup or the test fails.
- Tests receive a page object as a parameter. Page objects receive the driver through their constructor.
- On failure, `afterTestExecution` (when an execution exception is present) attaches a screenshot, the page source and the URL to Allure before the browser closes.
- Parallel runs are safe: no static or shared state; each test has its own session, cookies and data.
- **Singleton is used only for** loading the immutable `UiConfig` once. `UiConfig` is passed in by the extension, not read through a static getter from page objects.
- **Singleton is not used for** the WebDriver (the site stores `lang` and `cookie_consent` cookies, so a shared browser leaks state, breaks parallel runs, and one failure poisons later tests), page objects, test data or the Allure lifecycle.

## 6. Fluent Page Object Model
- Actions are meaningful and chainable. An action returns the current page or component, or the next page when it navigates.
- Locators, Selenium calls and explicit waits live inside page objects and reusable components. An action waits for the state it causes (for example `submit()` waits until sending finishes).
- Business assertions stay in the test. Page objects expose queries (`isSuccessShown()`, `errorFor(field)`, `visibleErrors()`); there are no `verifyX` or `assertX` methods in page objects.
- Reusable components for blocks that repeat on pages. Pages expose them as `header()`, `booking()` and so on.
- No workflow layer for now. It is added only when a reusable business action spans several pages (the site is one page plus a privacy page).
- Composition over deep inheritance. No generic Selenium wrapper or factory layers.

Illustrative scenario (not implemented):
```java
var booking = site.open(UK)
        .acceptCookies()
        .goToBooking()
        .fillName(data.name())
        .chooseContact(PHONE).fillContact(data.phone())
        .giveConsent()
        .submit();

assertThat(booking.isSuccessShown()).isTrue();
```

## 7. Reliability rules
- Locator order: ids and `data-*` attributes, then `name`, then `href` anchors. Never visible text (the same tests run in uk and ru).
- Explicit waits on observable states only (`[data-state=success]` visible, `aria-busy` cleared). No `Thread.sleep`, no blanket retries.
- Tests pre-set the `cookie_consent` cookie because the banner covers parts of a fresh page; only the cookie banner tests skip this.
- A server failure (booking fail state) is produced by network interception returning 500, because the UI cannot trigger it. Chrome/Edge only; tagged accordingly.
- Font checks assert the computed `font-family`. "Font actually loaded" depends on Google Fonts and goes under a separate tag.
- Missing stable selectors are reported as a product dependency; locators are not guessed.

## 8. Configuration, data and environments
- Settings: `UI_BASE_URL` (default `http://localhost:8080`), `UI_BROWSER` (chrome, firefox, edge), `UI_HEADLESS`, timeouts. Precedence: system property, environment variable, committed defaults.
- No credentials are needed today (no logins, no database). Nothing secret goes into the repository or into reports.
- Booking data is synthetic and obviously fake, created per test. Nothing is persisted, so there is nothing to clean up. When a real booking notifier exists, add a test double for it (a product dependency).
- API-level booking rules stay in `SiteTests`; UI tests do not duplicate them.

## 9. Running
Local:
```
./mvnw spring-boot:run                       (start the site, in one terminal)
./mvnw -B test -Pui-tests -Dgroups=smoke     (run the UI smoke tests, in another)
```

Settings, as system properties (`-Dui.baseUrl=...`) or environment variables:

| Setting | Variable | Default |
| --- | --- | --- |
| `ui.baseUrl` | `UI_BASE_URL` | `http://localhost:8080` |
| `ui.browser` | `UI_BROWSER` | `chrome` (`firefox`, `edge`) |
| `ui.headless` | `UI_HEADLESS` | `true` |
| `ui.timeoutSeconds` | `UI_TIMEOUT_SECONDS` | `10` |
| `ui.windowWidth`, `ui.windowHeight` | `UI_WINDOW_WIDTH`, `UI_WINDOW_HEIGHT` | `1440`, `900` |

Allure results are written to `target/allure-results`. Needs Java 25 and Chrome (Selenium Manager downloads the driver).
CI (`ui-tests.yml`, needs owner approval): reuse the jar from the build, start it, poll `/uk/` until it returns 200, then run the smoke suite on every pull request. The regression suite (Firefox and Edge added) runs nightly and on demand. `allure-results` and screenshots upload with `if: always()`. The Allure report is generated in CI and uploaded as an artifact. Publishing to GitHub Pages is deferred because Pages already serves the placeholder from `deploy.yml`.

Parallel execution prerequisites: JUnit parallel settings in `junit-platform.properties`, 2 to 4 threads, one browser per test, no shared data.

## 10. Allure and traceability
- `@Issue("KAN-5")` on tests, with `allure.link.issue.pattern=https://petprojectpsy.atlassian.net/browse/{}`.
- Acceptance criteria are carried by `@Tag` or `@Description` (a small custom annotation only if that proves too clumsy).
- Steps use `Allure.step(...)` lambdas inside page object methods; the AspectJ agent is avoided (Java 25 risk).
- Readable `@DisplayName`s. Fake data only, so reports contain nothing sensitive.

## 11. Story-driven workflow ("Automate KAN-123")
`CLAUDE.md` holds the short, always-loaded rules: where UI tests live, the root `src/test/` is off-limits, no global driver, no `Thread.sleep`, no text-based locators, no credentials in the repository, `@Issue` on every test, the run commands, and a pointer to the skill.

The skill `.claude/skills/automate-story/SKILL.md` holds the procedure:
1. **Gather context.** Read the issue and comments (Jira read-only), linked documents, the affected templates, existing tests and page objects. Flag disagreements between Jira and the code; do not change the expected result to match the code.
2. **Decide coverage.** Map acceptance criteria to existing tests and gaps. Choose UI, API or unit level. Add negative, boundary and role cases only where the requirements or risk justify them.
3. **Implement.** Write or update the tests with the existing components. Ask a focused question only when the answer changes the expected result or blocks the work. Stay in scope; no product code changes.
4. **Verify.** Build and run the affected tests. Where practical, break an assertion on purpose to prove it can fail. A green build is not a passing UI test.
5. **Report.** Files changed, AC-to-test mapping, commands actually run and results, Allure location, remaining gaps and blockers.

One-time setup: allow read-only Jira tools and `./mvnw -f ui-tests/pom.xml *` in the permissions; Jira writes stay on request only; check whether the Jira tool returns issue links.

## 12. Phases
| Phase | Work | Done when |
|---|---|---|
| 0 | Owner decisions (section 14) | Answers recorded |
| 1 | `ui-tests` skeleton, config, extension, `HomePage`, one smoke test | Smoke test green locally; `allure-results` produced; a deliberate failure attaches a screenshot and leaves no driver process |
| 2 | Booking pilot suite | Pilot tests pass in uk and ru and each one catches a deliberate break |
| 3 | `ui-tests.yml` | Smoke job green on a PR; artifacts upload even on failure |
| 4 | `CLAUDE.md` section, `automate-story` skill, this document kept current | A dry run of `Automate KAN-5` follows all five steps |
| 5 | Parallel runs, nightly regression, Firefox and Edge, header checks from KAN-10 | Suites stable over repeated runs |

## 13. Pilot: booking form
Source: KAN-5 section 7 ("the form rejects invalid input and spam, and shows clear success and error messages") and the form states listed in KAN-6.
- Smoke: a valid submission shows the success state (uk and ru).
- Smoke: an empty submission shows the three field errors and the summary and sends no request.
- Regression: switching the contact method changes label, input type and error text and clears the value.
- Regression: a server 500 shows the fail state; retry keeps what was typed.
- Regression: "book again" resets the form.
- Gap, not testable: the email to the psychologist within 1 minute and the confirmation email are not implemented (`LoggingBookingNotifier` only logs).
- Spec versus implementation differences to flag: KAN-5 lists a format field, honeypot and captcha, rate limiting and a map in Contacts; the code has a contact method plus contact value, a free-text time field, no spam protection, and no map (client decision in `CLAUDE.md`).

## 14. Risks and open questions
Blockers:
1. ~~Location and ownership~~ Decided: the framework lives in the root `src/test/`. `CLAUDE.md` and the review skill still need updating to match.
2. Pilot Story: KAN-5 is a project plan, not a feature Story. Accept the booking-form slice or write a Story. Blocks phase 2.
3. CI approval: `CLAUDE.md` requires the owner's go-ahead for CI changes. Blocks phase 3 only.

Can wait: Safari and mobile browsers (need a cloud grid; KAN-5 requires them), Allure on GitHub Pages, a notifier test double, per-AC Allure labels, exact-copy checks against the messages files, visual regression.

Risks: Selenium and Allure on Java 25; Google Fonts and driver downloads making CI flaky; the cookie banner and the sticky header intercepting clicks; network interception being Chrome-only.
