    # KAN-10 Header: manual test cases (draft for approval)

Ticket: https://petprojectpsy.atlassian.net/browse/KAN-10 (Update header text and fonts in the desktop version).
Status of this file: **approved by the owner. The P1 cases that can be automated are written (see "Automated" below); they compile but have not been run yet.**

Automated (in `src/test/java/com/psychologist/uitests/tests/header/`): TC-05, 06, 07, 08, 09, 31 in `HeaderLayoutTest`; TC-12 in `HeaderTextTest`; TC-13 (rules R1-R4), 15, 17 in `LanguageSwitcherTest`; TC-19 in `StickyHeaderTest`. Not automated on purpose: TC-13 R5 (anchor, not confirmed), TC-10 (P2), and the P1 cases that need a person (TC-01, 02, 03, 11, 21, 22, 27, 30).

Two expectations below differ from the site today and from the ticket's AC-8/AC-9, because the owner decided so (section 11): the Russian logo and title use "Екатерина", and the language switcher must work without JavaScript. Until the site is changed, TC-12 (Russian rows) and TC-26 are expected to **fail**; they describe the wanted behaviour.

## 0. Before you start

- Branch with the change: `claude/feature/KAN-10-header-text-fonts` (commit `d608888`). The ticket's PR is not merged yet, so a build from `main` or from the framework branch still has the OLD header (old logo name and fonts). Run the site from the KAN-10 branch, or after the merge.
- Run: `./mvnw spring-boot:run`, open http://localhost:8080/uk/ and http://localhost:8080/ru/.
- Do a hard refresh (Ctrl+F5) before every font or layout check, so cached CSS is not used.
- Fonts come from Google Fonts, so a network connection is needed (except in TC-24).
- Window width: set it in DevTools device toolbar (Responsive) or with a real window; where a check is about a pixel value, say which one you used in the result.
- Reference values (from the ticket): logo Cormorant Garamond 700, 24 px at 1100-1279 px, 28 px from 1280 px; nav Manrope 600; button Manrope 700; header height 76 px; header side padding 40 px (1100-1279) and 120 px (1280+); nav links at least 48 px tall; logo text "Катерина Сухорутченко" in both languages; tab title "Катерина Сухорутченко — психолог".

Priority: P1 = must pass before release, P2 = should pass, P3 = nice to have.
Auto = can be automated with Selenium later: **Yes** (DOM, URL, attributes, computed CSS), **Partly**, **No** (needs eyes).

## 1. Techniques used

| Technique | Where it is used | TCs |
| --- | --- | --- |
| Equivalence partitioning | width classes and languages | TC-01 to TC-04 |
| Boundary value analysis | 1099/1100/1101, 1279/1280/1281 px; right gap 40 and 120 px; logo size 24/28 px | TC-05 to TC-10 |
| Decision table | width class x language x fonts loaded; language switch x current page | TC-11 to TC-14 |
| State transition | language list (closed/open), mobile menu, sticky header | TC-15 to TC-20 |
| Pairwise (all pairs) | language x width x browser x zoom | TC-21 |
| Use case / scenario | a visitor's path through the header | TC-22, TC-23 |
| Error guessing | blocked fonts, zoom, no JavaScript, keyboard, wrong address | TC-24 to TC-29 |
| Checklist (standards) | contrast, focus, touch target | TC-30, TC-31 |

## 2. Equivalence partitioning

Partitions of window width: **A** below 700 px (mobile), **B** 700-1099 px (tablet, still the old header), **C** 1100-1279 px (new desktop, 40 px padding), **D** 1280 px and wider (new desktop, 120 px padding). Languages: **uk**, **ru**. One representative per partition: A = 390, B = 800, C = 1200, D = 1536.

### TC-01 Desktop header in partition C, both languages
- Technique: equivalence partitioning. AC: 1, 2, 3, 4, 8, 12. Priority: P1. Auto: Partly (computed styles: Yes; "looks right": No).
- Steps: open `/uk/` at 1200 px, then `/ru/`. Inspect the logo, a nav link, the "Записатися" button (DevTools > Computed).
- Expected (both languages): logo is Cormorant Garamond 700, 24 px, text "Катерина Сухорутченко" without "..."; nav links are Manrope 600; the button is Manrope 700; logo, 6 nav links, language switcher and button are in one row.

### TC-02 Desktop header in partition D, both languages
- Technique: equivalence partitioning. AC: 1, 2, 3, 4, 8, 12. Priority: P1. Auto: Partly.
- Steps: as TC-01 at 1536 px.
- Expected: as TC-01, but the logo is 28 px.

### TC-03 Old header in partition B
- Technique: equivalence partitioning. AC: 6. Priority: P1. Auto: Partly.
- Steps: open `/uk/` at 800 px.
- Expected: no desktop nav row; burger button visible; logo in Lora (not Cormorant); the header is unchanged compared with `main`.

### TC-04 Old header in partition A
- Technique: equivalence partitioning. AC: 6. Priority: P2. Auto: Partly.
- Steps: open `/ru/` at 390 px.
- Expected: same as TC-03; logo text is fully visible or wraps without overlapping the burger button.

## 3. Boundary value analysis

### TC-05 Switch point 1099 / 1100 / 1101 px
- Technique: BVA. AC: 6, 12. Priority: P1. Auto: Yes (set window width, check nav and burger visibility).
- Steps: open `/uk/` at 1099 px, 1100 px and 1101 px.
- Expected: at 1099 px burger button and old header (Lora logo). At 1100 px and 1101 px the desktop row with 6 nav links, no burger, Cormorant logo.

### TC-06 Logo size at 1279 / 1280 / 1281 px
- Technique: BVA. AC: 2. Priority: P1. Auto: Yes (computed `font-size`).
- Steps: at 1279, 1280 and 1281 px read the logo's computed font-size on `/uk/`.
- Expected: 24 px at 1279 px; 28 px at 1280 px and 1281 px.

### TC-07 Right gap at the lower boundary of C (1100 px) and at 1279 px
- Technique: BVA. AC: 14. Priority: P1. Auto: Yes (`getBoundingClientRect`).
- Steps: at 1100 px and 1279 px, measure the distance from the right edge of the "Записатися" button to the window edge, in `/uk/` and `/ru/`.
- Expected: at least 40 px in each of the four cases.

### TC-08 Right gap at 1280 px and 1536 px
- Technique: BVA. AC: 14. Priority: P1. Auto: Yes.
- Steps: as TC-07 at 1280 px and 1536 px.
- Expected: at least 120 px.

### TC-09 No overflow on the tightest width
- Technique: BVA (extreme: the smallest desktop width with the longest texts). AC: 12, 13. Priority: P1. Auto: Yes (`scrollWidth <= clientWidth`; nav link heights).
- Steps: at exactly 1100 px on `/uk/` and `/ru/`: check there is no horizontal page scroll; check each nav label stays on one line (height of each nav link equals its min height, 48 px).
- Expected: no horizontal scroll; no label wraps; the logo is not cut ("..." absent), the language switcher and button are not pushed to a second row.

### TC-10 Header height and nav link height around the boundaries
- Technique: BVA. AC: 16, 17. Priority: P2. Auto: Yes.
- Steps: at 1100, 1280 and 1536 px read the header height and the height of every nav link, the language button and the button.
- Expected: header 76 px; nav links 48 px; language button and "Записатися" at least 48 px.

## 4. Decision table

### TC-11 Fonts decision table (width class x language x fonts available)
- Technique: decision table. AC: 1-5, 7, 8. Priority: P1. Auto: Partly (computed `font-family`/`font-weight`: Yes; the real rendered font: No).

| Rule | Width | Language | Google Fonts loaded | Expected logo font | Expected nav / button font |
| --- | --- | --- | --- | --- | --- |
| R1 | >= 1100 | uk | yes | Cormorant Garamond 700 | Manrope 600 / 700 |
| R2 | >= 1100 | ru | yes | Cormorant Garamond 700 | Manrope 600 / 700 |
| R3 | >= 1100 | uk or ru | no (blocked) | fallback Georgia (serif), still bold and readable | fallback system sans-serif |
| R4 | < 1100 | uk or ru | yes | Lora (old header) | Nunito (old) |
| R5 | any | any | yes | footer logo, h1-h3: Lora; body text: Nunito (unchanged) | |

- Steps: run each rule; read computed styles; for "Rendered Fonts" in DevTools confirm the real font used.
- Expected: as in the table. R3 is the same as TC-24.

### TC-12 Header text decision table (language x element)
- Technique: decision table. AC: 8, 9, 10, 11. Priority: P1. Auto: Yes (compare with the messages files).

| Language | Logo text | Tab title | Nav labels | Button text |
| --- | --- | --- | --- | --- |
| uk | Катерина Сухорутченко | Катерина Сухорутченко — психолог | Про мене, Послуги, Портфоліо, Відгуки, Питання, Контакти | Записатися |
| ru | **Екатерина Сухорутченко** (owner's decision; the site still has "Катерина", so this row fails until `messages_ru.properties` is changed) | **Екатерина Сухорутченко — психолог** (same) | the Russian labels from `messages_ru.properties` | the Russian text from `messages_ru.properties` |

- Steps: open both pages; compare each visible string with the table and with the messages files.
- Expected: values as in the table; no `[square brackets]`, no `??key??` marks (missing message keys). The Russian labels are taken from the messages file because the ticket does not list them.
- Note: "Екатерина Сухорутченко" is one letter longer than "Катерина Сухорутченко", so repeat the fit checks of TC-09 on `/ru/` after the change.

### TC-13 Language switch decision table (current page x chosen language)
- Technique: decision table. AC: none directly (existing behaviour touched by header restyle). Priority: P1. Auto: Yes (URL and cookie).

| Rule | Current page | Choose | Expected address | Expected `lang` cookie |
| --- | --- | --- | --- | --- |
| R1 | `/uk/` | RU | `/ru/` | `ru` |
| R2 | `/ru/` | UK | `/uk/` | `uk` |
| R3 | `/uk/` | UK (the current one) | `/uk/` (no error) | `uk` |
| R4 | `/uk/privacy/` | RU | the same page in Russian: `/ru/privacy/` (owner confirmed) | `ru` |
| R5 | `/uk/#faq` (anchor) | RU | `/ru/` (my assumption: the link is built by the server, which never sees the `#faq` part, so the anchor is not kept; the owner did not comment on this row, confirm it) | `ru` |

- Steps: per rule, open the page, use the header language switcher, read the address bar and the `lang` cookie (DevTools > Application > Cookies).
- Expected: as in the table; the page language (`<html lang>`) matches the address; the header texts change language.

### TC-14 Root redirect uses the saved language
- Technique: decision table. AC: none (regression around the switcher). Priority: P2. Auto: Yes.

| Cookie `lang` | Open | Expected |
| --- | --- | --- |
| none | `/` | redirect to `/uk/` |
| `ru` | `/` | redirect to `/ru/` |
| `uk` | `/` | redirect to `/uk/` |

- Steps: clear cookies, open `/`, then choose RU in the switcher, open `/` again.
- Expected: as in the table.

## 5. State transition

### State model of the language list
States: **Closed** (list hidden, button `aria-expanded="false"`), **Open** (list visible, `aria-expanded="true"`). Events: click on the button, click outside, Escape, click on a language.

### TC-15 Closed to Open to Closed by the button
- Technique: state transition. AC: 17, 18. Priority: P1. Auto: Yes.
- Steps: click the language button; click it again.
- Expected: after the first click the list is visible and `aria-expanded="true"`; after the second click the list is hidden and `aria-expanded="false"`.

### TC-16 Open to Closed by a click outside
- Technique: state transition. AC: -. Priority: P2. Auto: Yes.
- Steps: open the list; click on empty page area, then repeat but click on a nav link.
- Expected: the list closes (and with the nav link, the page scrolls to the section).

### TC-17 Open to Closed by Escape, focus returns
- Technique: state transition. AC: 18. Priority: P1. Auto: Yes (`document.activeElement`).
- Steps: open the list with the keyboard (Tab to the button, Enter); press Escape.
- Expected: the list closes, `aria-expanded="false"`, focus is on the language button with a visible focus ring.

### TC-18 Invalid transitions do nothing
- Technique: state transition (negative transitions). AC: -. Priority: P3. Auto: Yes.
- Steps: with the list closed press Escape; with the list open click the button's inner arrow "▾"; open the list and click an item that is already selected (current language).
- Expected: no error in the console; Escape on a closed list changes nothing; the arrow click closes the list; choosing the current language keeps you on the same language page.

### TC-19 Sticky header: top and scrolled states
- Technique: state transition (page scroll position). AC: 15, 16. Priority: P1. Auto: Yes (`getBoundingClientRect().top`, height).
- Steps: at 1280 px scroll to the bottom of the page (footer), then back to the top; then click a nav link (for example "Контакти") that scrolls to a section.
- Expected: at every scroll position the header stays at the top of the window, height 76 px; after the nav jump the section title is not hidden under the header (note the offset); the header does not cover the content at the top of the page.

### TC-20 Mobile menu states below 1100 px (regression for AC-6)
- Technique: state transition. AC: 6. Priority: P2. Auto: Yes.
- Steps: at 800 px click the burger button; press Escape; open again and click a menu link; open and click the close button.
- Expected: menu opens full screen, `aria-expanded="true"`; Escape, a link click and the close button each close it; focus goes back to the burger button.

## 6. Pairwise (all pairs)

### TC-21 Combination run
- Technique: pairwise. AC: 1-5, 12-14. Priority: P1. Auto: Yes (width, language and browser as parameters; the framework starts Chrome and Edge).
- Factors: language (uk, ru), width (1100, 1280, 1536), browser (Chrome, Edge: owner's choice), zoom (100%, 150%). Full combination is 24 runs; the 6 rows below cover every pair of values of any two factors at least once (checked by hand against all 6 factor pairs).
- Steps: for each row run the "Check set": logo shows the full name in the right font and size; one row, no wrapping; no horizontal scroll; right gap at least 40 px (1100) / 120 px (1280, 1536); language switcher opens; sticky on scroll.

| Row | Language | Width | Browser | Zoom |
| --- | --- | --- | --- | --- |
| 1 | uk | 1100 | Chrome | 100% |
| 2 | ru | 1100 | Edge | 150% |
| 3 | ru | 1280 | Chrome | 100% |
| 4 | uk | 1280 | Edge | 150% |
| 5 | uk | 1536 | Chrome | 150% |
| 6 | ru | 1536 | Edge | 100% |

- Expected: Check set passes in every row. At 150% zoom the browser's CSS width shrinks (1100 px at 150% is about 733 CSS px, 1280 px about 853 CSS px, 1536 px about 1024 CSS px), so rows 2, 4 and 5 land in the old (tablet) header: in those rows verify the right header for the effective width instead (TC-03). Record the effective width in the result.

## 7. Use case / scenarios

### TC-22 Visitor reads in Ukrainian, switches to Russian, navigates
- Technique: use case. AC: 8, 10, 15, 19. Priority: P1. Auto: Yes.
- Steps: open `/uk/` at 1440 px; hover the nav link "Послуги"; click it; scroll further; click the language switcher and choose RU; click "Контакти" in the Russian header; click the logo.
- Expected: hover shows violet colour and underline; the page scrolls to Services with the header staying visible; the Russian page opens with the Russian header texts and the same logo name; the Contacts section opens; the logo click returns to the top of `/ru/` (the language stays Russian).

### TC-23 Booking shortcut from the header
- Technique: use case. AC: 4, 10. Priority: P2. Auto: Yes.
- Steps: on `/uk/` click the header "Записатися" button; then on `/ru/` do the same.
- Expected: the page scrolls to the booking section (`#booking`) in the same language; the button is the same size before and after the click (no layout jump).

## 8. Error guessing

### TC-24 Google Fonts blocked
- Technique: error guessing. AC: 5. Priority: P2. Auto: Partly.
- Steps: block `fonts.googleapis.com` and `fonts.gstatic.com` (DevTools > Network > Block request URL), hard refresh `/uk/` and `/ru/` at 1280 px.
- Expected: the header stays on one row and readable: logo falls back to Georgia, nav and button to the system sans-serif; no boxes in place of Cyrillic letters; no horizontal scroll. Fallback fonts may be wider, so check the fit; report if the row breaks.

### TC-25 Text-only enlargement and browser zoom 200%
- Technique: error guessing. AC: 12, 13. Priority: P2. Auto: No.
- Steps: at 1536 px set browser zoom to 200% (CSS width about 768 px), then 125%; also raise the minimum font size in the browser settings.
- Expected: at 200% the old header with the burger appears (TC-03), no overlapping; at 125% (effective about 1229 px) the desktop header still fits in one row; the focus ring is not cut off.

### TC-26 JavaScript turned off
- Technique: error guessing. AC: 20. Priority: P2. Auto: Partly (page source and links: Yes).
- Steps: disable JavaScript in DevTools (Command menu: "Disable JavaScript"), reload `/uk/` at 1280 px; click every nav link, the logo and the button; look at the language switcher.
- Expected: the header renders; every nav link, the logo and the button navigate correctly. The user can still switch the language without JavaScript (owner's decision): the language links are reachable and open the other language page. **Today this fails**: the language list has the `hidden` attribute and only JavaScript shows it, so the test is expected to fail until the site is changed.

### TC-27 Keyboard only: tab order and focus ring
- Technique: error guessing / keyboard. AC: 18. Priority: P1. Auto: Partly (order: Yes; the visible ring: No).
- Steps: from the top of `/uk/` at 1280 px press Tab repeatedly (skip link first), then Shift+Tab back; press Enter on a nav link and Space/Enter on the language button.
- Expected: order: skip link, logo, 6 nav links, language switcher, "Записатися" button; every stop shows the violet ring (3 px outline) without being cut off by the header edges; Enter on a link navigates; no keyboard trap in the language list (Tab moves through its items, Escape closes it). Repeat on `/ru/`.

### TC-28 Wrong or unusual language in the address
- Technique: error guessing. AC: -. Priority: P3. Auto: Yes.
- Steps: open `/en/`, `/UK/`, `/uk` (no trailing slash), `/ru/#unknown`.
- Expected: unknown language gives a 404 page; the others either open normally or redirect without a server error (note the exact behaviour); the header on the pages that open is the new header.

### TC-29 Header against very long or empty text values
- Technique: error guessing. AC: 12, 11. Priority: P3. Auto: No (needs a temporary change to the messages file).
- Steps: in a local copy temporarily make `site.name` 40 characters long, then remove a nav key (for example `nav.faq`); reload at 1100 px.
- Expected: no code change is needed for the long text beyond the fit (report if the row breaks: the logo uses `flex: none`, so it may push the nav); a missing key must show as a visible mark (`??nav.faq_uk??`) rather than an empty link, so the problem is noticed. Revert the change afterwards.

## 9. Checklist-based (accessibility)

### TC-30 Contrast of header text
- Technique: checklist (WCAG 2.1 AA). AC: 21. Priority: P1. Auto: No (use DevTools contrast tool or a checker).
- Steps: with a colour picker or DevTools, check the logo, nav link (normal and hover) and the button label against their background, in both languages.
- Expected: contrast at least 4.5:1 for normal text; at least 3:1 where the text counts as large (the 24/28 px bold logo).

### TC-31 Touch targets
- Technique: checklist. AC: 17. Priority: P1. Auto: Yes (`getBoundingClientRect().height`).
- Steps: at 1100, 1280 and 1536 px measure the height of the six nav links, the logo link, the language button and the "Записатися" button.
- Expected: every clickable item is at least 48 px tall. The language list items are measured too (open the list).

## 10. Traceability: acceptance criteria to test cases

| AC | Test cases |
| --- | --- |
| AC-1 logo font | TC-01, TC-02, TC-11 |
| AC-2 logo size | TC-01, TC-02, TC-06 |
| AC-3 nav font | TC-01, TC-02, TC-11 |
| AC-4 button font | TC-01, TC-02, TC-11, TC-23 |
| AC-5 Cyrillic rendering | TC-11, TC-24 |
| AC-6 below 1100 px unchanged | TC-03, TC-04, TC-05, TC-20 |
| AC-7 other fonts unchanged | TC-11 (rule R5) |
| AC-8 logo text | TC-01, TC-02, TC-12, TC-22 |
| AC-9 tab title | TC-12 |
| AC-10 labels unchanged | TC-12, TC-22, TC-23 |
| AC-11 texts from messages files | TC-12, TC-29 |
| AC-12 one row, no wrapping | TC-01, TC-02, TC-05, TC-09, TC-21, TC-25 |
| AC-13 no horizontal scroll | TC-09, TC-21, TC-25 |
| AC-14 right gap | TC-07, TC-08, TC-21 |
| AC-15 sticky | TC-19, TC-22 |
| AC-16 height 76 px | TC-10, TC-19 |
| AC-17 touch targets | TC-10, TC-15, TC-31 |
| AC-18 focus ring and order | TC-15, TC-17, TC-27 |
| AC-19 hover | TC-22 |
| AC-20 JavaScript off | TC-26 |
| AC-21 contrast | TC-30 |
| AC-22 build passes | not a UI case: `./mvnw -B verify` |
| AC-23 `src/test/` unchanged | not a UI case: no longer true for this branch (the UI framework now lives in `src/test/`, a separate task) |

## 11. Owner's decisions and what follows

| # | Question | Answer | Effect |
| --- | --- | --- | --- |
| 1 | Russian page uses "Екатерина"? | Yes | TC-12 Russian row changed. Needs a site change in `messages_ru.properties` (`site.name`, `meta.title`) and a ticket update: AC-8 and AC-9 say the same text in both languages. |
| 2 | Switching the language on `/uk/privacy/` keeps the same page? | Yes | TC-13 R4 confirmed. R5 (anchor) is my assumption, not confirmed. |
| 3 | Language switcher works without JavaScript? | Yes | TC-26 changed. The site does not do this today: it needs a site change (for example, show the language links by default and let JavaScript turn them into a dropdown), probably its own ticket. |
| 4 | Browsers | Chrome, Edge | TC-21 reduced to 6 rows. |
| 5 | What to automate first | "start with file with TC's" | I read this as: finish and approve this file first. No automated tests until you approve it. |

Still open: AC-23 in the ticket ("nothing in `src/test/` was changed") is out of date. The three site changes above (Russian name, switcher without JavaScript, ticket text) are not part of this file and I have not made them.

When you approve the file, tell me which cases to automate first. My suggestion stays: the P1 cases marked Auto = Yes (TC-05, 06, 07, 08, 09, 10, 12, 13, 15, 17, 19, 31). TC-12 (Russian) and TC-26 will fail until the site changes are made.
