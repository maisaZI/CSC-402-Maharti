# Maharti | مهارتي

A peer-to-peer skill exchange app for university students: offer a skill you know and learn another in return.

CSC 402 Mobile Application Programming · Team 01 · Imam Abdulrahman Bin Faisal University

## Features
- Sign up and log in with a university email
- Skill profile: skills to teach and skills to learn
- Home recommendations, search and filters
- Student profiles and their reviews
- Exchange requests with proposed dates and times
- Accept or decline requests; accepting a time saves the session
- My Exchanges: reschedule, mark as completed, review
- Notifications for incoming requests

## Architecture
Single Activity → NavHost → Route/Screen → ViewModel (StateFlow) → `MahartiRepository` → Room.

Database tables: User, Category, Skill, UserSkill, ExchangeRequest, Availability, SessionScheduling, Rating, PasswordReset.

```text
app/src/main/java/com/example/maharti/
├── data/         models, Room entities and DAOs, repository
├── navigation/   routes and navigation graph
├── ui/           screens, components, theme
└── viewmodel/    ViewModels
```

## Build and run
1. Open the `AndroidProject` folder in an Android Studio version that supports Android Gradle Plugin 9.4.
2. Let Gradle sync (Gradle 9.6, Kotlin 2.2.10).
3. Run `app` on an emulator or device. minSdk 26, targetSdk 37.

Sample students and skills are added on first launch.

## Trying the main flow
1. Sign up with an email of 10 digits followed by `@iau.edu.sa`, then add skills to teach and to learn.
2. Sign out and sign up a second student with matching skills.
3. Find the first student and send an exchange request with a date and time.
4. Sign out, log in as the first student and accept the request.
5. Open My Exchanges to see the saved session.

## Current limitations
- Login is local to the device and does not verify the password. An unknown university email creates a new account.
- Forgot Password records a reset request on the device; no email is sent.
- Data stays on the device; there is no online backend.

## Screen ownership
| Member | Screens |
| --- | --- |
| Monera Alhajri | Login, Notifications, bottom navigation |
| Reyouf Alshehri | Sign Up, Exchange Request (receiver) |
| Lena Alghamdi | Home, Build Profile |
| Maisa Alzahrani | Search, Filters, Forgot Password |
| Lyan Alzahrani | Student Profile, Review Exchange |
| Haya Alamri | Exchange Skills, Session Scheduling |
| Samar Alasmakh | My Exchanges, My Profile, integration |
