# Exsy – Google Play launch guide

What's done, what's left, and who does each step. **You** = the owner (steps that need your accounts,
money, name or passwords). **Claude** = done in the code.

Google Play rules change often. Where this guide and Play Console disagree, follow Play Console.

---

## The plan in one picture

```
 Week 0        You: Play account + key + email       Claude: release build, store text (done)
   │
 Week 1        Upload v1 to CLOSED TEST  ──►  12 testers use it for 14 days in a row
   │                                            (Google requires this for new personal accounts)
 Weeks 1–3     Claude builds Premium (billing, sync lock) during the test → testers get it as an update
   │
 Week 3+       Apply for production → Google reviews (a few days) → Exsy is public
```

Why this order: the 14-day test is compulsory and can't be skipped, so it starts as early as possible.
Premium is built while the test runs, so no time is lost waiting.

---

## Status

| # | Step | Who | Status |
|---|------|-----|--------|
| 1 | Privacy policy, terms and delete-account pages online | Claude | ✅ live at gulshanmsgit.github.io/Exsy-/ |
| 2 | In-app "Delete my account and data" | Claude | ✅ More → Account & devices |
| 3 | Release build: R8 shrink, version from package.json, signed bundle script | Claude | ✅ `scripts\release-android.ps1` |
| 4 | Store screenshots + feature graphic | Claude | ✅ `marketing\play\` |
| 5 | Store listing text, Data safety answers, form answers | Claude | ✅ below |
| 6 | Support email + your full name in the app and on the pages | You → Claude | ⏳ send them to Claude |
| 7 | Google Play developer account ($25, one time, covers ALL your apps) | You | ⏳ |
| 8 | Upload key (keystore) | You | ⏳ step 4 below |
| 9 | Firebase console: anonymous sign-in, publish rules, restrict API keys, add SHA-1s | You (Claude guides) | ⏳ |
| 10 | 12 testers (their Gmail addresses) | You | ⏳ |
| 11 | Premium: Play Billing, paywall, sync locked to Premium on the server | Claude | after the closed test starts |

---

## Step 1 – Support email and your name (you)

Make a separate email address for Exsy (for example a new Gmail). It is **public**: Play shows it on the
store page, and users write to it. Send Claude the email and your full name (as on the Play account).
Claude puts them in `site-info.js`, and they then appear in the app (More → About & help) and on all three pages.

## Step 2 – Google Play developer account (you)

1. Go to play.google.com/console and sign up as a **Personal** account. The fee is $25 (about ₹2,100) once, and it covers every app you ever publish.
2. Verify your identity (government ID). Play also asks you to verify an Android phone with the Play Console app.
3. Your **developer name** is shown on the store, for example "Gulshan" or "Exsy Apps".
4. If you will sell Premium, also set up a **payments profile** (bank account for payouts) under
   Setup → Payments profile. Google keeps 15% of subscriptions.

## Step 3 – Create the app in Play Console (you)

Create app → Name **Exsy – Family Money Book** → App, Free → accept the declarations.
"Free" is correct even with Premium: Premium is an in-app subscription inside a free app.
A free app can never be switched to paid later, but in-app subscriptions are always allowed.

## Step 4 – Upload key (you, about 5 minutes)

Every update you ever upload must be signed with this key. **If you lose it, you can't update Exsy until
Google resets it** (it can be reset with Play App Signing, but that takes days). Keep two copies of the file
(for example a pen drive and your Google Drive) and write the password down.

Run this in PowerShell. It asks for a password and your name; use the same password for both questions.

```powershell
& "G:\AndroidStudio\jbr\bin\keytool.exe" -genkeypair -v -keystore "C:\Users\DELL\exsy-upload.jks" -alias exsy-upload -keyalg RSA -keysize 2048 -validity 10000
```

Then create the file `android\keystore.properties` (it is never committed to GitHub, because `.gitignore`
blocks it) with these 4 lines. Use forward slashes in the path:

```
storeFile=C:/Users/DELL/exsy-upload.jks
storePassword=YOUR_PASSWORD
keyAlias=exsy-upload
keyPassword=YOUR_PASSWORD
```

Build the upload file:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\release-android.ps1
```

The result is `apk\Exsy-1.21.0.aab`. That is the file you upload. The script stops if the key is missing,
because a bundle signed with the test key would be rejected.

## Step 5 – SHA-1 fingerprints for Google sign-in (you, Claude guides)

Google sign-in in the app only works if Firebase knows the fingerprint of the key that signed the installed app.
A Play-installed app is signed by **Google's** key, not yours, so Firebase needs both:

1. **Upload key**: run
   `& "G:\AndroidStudio\jbr\bin\keytool.exe" -list -v -keystore "C:\Users\DELL\exsy-upload.jks" -alias exsy-upload`
   and copy the `SHA1:` line.
2. **Play's app signing key**: Play Console → Exsy → Test and release → App integrity → App signing → copy the SHA-1.
   It appears after your first upload.
3. Firebase console → exsy-591a1 → Project settings → Your apps → Android app → Add fingerprint. Add both.
   Download the new `google-services.json` into `android\app\`, then rebuild.

The fingerprint is not a secret. It is like a public ID of your key that lets Google check the app is really yours.

## Step 6 – Firebase console (you, still pending from Part D)

1. Authentication → Sign-in method → turn on **Anonymous** (keeps old sync-code phones working).
2. Update the phones to the newest Exsy.
3. Firestore → Rules → paste `firestore.rules` → Publish.
4. Google Cloud console → APIs & Services → Credentials → restrict the browser key to the website
   (gulshanmsgit.github.io) and the Android key to the package name `io.github.gulshanmsgit.exsy` + SHA-1s.
5. Tell Claude when done. Claude then tests that sign-in, sync and the website still work.

## Step 7 – Closed test (you)

1. Play Console → Test and release → Testing → Closed testing → Create track → add testers as an email list (12+ Gmail addresses).
2. Upload `Exsy-x.y.z.aab`, then write release notes (e.g. "First test version").
3. Send testers the opt-in link. They must **accept the link and install from Play**, and stay opted in for **14 days in a row**.
   Ask a few more than 12 (say 15) in case someone drops out.
4. After 14 days: Dashboard → **Apply for production**. Google asks how testing went and what you changed. Answer honestly and briefly.

---

## Store listing (copy-paste)

**App name** (max 30): `Exsy – Family Money Book`

**Short description** (max 80):
`Family money book for lending, chits, EMIs and budgets. Offline. No ads.`

**Full description** (max 4000):

```
Exsy is a simple money book for Indian families: what you spend, what you lend, what you owe, and whose money is whose.

WRITE IT DOWN IN SECONDS
• Expense, income, transfer, lent, got back, borrowed and repaid – one tap each
• Paste or share a bank SMS / UPI message and Exsy fills in the amount and shop for you
• Type sums like 120+45 straight into the amount box
• Undo any save

KNOW WHO OWES WHAT
• A page for every person you lend to or borrow from, with a running balance
• Send a polite reminder or a PDF statement on WhatsApp
• Keep track of family money – yours, your parents', your brother's – separately

CHIT FUNDS, MADE EASY
• Run a chit as the organiser: members, monthly collections, who has paid
• Random draw on screen, winner's payout and commission worked out for you

EMIs AND LOANS
• Monthly EMI, interest, GST and the full schedule
• See what is paid and what is left

BUDGETS AND REPORTS
• Monthly budget and limits per category, with a warning before you go over
• Monthly and yearly reports, calendar view, search
• Export to CSV or PDF

PRIVATE BY DESIGN
• No ads, no tracking, no selling of data
• Works fully offline – your book stays on your phone unless you sign in
• Optional Google sign-in to use the same book on more than one phone
• PIN lock and "hide amounts" for when someone looks over your shoulder
• Download a backup any time, and delete your account and data inside the app

Exsy does not connect to your bank and never asks for bank or card logins.
```

When Premium is ready, Claude adds a "Free and Premium" paragraph.

**Category:** Finance · **Tags:** Budget, Expense tracker, Personal finance (pick what Play offers)
**Contact email:** your support email · **Website:** https://gulshanmsgit.github.io/Exsy-/
**Privacy policy:** https://gulshanmsgit.github.io/Exsy-/privacy.html
**Graphics:** icon 512×512 (`icons\icon-512.png`), feature graphic (`marketing\play\feature-graphic.png`),
phone screenshots (`marketing\play\screen-01.png` … `screen-11.png`, upload 4–8 of the best).

---

## App content forms (Play Console → Policy → App content)

| Form | Answer |
|------|--------|
| **Privacy policy** | https://gulshanmsgit.github.io/Exsy-/privacy.html |
| **Ads** | No, my app does not contain ads |
| **App access** | All functionality is available without special access. Sign-in is optional, and any Google account works. |
| **Content rating** | Category: *Utility, Productivity, Communication or Other*. Answer **No** to violence, sexual content, language, drugs, gambling (a chit draw is not gambling: no money is staked in the app), user-to-user chat and location sharing. Expected rating: Everyone / 3+ |
| **Target audience** | 18 and over only. Not designed for children. |
| **News app** | No |
| **Government app** | No |
| **Financial features** | Pick the personal finance / money management (budgeting, expense tracking) option. Exsy gives **no** loans, does **no** payments or transfers, and has **no** trading or crypto. |
| **Health apps** | Not a health app |
| **Data safety** | see below |
| **Account deletion** | In-app: More → Account & devices → Delete my account and data. Web link: https://gulshanmsgit.github.io/Exsy-/delete-account.html |

### Data safety answers

These match `privacy.html`. If one changes, change the other too.

- **Does your app collect or share any of the required user data types?** Yes. Data sent to Firebase when the user signs in counts as "collected", even though only the user can read it.
- **Is all of the user data collected by your app encrypted in transit?** Yes (HTTPS only).
- **Do you provide a way for users to request that their data is deleted?** Yes.

| Data type | Collected | Shared | Optional? | Purpose |
|-----------|-----------|--------|-----------|---------|
| Personal info → **Name** | Yes | No | Optional (only when signing in) | Account management |
| Personal info → **Email address** | Yes | No | Optional | Account management |
| Personal info → **User IDs** | Yes | No | Optional | Account management, App functionality |
| Financial info → **Other financial info** (the money book) | Yes | No | Optional (only synced when signed in) | App functionality |
| Personal info → **Other info** (names/phone numbers of people the user adds) | Yes | No | Optional | App functionality |
| Everything else (location, contacts list, SMS, photos, files, app activity, device IDs, crash logs…) | No | – | – | – |

"Shared" means given to another company for its own use. Firebase is Google acting as Exsy's service
provider, which Play counts as *not* sharing. Data that never leaves the phone (not signed in) does not count
as collected.

---

## Before each release (checklist)

1. Bump `version` in `package.json` (e.g. 1.21.0 → 1.22.0). The Android version code follows automatically.
2. Test **on the phone app**, not only the website: typing an amount + Save, PDF share, Back button, sign-in.
3. `powershell -ExecutionPolicy Bypass -File scripts\release-android.ps1`
4. Upload `apk\Exsy-<version>.aab`, write what changed, and roll out.

## Costs

| Item | Cost |
|------|------|
| Play developer account | $25 once, for all your apps |
| Firebase | Free (Spark) now. Premium's server check needs Blaze (pay-as-you-go). At small scale it stays inside the free allowance; set a ₹ budget alert |
| Google's share of Premium | 15% of each subscription |
| Domain name (optional, instead of github.io) | about ₹1,000 a year |
