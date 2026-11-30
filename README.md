# Psychologist website

Landing page for a psychologist: general info, services and prices, portfolio, reviews, FAQ, booking form, social links. Ukrainian first, Russian second, English can be added.

Design: see design/HANDOFF.md and design/source/.
Branching and pull request rules: see [CONTRIBUTING.md](CONTRIBUTING.md). CI/CD: see [docs/ci-cd.md](docs/ci-cd.md).

## Tech
Java 25, Spring Boot 3, Thymeleaf templates, Maven. Plain CSS and a small plain JavaScript file for the interactive parts.

## Run it locally
Needs only Java 25 (check with `java -version`). Maven is downloaded automatically by the Maven Wrapper on the first run.

Windows (cmd or PowerShell):
```
mvnw spring-boot:run
```
macOS / Linux / Git Bash:
```
./mvnw spring-boot:run
```
Open http://localhost:8080 (redirects to `/uk/`; Russian is `/ru/`). Stop with Ctrl+C. Run the tests with `mvnw verify`.

## Where things are
| What | Where |
| --- | --- |
| Texts (Ukrainian / Russian) | `src/main/resources/messages_uk.properties`, `messages_ru.properties` |
| Phone, email, social links | `src/main/resources/application.properties` (`site.*`) |
| Page sections (HTML) | `src/main/resources/templates/sections/` (one file per section) |
| Header, footer, chat button, cookie banner | `src/main/resources/templates/fragments/layout.html` |
| Styles (colours, fonts, breakpoints 700 / 1100 px) | `src/main/resources/static/css/site.css` |
| Menu, slider, modal, form logic in the browser | `src/main/resources/static/js/site.js` |
| Page routes, languages | `src/main/java/com/psychologist/site/web/` |
| Booking form on the server | `src/main/java/com/psychologist/site/booking/` |
| Browser (Selenium) UI tests | `src/test/java/com/psychologist/uitests/` (see [docs/ui-testing.md](docs/ui-testing.md)) |

To add a service, portfolio work, review or FAQ item, add the next numbered keys (for example `services.4.title`, `services.4.text`, ...) to both messages files.

## Claude files
| What | Where |
| --- | --- |
| Project rules for Claude | `CLAUDE.md` |
| Review skill for pull requests (`psychologist-site-review`) | `.claude/skills/` |
| Hook that checks the Ukrainian and Russian message files have the same keys after an edit | `.claude/settings.json` and `.claude/hooks/check-message-keys.sh` |

`.claude/settings.json` is shared, so the hook runs for everyone who opens the project in Claude Code. It only reads the two message files and needs bash (Git Bash on Windows).

## Open items
- Real content: texts, photos, prices, contacts (everything in `[brackets]` is a placeholder).
- Where booking requests go (email, Telegram bot, Google Sheet). For now `LoggingBookingNotifier` only writes them to the log.
- A host for the Java app (GitHub Pages cannot run it).
- Russian texts are a draft and need a native speaker's review.
