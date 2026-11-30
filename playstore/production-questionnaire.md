# Production access questionnaire – Moneo

Answers for the Play Console "Apply for production" form. Replace everything in `[brackets]`
with your own facts before submitting – Google cross-checks these answers against the
closed test, so they must describe what really happened.

---

## 1. How did you recruit users for your closed test?

We used a testing service (Testers Community) to reach the minimum number of testers and get a
structured report from people testing on a variety of devices and Android versions. In addition,
[friends, family and a few people who already track their spending by hand / in spreadsheets]
installed the app and used it for their real day-to-day expenses.

## 2. How easy was it to recruit testers for your app?

[Easy / Neither easy nor difficult / Difficult]

## 3. Describe the engagement you received from testers during your closed test

Testers used the app across many devices and Android versions and entered real transactions,
accounts, budgets and savings goals. The testing service's report found no crashes or functional
bugs, and listed concrete suggestions for discoverability, sharing, rating, in-app feedback and
UI polish. [Personal testers reported issues directly by message, e.g. … – add one or two real
examples if you have them.]

## 4. Provide a summary of the feedback that you received from testers. Include how you collected the feedback.

Feedback was collected through a written test report from the testing service (functional,
usability and compliance review across devices) and through direct messages from our own testers.

Main points:
- No crashes or blocking bugs were found; all features worked as intended.
- There was no way to share the app, rate it or contact the developer from inside the app.
- The store description was too short and lacked relevant keywords.
- General suggestions on layout, spacing and contrast, plus consistency between light and dark theme.
- Suggestion to add Google / social sign-in. We decided against this on purpose: Moneo is designed to
  work without an account, and all financial data stays on the user's device. Users who want a
  cloud copy can point automatic backup at any folder, including a Google Drive folder, without
  signing in to Moneo.
- A "follow system theme" option was suggested; the app already offers System / Light / Dark.

## 5. Who is the intended audience for your app?

Adults who want a simple, private way to track their personal finances: people logging everyday
expenses and income, following a monthly budget, saving towards goals or keeping track of
subscriptions and other recurring payments. It is aimed at users who do not want to create an account, see ads
or connect their bank to a third-party service.

## 6. Describe how your app provides value to the users.

Moneo makes recording a transaction take a few seconds – by tapping, by voice, from a home-screen
widget or quick-settings tile, or by turning a bank notification into a draft entry. Users get a
clear overview of their balance per account, spending by category, budgets, savings goals and
recurring payments (with reminders before they are due), plus monthly and yearly reports. Everything is stored locally on the device with optional app lock and backups the user
controls, and the app is available in [26] languages.

## 7. How many installs do you expect your app to have in your first year?

[Choose your own estimate]

## 8. What changes did you make to your app based on what you learned during your closed test?

- Added "Rate Moneo", "Share Moneo" and "Send feedback" (email with app and device version) to the
  About section, plus a one-time Google Play in-app review prompt after a user has entered
  20 transactions and has had the app for at least a week.
- Improved layouts, spacing and visual consistency across screens (UI refresh) and fixed the
  new-transaction sheet opening too high on some devices.
- Improved account management: default account, drag-and-drop reordering, and default account and
  category names that follow the app language.
- Made bank-notification reading more reliable and added a status line showing whether the
  listener is connected and when it last recognised a payment.
- Added a contact email to the privacy policy and rewrote the store listing with a fuller
  description and relevant keywords.

## 9. How did you decide that your app is ready for production?

The closed test ran for more than 14 days on a range of devices and Android versions with no
crashes or functional bugs reported. We addressed the feedback that fit the app's privacy-first
design, our automated tests (database migrations, parsers, reports, localisation and colour
contrast) pass, and the privacy policy and Data safety information match what the app does.

## 10. What did you do differently this time?

[Only answer this if this is a repeat application. If it is, describe what changed since the last
rejection, e.g. a longer test period, more active testers, or specific fixes.]
