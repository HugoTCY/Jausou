# 找數 JauSou

A mobile-first web app for recording everyday expenses and splitting bills with friends, at home or on a trip. No login: everything is stored in your own browser.

## Features

- **Personal expenses:** record an amount, category, note and date. See today's spending, this month's total, and what is left of your monthly budget. Save frequent entries as one-tap shortcuts.
- **Budgets:** set a total and a limit for each category, start the month on your payday, and carry what is left into the next period. Categories can be added, renamed and removed.
- **Four ways to split a bill:** equally, by shares (half shares for children), by entering each person's amount in one list with the remainder shown as you go, or item by item.
- **Only your share counts:** when you split a bill, only your own part is added to your spending.
- **Settlement:** works out the fewest transfers needed to clear all debts. Record full or partial repayments, with the date and method.
- **Fixed expenses:** monthly, quarterly and yearly bills are counted automatically, and you confirm the real amount after each payment day. A price change leaves past months as they were.
- **Separate books:** keep daily life, home and each trip apart, each with its own members and budget.
- **Four currencies:** HKD, JPY, KRW and TWD, with daily exchange rates or your own rate.
- **Edit records:** change any past record. The original split and exchange rate are kept unless you change them.
- **Backup:** export every book to one file, then add it to or restore it on another device.
- **Income and wallets (optional):** record income and see what is left each month. Track cash, bank, Octopus and foreign currency balances, move money between them with fees and real exchange amounts, and correct a balance when it does not match.
- **Credit cards:** purchases count on the day you buy, and paying the card is never counted again. See billed and unbilled amounts, statement and payment dates, partial payments and overpayments, move a purchase to the next statement, and split one into instalments with fees and early repayment.
- **Savings goals and net worth:** set money aside inside a wallet for a goal, and see wallets, cards, loans, unsettled bills and other assets in one figure.
- **Loans and refunds:** track money lent and borrowed without counting it as income or spending, and link refunds to the original expense.
- **One book or all:** switch the home and statistics screens between the current book and every book.
- **Analysis:** a spending calendar, a six-month trend, a comparison with the same days of last month, and a summary to copy.
- **Reports and CSV:** a report for each book, useful after a trip, and a spreadsheet file for any books and dates.
- **Works offline:** after the first visit, the app opens and records without a connection.
- **Built-in calculator:** type sums such as `12+3×4` straight into the amount.
- **Find and reuse records:** records are grouped by day and searchable, and any of them can be entered again with one tap.
- **Share the result:** copy who owes whom as text for a messaging app.

Drag the round button at the bottom upwards, or tap it, to open the wheel and switch between functions.

## Setup

1. Put all the files in a GitHub repository. `index.html` is the app, `sw.js` makes it work offline, `vue-3.3.4.js` is the Vue library, and `manifest.json` and the icons are for the home screen.
2. Turn on GitHub Pages under Settings > Pages.
3. Open the page on your phone and choose "Add to Home Screen".

## Good to know

- Records live only in one browser on one device. Clearing the browser's site data deletes them, and they do not sync between people, so export a backup from the 帳簿 screen now and then.
- Records from the earlier version are moved into a book called 舊有紀錄 the first time you open this one. The original data is left untouched. Each later change of data format also keeps the previous copy.
- The first visit needs an internet connection. If exchange rates cannot be fetched, the last known or built-in rates are used.

## Built with

Vue 3, plain CSS, browser localStorage, and exchange rates from [fawazahmed0/currency-api](https://github.com/fawazahmed0/exchange-api).
