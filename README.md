# Hisaab

Your daily hisaab — expenses, earnings, and savings in your currency. Fully offline, data stays on your phone.

## Screenshots

| Home | Accounts | Reports | Transactions |
| --- | --- | --- | --- |
| <img src="screenshots/home.png" width="200" alt="Home"> | <img src="screenshots/accounts.png" width="200" alt="Accounts"> | <img src="screenshots/reports.png" width="200" alt="Reports"> | <img src="screenshots/transactions.png" width="200" alt="Transactions"> |
| Settings | Customize | Currency & Formats | About |
| <img src="screenshots/settings.png" width="200" alt="Settings"> | <img src="screenshots/customize.png" width="200" alt="Customize"> | <img src="screenshots/currency.png" width="200" alt="Currency & Formats"> | <img src="screenshots/about.png" width="200" alt="About"> |

## Download

Get the latest APK from the [latest release](https://github.com/mrbrown-mi/Hisaab/releases/latest).

1. Download `Hisaab.apk` on your Android phone and open it.
2. Allow installing from your browser/files app if Android asks.
3. Upgrading from an older Hisaab installs over it and keeps your data.

> Android may show a Play Protect "unknown developer" warning for apps installed outside the Play Store. This is expected for a direct APK download.

## Features

- **Your currency** — Single or Dual currency mode, 175 world currencies, symbol-only amounts including the new Saudi riyal symbol. No default currency: you choose on first launch.
- **Calculator-first entry** — tap +, calculate, then complete the transaction form with account/category chips and a sticky Add button.
- **Accounts** — Carousel, Grid, Compact, Grouped, and Stacked views with balance charts.
- **Reports by month** — Opening, Closing, Income, Expense, and Net balance cards, calculated from your main-currency accounts only, plus Quick Insights.
- **Statement PDF export** — choose a period (This/Last month, Last 3/6 months, This/Last year, All time, or a Custom month), preview, and save as PDF.
- **Transactions** — Expense / Income / Transfer, grouped Daily / Weekly / Monthly / Yearly with group totals and fast loading.
- **Categories** — ready-made defaults plus a 66-icon library for your own categories.
- **8 themes** that recolor the whole app, light and dark.
- **More** — budgets, savings goals, templates, loans, receipt photos, people & places.
- **Backup & restore** — one file with everything, including categories exactly as they were.
- **Import from CSV** — compatible with CSV exports from other expense apps; duplicates are skipped automatically.
- **Check for updates** from the About screen.

## Privacy

- Fully offline — the app requests **no permissions**, not even internet.
- No account, no ads, no tracking, no analytics.
- All data stays on your phone; Android Auto Backup is off.
- Use the in-app backup to move or safeguard your data yourself.

## Build from source

Requires JDK 17 and the Android SDK (platform 36, build-tools 36).

```sh
./restore-assets.sh   # restore binary assets from assets-base64/
./build.sh            # build a signed APK
```

A self-built APK uses a fresh signing key, so it cannot update an official install — move data with backup/restore instead.

## Credits

**Built with Muse**.

No license — all rights reserved.
