# 找數 JauSou

A mobile-first web app for everyday expenses, bill splitting and personal finance, at home or on a trip. No login: everything is stored in your own browser. The interface is in Traditional Chinese.

**Open the app:** https://hugotcy.github.io/Jausou/

It works in any modern browser on a phone, tablet or computer, and can also be built as an [Android app](#android-app).

- **iPhone:** open the link in Safari, tap Share, then "Add to Home Screen".
- **Android:** open the link in Chrome and choose "Add to Home screen" from the menu, or install the APK.

## Getting around

Hold the round button at the bottom, drag to a screen and release, or tap it to open the wheel and tap a screen. Drag back to the centre to cancel. Phones that support it give a light vibration.

| Screen | What it does |
|---|---|
| 今日 Today | Today's spending, this month's budget, things to deal with, and records by date |
| 記帳 Record | Add an expense, a shared bill or income |
| 結算 Settle | Who owes whom, repayments, and a report for the book |
| 統計 Statistics | Categories, calendar, six-month trend and summary |
| 固定 Fixed, or 資產 Assets | Fixed expenses, plus wallets, cards, goals and loans once they are turned on |
| 帳簿 Books | Switch, add and edit books |

On a wide screen, Today, shared bills and Statistics use two columns.

The settings button at the top right opens 設定 Settings: your name, who you are in each shared book, budgets and categories, income and wallets, the budget period, and backup.

Income, wallets, credit cards, savings goals and loans are **off by default**. Turn them on in 設定 under 收入和錢包, and 固定 becomes 資產.

## Features

### Recording
- **Quick entry:** amount, category, note and date, with a built-in calculator for sums such as `12+3×4`. On a computer you can type the amount, and the keypad stays closed until you open it.
- **Reuse:** save frequent entries as shortcuts, or enter any past record again.
- **Edit and search:** change any past record, keeping its original split and exchange rate unless you change them. Records are grouped by day and searchable.
- **Refunds:** linked to the original expense and shared among the same people.
- **Four currencies:** HKD, JPY, KRW and TWD, with daily exchange rates or your own rate.

### Splitting bills
- **Four ways to split:** equally, by shares (half shares for children), by each person's amount, or item by item. When you enter each person's amount, what is still unallocated stays in view above the names.
- **Books that look like books:** the current one lies open and the rest stand on a shelf, each with its own cover colour and symbol.
- **Your name:** the app asks for it once and marks you as 「你」 in every bill, so you are never confused with a friend.
- **Friends:** one list across all books, with what each friend owes you or you owe them, the bills, repayments and loans you shared, and one-tap adding to a new bill.
- **Settlement:** works out the fewest transfers needed to clear all debts. Record full or partial repayments, and copy the result as text.
- **Book report:** spending, currencies, members and unpaid amounts in one place, useful after a trip.

### Budgets and fixed expenses
- **Budgets:** a total and a limit for each category, starting on any day of the month, such as your payday. What is left can carry over to the next period.
- **Fixed expenses:** monthly, quarterly and yearly bills are counted automatically, and you confirm the real amount after each payment day. A price change leaves past months as they were.
- **Gentle reminders:** Today points out possible duplicate entries, prices that jumped by 10% or more, and payments that come back every month but are not in your fixed expenses. Each one can be dismissed, and all checking happens on your device.
- **Separate books:** keep daily life, home and each trip apart. View one book or all of them.

### Money and assets (optional)
- **Income and wallets:** track cash, bank, Octopus and foreign currency balances, move money between them with fees and real exchange amounts, and correct a balance when it does not match.
- **Credit cards:** billed and unbilled amounts, statement and payment dates, partial payments and overpayments. Move a purchase to the next statement, or split it into instalments with fees and early repayment.
- **Savings goals:** set money aside inside a wallet and see how much to save each month.
- **Loans:** track money lent and borrowed, repaid in parts.
- **Net worth:** wallets, cards, loans, unsettled bills and other assets in one figure, with its change over time.

### Analysis and export
- **Statistics:** spending by category and by book, a spending calendar, a six-month trend overall and for each book, a comparison with the same days of last month, and a summary to copy.
- **Backup:** export everything to one file, then add its books to another device or restore it all.
- **CSV:** a spreadsheet file for any books and dates. It cannot be used to restore data.

## How amounts are counted

| What happens | My spending | Wallet or card |
|---|---|---|
| I pay $300, split between three | $100 | Wallet −$300, $200 owed to me |
| A friend repays me $200 | No change, and not income | Wallet +$200 |
| A friend pays, my share is $100 | $100 | No change, I owe $100 |
| I spend $500 by credit card | $500, on the day of purchase | Card debt +$500 |
| I pay the card $500 | No change | Wallet −$500, card debt −$500 |
| I move money between wallets | Only the fee, if any | Both wallets change |
| I lend or borrow money | No change, and not income | Wallet changes |
| I set money aside for a goal | No change | Balance unchanged, less available |

Balances, debts and statistics are always worked out from the records, so editing or deleting a record updates everything. Wallets start from the balance you enter, and earlier records do not affect them.

## Good to know

- **Back up regularly.** Records live only in one browser, or in the Android app, on one device. Clearing the browser's site data or removing the app deletes them, and they do not sync between devices or people.
- **Works offline** after the first visit, or from the start in the Android app. If exchange rates cannot be fetched, the last known or built-in rates are used.
- **Card figures are worked out from what you enter.** Follow your bank statement for the amount to pay.
- **Upgrades keep the previous copy.** When the data format changes, the old data is left untouched in the browser, and older backup files can still be imported.

## Host your own copy

1. Put all the files in a GitHub repository.
2. Turn on GitHub Pages under Settings > Pages.
3. Open the page on your phone and choose "Add to Home Screen".

The website has no build step.

| File | Purpose |
|---|---|
| `index.html` | The whole app |
| `app-login.html` | Browser sign-in page used by the Android app |
| `sw.js` | Makes it work offline |
| `vue-3.3.4.js` | The Vue library |
| `manifest.json`, `icon-192.png`, `icon-512.png`, `icon-maskable-512.png` | Home screen name and icons |
| `firebase-13.5.1/` | Google's Firebase library (Apache 2.0), loaded only for the optional account feature |
| `firestore.rules` | Access rules for the optional account feature |
| `android/` | The Android app, not needed for the website |

If you change the icons, `manifest.json` or the Vue file, also change the cache name in `sw.js` so that phones download the new files.

## Account and sync (optional)

With a Firebase project, people can sign in with Google to keep their records in their account and sync them between devices. The feature stays hidden until `CLOUD` in `index.html` holds the project's web configuration. While `CLOUD_OPEN` is `false`, it only appears after opening the site once with `?login` at the end of the address. Google does not allow signing in inside an app's embedded page, so the Android app opens `app-login.html` in the browser and gets the result back encrypted with a one-time key.

- Records are compressed and encrypted on the device before upload, so whoever runs the Firebase project cannot read them. They can see email addresses, sign-in times and data sizes.
- The key is kept in a hidden app folder in each person's own Google Drive. Signing in unlocks the records, and a recovery code can be created as a second way in.
- Changes made on several devices, or offline, are merged.

To set it up, create a project on the free Spark plan, then:

1. **Authentication:** enable Google sign-in, and add your site's domain under Authorized domains.
2. **Firestore Database:** create a database in production mode and publish `firestore.rules`.
3. **Google Cloud console, same project:** enable the Google Drive API, and add the `drive.appdata` scope to the consent screen.
4. **Project settings:** add a web app and copy its configuration into `CLOUD` in both `index.html` and `app-login.html`. These values identify the project and are not secret. The rules are what protect the data.

## Android app

`android/` wraps the same files in a small app for Android 8 or later. Everything, including the font, is inside the APK, and only exchange rates and the optional account use the network.

**Installing**

1. Open the APK on your phone and allow installing from an unknown source when asked.
2. Its records are separate from the browser's. To bring them over, export a backup in the browser, then choose 「已有備份，現在匯入」 on the app's first screen.
3. To update, install the newer APK over the old one. Removing the app first deletes its records.

Changes to the website do not reach the app until a new APK is built and installed.

**Building**

You need a JDK (17 or later), npm, and the Android SDK with `platforms;android-35` and `build-tools;35.0.0`. Create a signing key once:

```bash
keytool -genkeypair -keystore jausou.jks -alias jausou -keyalg RSA -keysize 3072 -validity 12000
```

Then build. The version number comes from the number of commits:

```bash
ANDROID_HOME=/path/to/sdk KEYSTORE=/path/to/jausou.jks KEYPASS=... android/build.sh jausou.apk
```

Sign every version with the same key, or Android will refuse the update. Keep the key somewhere safe and never commit it.

## Built with

Vue 3, plain CSS, browser localStorage, and exchange rates from [fawazahmed0/currency-api](https://github.com/fawazahmed0/exchange-api).
