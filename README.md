# Hisaab

**Your daily hisaab — expenses, earnings and savings, in your currency.**

Hisaab is a free, fully offline Android expense tracker. No account, no
ads, no tracking — your data stays on your phone.

## Download

**[⬇ Download Hisaab v3.8 (APK)](https://github.com/mrbrown-mi/Hisaab/releases/tag/v3.8)**

1. Download `Hisaab.apk` from the release page.
2. Open it on your Android phone and allow install if asked.
3. First launch asks your name/photo (skippable), then Single or Dual
   currency — pick your preferred currency from 175 world currencies.
   No default currency is set for you.

Upgrading from an older Hisaab? Just install over it — your data is kept.
Coming from another app? Import your CSV, or restore a Hisaab backup.
Categories in an old backup are restored exactly as they were.

## Features

- **Single or Dual currency** — all 175 ISO currencies, searchable picker,
  manual exchange rate for your chosen pair, combined totals
- **Symbol-only amounts**, including the new Saudi riyal symbol (U+20C1)
  and UAE dirham symbol drawn in-app
- **Calculator-first entry** — tap +, calculate, then a full-screen
  Transaction form with grid-style account/category chips and a sticky
  Add button with dropdown
- Income, expenses, savings and transfers; In / Out / Kept month tiles
  with summaries; budgets, savings goals, loans, templates
- **18 default categories** plus a **66-icon library** for your own
- **Account view styles** — Carousel, Grid, Compact, Grouped, Stacked —
  with balance charts and per-account transactions
- **8 unique themes** (Peach, Teal, Midnight, Rose, Forest, Royal, Sand,
  Lavender) recoloring the whole app, light/dark/system
- **Reports by month** (Dec 26 style chips) with Opening / Closing /
  Income / Expense / Net balance cards, calculated from main-currency
  accounts only, plus Quick Insights and category breakdown
- **Statement PDF export** from the Reports export icon, with period
  selector (This/Last month, Last 3/6 months, This/Last year, All time,
  Custom month) and preview before saving
- **Transactions screen** — Expense/Income/Transfer, Daily/Weekly/
  Monthly/Yearly grouping, fast loading
- Animated Total balance card with Dec '26 month label, varied
  greetings, profile picture on Home, sticky section headers
- Currency selection from the profile card: in Dual mode choose which
  currency is main; in Single mode pick any currency
- Receipt photo attachments, people & places tagging
- Import from CSV — compatible with CSV exports from other expense
  apps — and CSV export
- Full backup & restore in one file, receipts included
- 120 economy quotes on Home, transparent logo blending with your theme
- Check for updates from About (opens GitHub releases)

## Privacy

- **No permissions at all** — no internet, fully offline
- Data stored only on your phone; Android Auto Backup is off
- Uninstalling deletes data, so keep a backup file somewhere safe

## Credits

Hisaab is an independent app with original code and design.

**Built with Muse**.

## Building from source

Native Java, programmatic UI, no AndroidX/Gradle. Needs JDK 17 and
Android SDK platform/build-tools 36.

```sh
./restore-assets.sh   # binary icons/logo are stored base64 in assets-base64/
./build.sh            # builds and signs the APK (generates a fresh key if none)
./build-aab.sh        # signed Android App Bundle for Play Store
```

Note: a self-built APK uses a fresh signing key, so it cannot update an
installed release build — move data by backup/restore.

Tests (JVM): `javac -encoding UTF-8 -d test/classes src/com/tracker/hisaab/CsvImporter.java src/com/tracker/hisaab/Logic.java src/com/tracker/hisaab/Currencies.java test/CsvImporterTest.java && java -cp test/classes CsvImporterTest test`

---

## Developer changelog

# Hisaab (Android, standalone, formerly Hisaab Tracker)

Original, fully offline Android app (no INTERNET permission) for daily
expenses, earnings and savings in every world currency. Native Java, programmatic UI,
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
theme inspired by the user's another expense app screenshots (original implementation):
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
Backup -> Import from another expense app (CSV), also Settings -> Backup & restore):
delimiter/header-synonym detection, many date/amount formats, signed
amounts, debit/credit columns, duplicate skipping (safe to re-import),
transfers imported (see v2.2), other currencies imported as SAR with the original
noted, preview before committing, safety copy + rollback. Parser is pure
Java in CsvImporter.java; synthetic tests in test/ run on a JVM:
javac -encoding UTF-8 -d test/classes src/com/tracker/hisaab/CsvImporter.java src/com/tracker/hisaab/Logic.java src/com/tracker/hisaab/Currencies.java test/CsvImporterTest.java && java -cp test/classes CsvImporterTest test

v2.2 (versionCode 6) fixes another expense app import balances: transfers are now a
first-class type (from/to accounts, or single-account in/out; opening/
initial-balance rows import as transfer-in) instead of being skipped.
Transfers and balance adjustments affect account/total balances and trend
charts only — never In/Out/Kept, reports, budgets, goals or category
spending. Re-importing the same another expense app CSV after v2.1 recognizes the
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
acknowledgements). All preferences persist in the data JSON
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

## Acknowledgements

Hisaab is an independent app with original code and design.

## Built with Muse

Hisaab was designed and built with **Muse** — from the first
expense-tracker idea through the SAR + BDT design, CSV import,
receipt attachments, and this release.


v3.1 (versionCode 15, built 13 December 2026): RENAMED to Hisaab, package
com.tracker.hisaab (installs as a NEW app alongside Hisaab Tracker;
migrate via backup in old app -> restore in Hisaab; old backups restore,
new backups keep format "hisaab-tracker-backup" for compatibility).
All-currency support (Currencies.java, 175 ISO codes): searchable picker,
preferred main currency, accounts/budgets/goals/loans in any currency,
manual per-currency exchange rates to main (approximate defaults),
combined totals, symbol-only amounts with the new Saudi riyal sign
U+20C1 / UAE dirham sign U+20C3 drawn as tinted vector spans (phone fonts
may lack the glyphs). New wallet logo (riyal coin carries the new symbol),
new bottom-nav line icons, sticky Settings header, bottom nav hidden in
Settings only, transaction-row corners clipped to one rounded outline,
Android Auto Backup disabled (allowBackup=false + data extraction/backup
rules; manual backup unaffected), 120 economy quotes. Tests: 164 JVM checks.
Play package: ~/workspace/your_files/hisaab-tracker-play-store/
(Hisaab-3.1.aab via ./build-aab.sh after ./build.sh).

v3.5 (versionCode 19, built 13 December 2026): Add/Edit transaction is a
full screen instead of a bottom sheet — back arrow + Transaction/Edit
transaction title in a fixed header (never overlaps the form), segmented
Expense/Income/Transfer with the Saving chip retained, and a sticky
Add/Update transaction button with save-options dropdown fixed above the
navigation bar/keyboard while the form scrolls (no Cancel text). Back
returns to the previous screen with scroll/state preserved (the form is
an overlay over the shell); unsaved changes ask before discarding;
predictive back animates the form. Calculator-first entry from + is
unchanged and opens this screen. Account/category chips are uniform
40dp pills (same height, radius, padding, text/icon size; width varies
only by name). The Accounts FAB shows a card-plus icon and adds an
account; other tabs keep the + entry FAB. The in-app logo's white
background is transparent (flood-fill removal incl. handle/arrow loops)
so the active theme shows through on Home, About, splash and dialogs;
the launcher icon keeps its white adaptive background for readability.
Installs over v3.4 with data preserved exactly. Tests: 218 JVM checks.

v3.8 (versionCode 22, built 16 December 2026): Reports are month-only
with Dec 26 style chips and Opening/Closing/Income/Expense/Net balance
cards calculated from main-currency accounts only. Statement PDF export
via the Reports header export icon, with period selector (This/Last
month, Last 3/6 months, This/Last year, All time, Custom month) and
preview. Transactions screen redesigned (Expense/Income/Transfer only,
Daily/Weekly/Monthly/Yearly grouping, faster loading). Profile picture
only on Home; sticky logo + title headers in Accounts/Reports. Animated
Total balance card with Dec '26 label and varied greetings. Currency
selection from the profile card (Dual: choose main; Single: pick any).
CSV import naming cleaned up, compatibility unchanged. Installs over
v3.5 with data preserved. Tests: 305 JVM checks.
