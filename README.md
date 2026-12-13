# Hisaab

A simple, fully offline Android app to track daily **income, expenses and
savings** — made for people who earn in one currency and think in another.
Pick your preferred currency from **175 world currencies**, keep accounts in
any currency, and see amounts with their proper symbols.

<!-- Screenshots go here: Home, Add Entry, Reports.
     Use sample/demo data only — never real balances, names or photos. -->

## Download

**[⬇ Download the latest APK (v3.1)](https://github.com/mrbrown-mi/Hisaab/releases/tag/v3.1)**

1. Download `Hisaab.apk` from the release page.
2. Open it on your Android phone and allow "Install unknown apps" for your
   browser/file manager when Android asks. Play Protect may warn that it
   hasn't seen this developer before — that's expected for apps installed
   outside the Play Store; tap **More details → Install anyway** if you
   downloaded it from this repository.
3. Tap **Install**, then open Hisaab and tap **Start fresh**
   (or **Restore backup** if you already have a backup file).

No account, no sign-up, no internet needed. Package name: `com.tracker.hisaab`.

### Upgrading from Hisaab Tracker?

Hisaab has a new package name, so Android installs it as a **new app**
alongside the old one — your data does not move automatically. To migrate:

1. In the old app: **Settings → Data & Backup → Save backup**.
2. Install Hisaab and choose **Restore backup** on first run.
3. Check your balance and entries, then uninstall the old app.

Old backups restore fully — entries, accounts, categories, templates, loans,
goals, budgets, profile photo and receipts.

## Features

- **Every currency:** 175 ISO currencies with a searchable picker, your
  preferred main currency, accounts/budgets/goals/loans in any currency, and
  manual exchange rates to your main currency
- **Symbol amounts:** $ € £ ৳ ¥ ₹ and more — including the **new Saudi riyal
  symbol** and UAE dirham symbol, drawn in-app so they display on every phone
- **In / Out / Kept** at a glance, with month-by-month comparison
- Quick entry: name, date & time, amount with built-in calculator,
  account and category chips, optional **receipt photo**
- Accounts with opening balances, transfers and balance adjustments
- Weekly/monthly **budgets** and savings **goals** with per-month guidance
- **Loans** tracking (lent/borrowed with repayments), entry templates,
  People & Places tagging
- Week/month/year reports, category breakdowns and spending insights
- Account and category detail screens; swipe transactions to edit/delete
- **Import from Paisa** (CSV) with duplicate detection
- Full **backup & restore** to a single file, plus CSV export
- Time-of-day greeting with a daily economy quote (120 lines), light/dark
  themes, accent colours, changeable emoji icons for accounts and categories
- Organized Settings with sticky headers and scroll-position memory

## Privacy

Hisaab works **100% offline** — it requests **no permissions** (no INTERNET)
and collects nothing. Android Auto Backup is disabled, so your data stays in
private storage on your phone and is never copied to the cloud. The only way
data leaves the app is a backup or CSV file you export yourself.
Uninstalling the app deletes its data, so export a backup from
**Settings → Data & Backup** before uninstalling or changing phones.

## Build from source

Requires JDK 17 and Android SDK platform 36 + build-tools 36.0.0.
Point `build.sh` at your JDK/SDK (`JAVA_HOME`, `SDK`), then run:

    ./build.sh

Binary icon/logo assets are stored base64-encoded in `assets-base64/` and
restored automatically by `restore-assets.sh` on first build. The signing
keystore is generated on first build under `private/` — back it up, because
future updates must be signed with the same key to install over an existing
copy. `./build-aab.sh` builds a signed Android App Bundle for Google Play
(requires bundletool and a prior `./build.sh`).

JVM tests (164 checks):

    javac -encoding UTF-8 -d test/classes \
      src/com/tracker/hisaab/CsvImporter.java \
      src/com/tracker/hisaab/Logic.java \
      src/com/tracker/hisaab/Currencies.java \
      test/CsvImporterTest.java
    java -cp test/classes CsvImporterTest test

## Acknowledgements

Inspired by the Paisa expense tracker's user experience. Hisaab is an
independent app with original code and design, and is not affiliated with or
endorsed by Paisa or its developer.

## Built with Muse

Hisaab was designed and built with **Muse**, Mohammad's personal AI agent —
from the first expense-tracker idea through multi-currency design, Paisa CSV
import, receipt attachments, and this release.

---

## Developer notes

Native Java, programmatic UI, no AndroidX/Gradle. Data is stored as JSON in
app-private storage; receipts are private image files included in backups.
Arithmetic: spendable balance = opening + income − expenses − savings set
aside ± transfers; transfers and balance adjustments affect balances only,
never In/Out/Kept, reports, budgets or goals.

**v3.1 (versionCode 15, 13 December 2026):** renamed to Hisaab, package
`com.tracker.hisaab` (installs as a new app — migrate via backup/restore).
All-currency support (175 ISO codes), symbol-only amounts with the new Saudi
riyal sign (U+20C1) and UAE dirham sign (U+20C3) drawn as vector spans, new
wallet logo and bottom-nav line icons, sticky Settings header, bottom nav
hidden in Settings, fully curved transaction-row corners, Android Auto Backup
disabled, targetSdk 36, 120 economy quotes. Tests: 164 JVM checks.
