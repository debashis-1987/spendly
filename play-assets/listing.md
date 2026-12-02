# Play Store listing — Spendly

Everything Play Console asks for, in one place. Replace the bracketed placeholders
before publishing.

## Store listing

**App name (30 chars max)**
```
Spendly: Expense Tracker
```

**Short description (80 chars max)**
```
Track expenses, set a monthly budget, and see where your money goes.
```

**Full description (4000 chars max)**
```
Spendly is a fast, private expense tracker that keeps your financial life on your device — no account, no cloud, no ads.

TRACK EVERY EXPENSE
• Add an amount, category, date and optional note in seconds
• Swipe an entry to delete it, with one-tap undo
• Browse any month with day-by-day totals

KNOW WHERE YOUR MONEY GOES
• Set a monthly budget and see how much is left at a glance
• View six-month spending trends
• Break down the month by category with clear percentages

MAKE IT YOURS
• Choose INR, USD, EUR or GBP
• Light and dark themes
• Two-pane layout on landscape screens

PRIVATE BY DESIGN
• Works completely offline
• No account, no sign-in, no analytics, no advertising
• Your expenses never leave your device

Spendly is a simple tool for personal budgeting. It does not connect to your bank and does not provide financial advice.
```

**Category:** Finance
**Tags:** expense tracker, budget, personal finance, spending

## Graphics

| Asset | File | Size |
| --- | --- | --- |
| App icon | `icon-512.png` | 512 × 512, 32-bit PNG |
| Feature graphic | `feature-graphic-1024x500.png` | 1024 × 500, PNG |
| Phone screenshots | `screenshots/01-home.png` … `04-settings.png` | 1080 × 1920, PNG |

Upload screenshots in order: Home, Insights, Add expense, Settings.

## Contact details

- Developer name: `[Your developer name]`
- Support email: `[your-email@example.com]`
- Website (optional): `[https://your-site.example]`
- Privacy policy URL: `[https://YOUR-GITHUB-USERNAME.github.io/REPO/privacy-policy.html]`
  (host `docs/privacy-policy.html` with GitHub Pages; replace the email placeholder first)

## App content answers

| Section | Answer |
| --- | --- |
| Ads | No |
| In-app purchases | No |
| App access | All functionality is available without login or special access |
| Target audience | 13+ (general audience, not designed for children) |
| News app | No |
| COVID-19 contact tracing | No |
| Government app | No |
| Financial features | None — Spendly is a local budgeting tool; it does not provide loans, banking, payments, investments, or crypto services |
| Data safety | No data collected or shared. Expenses, notes, budget, and currency are processed and stored only on-device. Users can delete data by clearing app storage or uninstalling. |
| Data deletion request | Not applicable — there are no accounts and no server-side data |

**Content rating:** complete the questionnaire truthfully; expect Everyone / PEGI 3
(no violence, sex, language, controlled substances, gambling, or user-generated content).

**Release notes (first release)**
```
First release: offline expense tracking, monthly budgets, six-month insights,
category breakdowns, and currency options.
```

## Release checklist

1. Replace the email placeholder in `docs/privacy-policy.html` and publish it.
2. Confirm the package name `com.debas.spendly` is the final one.
3. Create the app in Play Console, enroll in Play App Signing, upload
   `app/build/outputs/bundle/release/app-release.aab` to Internal testing.
4. Complete App content using the answers above.
5. Add store listing text and graphics.
6. Run the closed test required for your account, then roll out to production.
7. Bump `versionCode` and `versionName` for every future upload.
