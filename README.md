# Hisaab Tracker

A simple, fully offline Android app to track daily **income, expenses and
savings** — made for people who earn in one currency and think in another.
Supports **SAR and BDT**, with a switchable main currency.

<!-- Screenshots go here: Home, Add Entry, Reports.
     Use sample/demo data only — never real balances, names or photos. -->

## Download

**[⬇ Download the latest APK (v2.9)](https://github.com/mrbrown-mi/Hisaab/releases/tag/v2.9)**

1. Download `HisaabTracker.apk` from the release page.
2. Open it on your Android phone and allow "Install unknown apps" for your
   browser/file manager when Android asks.
3. Tap **Install**, then open Hisaab Tracker and tap **Start fresh**
   (or **Restore backup** if you already have a Hisaab backup file).

No account, no sign-up, no internet needed.

## Features

- **In / Out / Kept** at a glance, with month-by-month comparison
- Quick entry: name, date & time, amount with built-in calculator,
  account and category chips, optional **receipt photo**
- Accounts with opening balances, transfers and balance adjustments
- Weekly/monthly **budgets** and savings **goals** with per-month guidance
- **Loans** tracking (lent/borrowed with repayments), entry templates,
  People & Places tagging
- Week/month/year reports, category breakdowns and spending insights
- **Import from Paisa** (CSV) with duplicate detection
- Full **backup & restore** to a single file, plus CSV export
- Time-of-day greeting with a daily money quote, light/dark themes,
  changeable emoji icons for accounts and categories
- Swipe transactions to edit/delete, account and category detail screens,
  organized Settings, and scroll-position memory throughout

## Privacy

Hisaab Tracker works **100% offline** — it has no INTERNET permission and
collects nothing. All data stays in private storage on your phone.
Uninstalling the app deletes its data, so export a backup from
**Settings → Backup & restore** before uninstalling or changing phones.

## Build from source

Requires JDK 17 and Android SDK platform 34 + build-tools 34.0.0.
Point `build.sh` at your JDK/SDK, then run:

    ./build.sh

The signing keystore is generated on first build under `private/` — back it
up, because future updates must be signed with the same key to install over
an existing copy.

## Acknowledgements

Inspired by the Paisa expense tracker's user experience. Hisaab Tracker is
an independent app with original code and design, and is not affiliated
with or endorsed by Paisa or its developer.

## Built with Muse

Hisaab Tracker was designed and built with **Muse**, Mohammad's personal AI
agent — from the first expense-tracker idea through the SAR + BDT design,
Paisa CSV import, receipt attachments, and this release.

---

## Developer notes & changelog

# Hisaab Tracker (Android, standalone, formerly Daily Expense Tracker)

Original, fully offline Android app (no INTERNET permission) for daily
expenses, earnings and savings in SAR + BDT. Native Java, programmatic UI,
no AndroidX/Gradle. Data is stored as JSON in app-private storage.
Uninstalling deletes data, so use the in-app backup.

Features: profile name + photo (system picker, stored privately, circular
avatar on Home/Settings), full backup & restore to a single JSON file
(entries, accounts, categories, budgets, goals, rate, profile + photo as
base64; save to Downloads or share; restore validates the file, confirms,
and keeps a safety copy until it succeeds), CSV export, home dashboard
(greeting header, gradient balance card, today stat tiles, month summary,
accounts, goal preview, recent activity), quick add with calculator keypad
and colorful categories, accounts with opening balances, activity grouped
by day with search/filters/edit/delete, weekly/monthly budgets, savings
goals with contributions and per-month guidance, week/month/year reports,
settings. v1.1 (versionCode 2) loads v1.0 data unchanged and installs over
it as an update with the same signing key. v1.2 (versionCode 3) fixes the
calculator keypad layout: keys are weighted LinearLayout rows with button
min-width cleared (a wrap-content GridLayout + Buttons' 88dp default min
width overflowed the dialog), plus an expression-result preview.
v2.0 (versionCode 4) is a major UI redesign in a warm cream/peach/brown
theme inspired by the user's Paisa screenshots (original implementation):
bottom nav Home/Accounts/Reports/Search, greeting + avatar, peach total
balance card with month selector, hide-amounts eye and Kept % pill,
In/Out/Kept tiles with % vs previous month, overview cards (accounts,
categories segmented bar, this-week bars, last-30-days sparkline, budgets,
goals, spending-habits score ring), recent transactions, colored account
cards with balance-trend charts, reports with month chips + quick insights,
search with type chips, and a profile bottom sheet (theme System/Light/Dark,
hide amounts, backup, export, customize). SAR is the default main currency
(switchable to BDT). Smoothness: tab fade/slide transitions, ripple touch
feedback, animated FAB/dialogs/profile sheet, balance count-up, animated
progress bars. New prefs (theme, hide amounts, main currency) are stored in
the same JSON and included in backups; v1.x data loads unchanged.

v2.1 (versionCode 5) adds flexible CSV import (Profile sheet -> Data &
Backup -> Import from Paisa (CSV), also Settings -> Backup & restore):
delimiter/header-synonym detection, many date/amount formats, signed
amounts, debit/credit columns, duplicate skipping (safe to re-import),
transfers imported (see v2.2), other currencies imported as SAR with the original
noted, preview before committing, safety copy + rollback. Parser is pure
Java in CsvImporter.java; synthetic tests in test/ run on a JVM:
javac -d test/classes src/com/mohammad/hisaabtracker/CsvImporter.java src/com/mohammad/hisaabtracker/Logic.java test/CsvImporterTest.java && java -cp test/classes CsvImporterTest test

v2.2 (versionCode 6) fixes Paisa import balances: transfers are now a
first-class type (from/to accounts, or single-account in/out; opening/
initial-balance rows import as transfer-in) instead of being skipped.
Transfers and balance adjustments affect account/total balances and trend
charts only — never In/Out/Kept, reports, budgets, goals or category
spending. Re-importing the same Paisa CSV after v2.1 recognizes the
already-imported income/expense rows as duplicates (fingerprint unchanged)
and adds only the previously-skipped transfers; the import preview shows
transfer count, net balance effect, per-account effect, assumed-direction
count, and a warning if the projected balance is negative. Accounts get
an "Adjust balance" action (enter actual balance; the difference is stored
as a dated Balance adjustment transfer). Add-entry gains a Transfer type
with From/To pickers; Search gains a Transfers filter; CSV export adds
from_account/to_account columns and round-trips. Tests: 54 JVM checks
(javac -encoding UTF-8 ...).

Arithmetic: spendable balance = opening + income - expenses - savings set
aside +/- transfers. Savings count in Saved totals and goal progress.

## Build
Requires JDK 17 in ~/workspace/tools/jdk and Android SDK platform 34 +
build-tools 34.0.0 in ~/workspace/tools/android-sdk (downloaded from
Adoptium / dl.google.com). Then:

    ./build.sh

This compiles resources with aapt2, compiles Java against android.jar,
dexes with d8, zipaligns and signs with apksigner. The signing keystore is
generated on first build under private/ (password in
private/keystore-password.txt, mode 600 — keep both backed up; future
updates must be signed with the same key). Output APK is copied to
~/workspace/your_files/daily-expense-tracker-apk/DailyExpenseTracker.apk

v2.3 (versionCode 7) "magic" polish: staggered Home entrance, animated
charts (segmented bar, week bars, sparkline, score ring, category donut),
bottom-sheet Add Entry with category tile grid, account chips, person/place
fields and save-as-template; Templates and Loans (lend/borrow with
repayments via transfer entries, excluded from In/Out); People & Places
overview cards; Daily check-in with entry streak and backup reminder;
category movers vs last month; accent colours (peach/teal/blue/purple);
aggregate caching and Search "show more" for large histories. Backup
formatVersion 2 (old backups still restore; new fields default empty).
CSV import maps person/place columns to fields while duplicate
fingerprints still match pre-v2.3 imports. Tests: 69 JVM checks.

v2.5 (versionCode 9, built 11 December 2026): entry sheet reordered
(Name -> Date+Time -> Amount/calculator -> Description -> Account chips
-> Category chips -> Person/Place -> Receipt -> big Add transaction
button; + Add chips create account/category inline), separate
description + time fields (CSV import parses time/description, legacy
duplicate fingerprints preserved via combined-note variants), delete
account (Accounts card menu, Settings list, account edit) with
move-entries / delete-entries choices and last-account protection,
Daily check-in card removed from Home, About section in Settings
(logo, version/build date, "Created with Muse"), and optional receipt
photo per entry (system picker, app-private storage, max 1600px JPEG,
thumbnail + full-screen pinch-zoom viewer, included base64 in backup
format v4; old backups restore without receipts). CSV export adds
time/title/description/has_receipt columns.

v2.6 (versionCode 10, built 11 December 2026): PACKAGE RENAMED to
com.mohammad.hisaabtracker (provider authority likewise). Android treats
this as a brand-new app: data does NOT carry over from
com.mohammad.dailyexpensetracker. First run shows a welcome/migration
dialog ("Restore backup" / "Start fresh"); backup format is unchanged, so
a backup from the old app restores everything (entries, accounts,
categories+emoji, templates, loans, goals, budgets, profile photo,
receipts). Migration: back up in old app -> install new APK (second
Hisaab Tracker icon) -> Restore backup -> verify -> uninstall old app.
APK delivered as HisaabTracker.apk and also copied to the old
DailyExpenseTracker.apk path. Also: deletable categories (Settings list
Delete button, category edit dialog, long-press category chip in entry
sheet) with move-entries (same type first, create/use Other, different-type
warning) / delete-entries (double-confirm, receipts cleaned) choices;
budgets move/merge or are removed, templates reassign, last category
protected, and at least one category per type is auto-created if needed.
Home greeting is time-of-day based (05-11 morning, 12-16 afternoon,
17-20 evening, 21-04 night) with a random money quote under it (30
original/proverb lines in Logic.QUOTES; new each cold start avoiding the
last shown, tap quote for another with fade). Tests: 110 JVM checks.

v2.7 (versionCode 11, built 12 December 2026): Settings reorganized into a
hub (profile card + grouped pastel-icon rows) with titled sub-screens:
Customize (theme, accent, greeting quote), Currency & Formats (main
currency, exchange rate, decimals, date format), Entry & Suggestions
(name suggestions from history with category/account autofill, default
entry type, calculator keypad default), Navigation bar (reorder
Accounts/Reports/Search, labels on/off), Home Screen (which overview
cards appear), Profile shortcuts, Icons & Visuals (emoji tile shape
rounded/square/circle and size), Transaction Row Layout (time/account/
category/person-place/description toggles, compact rows, live preview),
Reorder accounts, Manage (budgets/goals/templates/loans links plus
accounts & categories management), Data & Backup, Privacy, About (with
Paisa acknowledgements). All preferences persist in the data JSON
"settings" object, are included in backup/restore, and default to the
previous behaviour for old backups. Tests: 129 JVM checks.

v2.8 (versionCode 12, built 12 December 2026): scroll/state memory. Every
screen (Home/Accounts/Reports/Search tabs, Settings hub and each Settings
sub-screen, Templates/Loans/Budgets/Goals) remembers its scroll position;
going back from a Settings sub-screen (e.g. About) returns to the exact row
you tapped, tab switches and dialog save/delete refreshes keep your place,
entrance animations no longer replay on return, and tab/section/month/
search state plus scroll positions survive theme-change recreation and
process death via savedInstanceState. Horizontal chip rows (Reports months,
Home templates) remember their position too.

v2.9 (versionCode 13, built 12 December 2026): transaction action sheet on
tap (Edit / Duplicate / View receipt / Delete), swipe-left-to-edit and
swipe-right-to-delete on transaction rows, smoother ~340-380ms transitions
with predictive-back preview on Android 13+, account detail screen (balance
trend, all-time income/expense, category breakdown bar/donut, all
transactions) and category detail screen (total until now, this/last month,
all transactions). Detail screens stack with scroll memory preserved.
