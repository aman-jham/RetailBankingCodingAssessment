# Retail Banking – Android Assessment

A simplified retail banking app in Kotlin and Jetpack Compose: splash screen, login with a
one-time code, account summary from a public API, bottom navigation, biometric unlock and
German localisation.

It is a demo, not a production banking app. Login and account data are mocked; customer
details come from the public [JSONPlaceholder Users API](https://jsonplaceholder.typicode.com/users).

| Splash | Login | One-time code | Home | Account details |
|---|---|---|---|---|
| ![Splash](docs/screenshots/00_splash.png) | ![Login](docs/screenshots/01_login.png) | ![OTP](docs/screenshots/02_otp.png) | ![Home](docs/screenshots/03_home.png) | ![Account](docs/screenshots/04_account.png) |

| Payments (placeholder) | Cards (placeholder) | Profile | Dark mode | German |
|---|---|---|---|---|
| ![Payments](docs/screenshots/05_payments.png) | ![Cards](docs/screenshots/08_cards.png) | ![Profile](docs/screenshots/06_profile.png) | ![Dark](docs/screenshots/07_home_dark.png) | ![German](docs/screenshots/09_home_german.png) |

---

## Build and run

Requirements: a recent Android Studio (AGP 8.13), JDK 17, Android SDK 36. The app runs on Android 8.0 (API 26) and newer.

```bash
git clone https://github.com/aman-jham/RetailBankingCodingAssessment.git
cd RetailBankingCodingAssessment
./gradlew installDevDebug        # build and install on a connected device or emulator
```

Or open the folder in Android Studio, pick the `devDebug` build variant and run the `app`
configuration.

**Build variants**

One flavour dimension (`environment`) and the two standard build types:

| Variant | Application id | App name | Notes |
|---|---|---|---|
| `devDebug` | `com.amanjham.retailbanking.dev` | Retail Bank Dev | Day-to-day development. Demo hints on screen, screenshots allowed. |
| `devRelease` | `com.amanjham.retailbanking.dev` | Retail Bank Dev | Shrunk with R8, like production, against the dev environment. |
| `prodDebug` | `com.amanjham.retailbanking` | Retail Bank | Debuggable build against production. |
| `prodRelease` | `com.amanjham.retailbanking` | Retail Bank | The build that would ship: shrunk, signed, screenshots blocked. |

Dev and prod install side by side. Each flavour sets its own API address
(`BuildConfig.API_BASE_URL`), which the app hands to the network layer through Hilt. The
demo has one backend, so both currently point at JSONPlaceholder.

**Release signing**

Release builds are signed when a `keystore.properties` file exists in the project root;
without it they still build and are left unsigned. Neither that file nor the keystore is
committed. To set it up, copy `keystore.properties.example` to `keystore.properties`,
create a keystore with the `keytool` command shown in it, and fill in the passwords.

```bash
./gradlew assembleProdRelease    # app/build/outputs/apk/prod/release/
```

**Demo login**

| Step | Value |
|---|---|
| Username | `testuser` (case-insensitive) |
| Password | `Password123` |
| One-time code | `123456` |

Debug builds show these hints on screen. Five wrong passwords lock login for 30 seconds;
three wrong codes end the attempt.

**Tests**

```bash
./gradlew testDebugUnitTest          # 97 JVM tests: unit, integration and Compose UI (Robolectric)
./gradlew lintDevDebug

# 10 tests on a device or emulator: end-to-end journeys, Keystore vault, settings storage
./gradlew :app:connectedDevDebugAndroidTest :core:security:connectedDebugAndroidTest
```

**Baseline profile**

```bash
./gradlew :app:generateBaselineProfile   # regenerate on a Gradle-managed emulator (about 5 minutes)
./gradlew :baselineprofile:connectedProdBenchmarkReleaseAndroidTest   # startup benchmark, physical device
```

An ordinary `./gradlew build` never starts that emulator; only the two commands above do.

---

## Features

### Required

| Requirement | Implementation |
|---|---|
| Splash screen | Android 12+ SplashScreen API (`core-splashscreen`, backported to older versions), brand logo, fade-out exit. No extra splash activity and no artificial delay. |
| Login | Username/password with field validation, error messages, loading state, no password stored. Mock authentication. |
| Home | First user from `GET /users` as the customer (name, username, email) plus three mocked accounts with type, masked number and balance. Loading indicator, error message with retry. |
| Bottom navigation | Home, Payments, Cards, Profile. Selected tab highlighted, each tab keeps its own back stack and state, Back from any tab returns to Home. Switching tabs does **not** recreate screens or repeat the API request. |
| Unit tests | 97 JVM tests plus 10 instrumented tests (see [Testing](#testing)). |

### Bonus

| Feature | Notes |
|---|---|
| Logout | Ends the session, clears cached customer data and any saved login. |
| Pull to refresh | Reloads customer data, bypassing the cache. A failed refresh keeps the old data and shows a snackbar. |
| Account details | Tap an account to open it (stays inside the Home tab). |
| Error recovery | Typed errors (no connection, server error with code, no data, unknown) with retry. |
| Session management | 5-minute inactivity timeout, session ends when the app is closed. |
| Build variants | `dev` and `prod` flavours, R8-shrunk and signed release builds. |
| Two-step login | Password, then a one-time code (mock MFA). |
| Biometric unlock | Optional, turned on from Profile. See [Security](#security). |
| Dark mode | Follows the system setting. |
| Localisation | English and German, including plurals and locale-aware money format. Per-app language on Android 13+. |
| Accessibility | Content descriptions, headings, live-region error messages, account cards read as one sentence ("Savings Account ending 5678, available balance £12,750.00"), password toggle labels. |
| UI tests | Compose UI tests for the login screen in English and German, and end-to-end journeys on a device. |

---

## Architecture

Clean Architecture with MVVM and unidirectional data flow, split into Gradle modules by
layer and by feature.

```
┌──────────────────────── ui ─────────────────────────┐
│ Composable screen ──events──▶ ViewModel             │
│        ▲                          │                 │
│        └──── StateFlow<UiState> ──┘                 │
└───────────────────────────┬─────────────────────────┘
                            ▼
┌──────────────────────── domain (pure Kotlin) ───────┐
│ Models: Customer, Account, Money, DataResult        │
│ Repository interfaces, ValidateLoginInputUseCase,   │
│ SessionManager                                      │
└───────────────────────────┬─────────────────────────┘
                            ▼
┌──────────────────────── data ───────────────────────┐
│ DefaultCustomerRepository → UsersApi (Retrofit)     │
│ MockAccountRepository, MockAuthRepository           │
│ KeystoreBiometricVault, PrefsBiometricSettings      │
└─────────────────────────────────────────────────────┘
            Hilt wires implementations to interfaces
```

- **UI layer.** Each screen is split into a `…Route` (gets the ViewModel, handles navigation)
  and a stateless `…Screen` that only renders state. Stateless screens are easy to preview and
  test. ViewModels expose one `StateFlow<UiState>` (sealed types such as Loading / Error /
  Content) and plain functions for events. State is collected with
  `collectAsStateWithLifecycle`.
- **Domain layer.** No Android or networking imports, so it is tested with plain JUnit.
  A use case is added only where there is real logic (`ValidateLoginInputUseCase`); simple
  reads go straight to the repository interface, to avoid pass-through classes.
- **Data layer.** Implements the domain interfaces. Network models (`UserDto`) are mapped to
  domain models at the edge, and exceptions are turned into a typed `DataError`, so the
  rest of the app never sees Retrofit or HTTP types.

### Why MVVM rather than MVI

The screens have few events and simple state. A single immutable `UiState` per screen with
event functions gives the main benefits of MVI (predictable, testable state) without
intent and reducer boilerplate. For screens with many interacting events (for example a
multi-step payment), moving to an MVI-style reducer would be a small change.

### Avoiding repeated requests

- ViewModels load data in `init`, not in a composable effect, so recomposition never
  triggers a request.
- Tab navigation uses `saveState` / `restoreState` / `launchSingleTop`, so a tab's screen
  and ViewModel survive switching away and back.
- `DefaultCustomerRepository` caches the customer in memory behind a `Mutex`. Home and
  Profile share one request, even if both ask at the same moment. The cache is cleared on
  logout or session end; pull to refresh bypasses it. A response that arrives after the
  cache was cleared belongs to the old session, so it is discarded instead of cached.

### Navigation

```
Root NavHost
 ├─ Login ─▶ One-time code ─▶ Main      (login screens are removed from the back stack)
 ├─ Unlock ─▶ Main                      (when a saved biometric login exists)
 └─ Main: Scaffold + bottom bar + nested NavHost
      ├─ Home graph: Home ─▶ Account details
      ├─ Payments   ├─ Cards   └─ Profile
```

Routes are type-safe (`@Serializable` classes, Navigation 2.9). Leaving the signed-in area
is driven by `SessionManager.state`: logout, inactivity timeout and app close all go
through one place in `AppNavHost`, not through individual screens. That guard runs on every
navigation as well as every session change, and the signed-in area is only drawn while a
session is active.

### Modules

```
:app                  MainActivity, splash, root NavHost, bottom navigation, build variants, manifest and security config
:feature:login        Login and one-time code screens
:feature:unlock       Biometric unlock
:feature:home         Home and account details
:feature:profile      Profile, biometric setting, logout
:feature:payments     Placeholder
:feature:cards        Placeholder
:core:model           Customer, Account, Money, DataResult            (pure Kotlin)
:core:domain          Repository interfaces, use case, SessionManager  (pure Kotlin)
:core:data            Repositories, mocks, Hilt bindings
:core:network         Retrofit API, DTOs, OkHttp setup
:core:security        Keystore biometric vault, settings
:core:designsystem    Theme, logo, loading/error/placeholder components
:core:ui              Shared UI helpers: money formatting, error messages, biometric prompt
:core:testing         Fakes and test rules shared by every module's tests
:baselineprofile      Baseline profile generator and startup benchmark
```

```
            :app
   ┌──────────┼─────────────────────┐
:feature:*    │                     │
   │      :core:data  :core:security
   │          │   └─ :core:network  │
   ├─ :core:ui ─ :core:designsystem │
   └──────── :core:domain ◀─────────┘
                  │
              :core:model
```

- Features depend only on `core` modules, never on each other. `:app` connects them: each
  feature exposes its routes and a `NavGraphBuilder` extension (for example `loginFlow`,
  `homeGraph`), and `:app` decides what happens next (for example "logged in → Main").
- `:core:model` and `:core:domain` are plain Kotlin/JVM modules. The compiler, not just
  convention, stops Android or network code leaking into the domain.
- Each module has its own strings (English and German), so a feature carries everything it
  needs.
- Implementations (`:core:data`, `:core:security`) are used only by `:app`. Features see
  the interfaces in `:core:domain`, and Hilt provides the implementation at runtime.

**Build logic.** Shared Gradle setup lives in convention plugins in `build-logic/`, an
included build, as in Now in Android: `retailbanking.android.application`,
`retailbanking.android.library`, `retailbanking.android.compose`,
`retailbanking.android.feature`, `retailbanking.hilt` and `retailbanking.jvm.library`. A
feature's build file is three lines. An included build is used rather than `buildSrc`
because a change to it does not invalidate the build cache of every module, and the
plugins are applied explicitly by id. The library plugin builds a device-test APK only for
modules that have device tests.

**Baseline profile.** The `:baselineprofile` module drives the main journey (cold start →
login → one-time code → home → every tab) with UI Automator and records the code it uses.
The profile ships in the app (with `profileinstaller`), so that code is compiled ahead of
time on install instead of being interpreted on first launch. It is generated on a
Gradle-managed emulator, so the result does not depend on whichever device is connected,
and one profile is shared by the dev and prod flavours because they run the same code. A
Macrobenchmark compares cold start with and without the profile.

---

## Libraries and why

| Area | Choice | Reason |
|---|---|---|
| UI | Jetpack Compose, Material 3 | Current Android UI toolkit; theming, dark mode and accessibility semantics built in. |
| Architecture | ViewModel, StateFlow, Coroutines | Lifecycle-aware state that survives rotation; structured concurrency. |
| DI | Hilt | Standard for Android; makes swapping fakes and real implementations trivial. |
| Networking | Retrofit 3, OkHttp 5, kotlinx.serialization | Mature and widely used; kotlinx.serialization is Kotlin-first (no reflection) and also powers type-safe navigation. |
| Navigation | Navigation Compose (type-safe routes) | Back stack per tab, state saving, compile-time checked arguments. |
| Splash | `androidx.core:core-splashscreen` | Official API with the same behaviour on every supported Android version. |
| Biometrics | `androidx.biometric` | Handles device differences; supports `CryptoObject` for key binding. |
| Testing | JUnit 4, kotlinx-coroutines-test, MockWebServer, Robolectric, Compose UI test | Fast JVM tests for every layer, including real HTTP parsing and UI. |
| Build | Gradle Kotlin DSL, version catalog, convention plugins | One place for versions and shared setup. |
| Performance | Baseline Profile, Macrobenchmark, profileinstaller | Faster cold start and first login; measurable with the benchmark. |

No mocking library is used. Tests use **hand-written fakes** (`FakeAuthRepository`,
`FakeCustomerRepository`, `FakeBiometricVault`, `FakeClock`) behind the same interfaces the
app uses. Fakes behave like the real thing, keep tests readable, and don't break when
implementation details change.

---

## Testing

**97 JVM tests + 10 instrumented tests.**

| Kind | What is covered |
|---|---|
| Unit | Login validation, account masking, money formatting (UK and German), mock authentication (lockout, unlock after 30 s with a fake clock, OTP attempts, single-use code), session manager (timeout, activity after the timeout, a clock that goes backwards, logout, lock vs logout, biometric enable/disable/unlock, saved session tied to its user), all ViewModels (Login, OTP, Home, Profile, Account details, Unlock). |
| Integration | `DefaultCustomerRepository` with the real Retrofit + JSON stack against **MockWebServer**: success mapping, caching, force refresh, HTTP 500, empty list, dropped connection, malformed JSON, failures not cached, a response discarded when the cache is cleared mid-request. |
| UI (Compose, Robolectric) | Login: empty-field errors, wrong password message, singular/plural wording, password toggle labels, button disabled while loading, session-expired message. German: labels, validation and plurals. |
| End-to-end (device) | The real app with Hilt, only the customer API faked: login and code → home shows the customer and all three accounts; switching tabs keeps Home without a new request; an API failure shows the error and Retry recovers; logout returns to login and clears cached data. Expected text comes from the app's resources, so the tests pass in any device language. |
| Instrumented | Keystore vault: starts empty, refuses to save without biometric authentication, no decrypt cipher without a token. Settings storage: defaults, values survive a new instance, clearing the owner. |

Time-based rules use an injected `Clock`, so lockout and session timeout are tested
instantly and deterministically. In the app that clock counts from device boot, not wall
time, so changing the date or time in system settings cannot stretch a session or shorten
a lockout.

---

## Security

The brief is a demo, so this splits what is implemented from what a production banking app
would add.

### Implemented

| Area | What the app does |
|---|---|
| Credentials | Password is never stored or logged and is cleared from ViewModel state right after the login call. |
| Login errors | One generic message for wrong username or password (doesn't reveal which). |
| Brute force | Lockout for 30 s after 5 failures; OTP limited to 3 attempts and single use. *In production this must be enforced by the server.* |
| MFA | Password and one-time code (mocked), shaped so a real OTP or push approval can replace it. |
| Session | Tokens in memory only. Session ends after 5 minutes of inactivity, when the app is closed, and on logout; each clears cached personal data. Inactivity is measured with a boot-time clock the user cannot change, a tap after the timeout locks the session instead of reviving it, and the signed-in area is checked on every navigation. |
| Biometric unlock | Opt-in. The refresh token is encrypted with an AES-256-GCM key in the **Android Keystore** that requires a **strong biometric for every use** and is **invalidated when new biometrics are enrolled**. The token is only encrypted and decrypted through a `BiometricPrompt.CryptoObject`, so it cannot be read without a real biometric check, even on a rooted device. The saved session is tied to the user who turned it on: a full login by anyone else forgets it. Logout deletes it. |
| Network | HTTPS only (`cleartextTrafficPermitted="false"`), system CAs only (user-installed proxy certificates are not trusted). HTTP logging only in debug builds and without bodies. |
| Screen | `FLAG_SECURE` in release builds hides balances from screenshots, recordings and the recents preview. Touches are ignored while another app draws over this one (tapjacking). |
| Data at rest | `allowBackup="false"` and data-extraction rules exclude everything from cloud backup and device transfer. |
| Display | Account numbers are always masked; money uses `Long` minor units, never floating point. |
| Build | R8 shrinking and obfuscation in release builds (verified working on a device). Verbose, debug and info logging is stripped from release builds; line numbers are kept so crash traces can be decoded with `mapping.txt`. Release signing reads a local `keystore.properties` that is never committed. Only the launcher activity is exported. |

### What production would add

| Area | Approach |
|---|---|
| Authentication | OAuth 2.0 / OpenID Connect Authorization Code flow with PKCE against the bank's identity provider (for example **Keycloak**), using AppAuth. `AuthRepository` and `AuthTokens` are already shaped like a token response, so only the data layer changes. |
| Device binding | On activation, generate a Keystore key pair (StrongBox where available), register the public key with the backend, and sign sensitive requests with it. Combined with key attestation this proves the request comes from the registered device. Biometric unlock would then unlock that signing key instead of storing a refresh token. |
| Token handling | Short-lived access tokens; refresh token rotation with reuse detection on the server. |
| Certificate pinning | OkHttp `CertificatePinner` with backup pins for the bank's own domains. Left out here because JSONPlaceholder sits behind a CDN whose certificates rotate, so pins would break the app. |
| Device integrity | Play Integrity API verdicts checked on the server; root and hooking detection as signals, not as the only defence. |
| Step-up authentication | Strong Customer Authentication (PSD2) for payments and new payees, with dynamic linking of amount and payee. |
| Backend | App talks only to a **BFF** (backend for frontend), which handles core banking integration, rate limiting and fraud checks. |
| Compliance | OWASP MASVS as the checklist; GDPR for personal data; BaFin / FCA requirements depending on market. |

---

## Localisation

- All text is in string resources: `values/` (English, UK) and `values-de/` (German).
- Plurals use `<plurals>` so "1 attempt" / "2 attempts" and "1 Versuch" / "2 Versuche" are correct.
- Money keeps the account currency (GBP) but follows the language's number style:
  `£5,250.00` in English, `5.250,00 £` in German.
- `generateLocaleConfig` lists the languages for the system per-app language setting
  (Android 13+: Settings → Apps → Retail Bank → Language).

---

## Branching and releases

```
feature/*  fix/*  docs/*  ──PR──▶  bundle/<version>  ──PR──▶  prerelease  ──PR──▶  main
                                                               tag v<version>-rc.N   tag v<version>
```

- Each piece of work lives on its own branch and has its own pull request into the
  bundle branch for the version it ships in (for example `bundle/1.0.0`). The pull requests
  are small and merged in order, so each one shows a single step.
- When a bundle is complete it is merged into `prerelease` and tagged as a release
  candidate (`v1.0.0-rc.1`). This is the build that would go to testers.
- When the release candidate is accepted, `prerelease` is merged into `main` and tagged
  with the version (`v1.0.0`). `main` only ever holds released code.
- Pull requests are merged with merge commits, not squashed, so the history of every
  branch is kept.

---

## Known limitations

- **Mock data.** Login, one-time code and accounts are local mocks. JSONPlaceholder has no
  concept of a logged-in user, so the first user is used as the customer.
- **Lockout is client side** and resets when the process restarts. A real lockout belongs
  on the server.
- **Session is in memory.** After the process is killed, the user logs in again (or unlocks
  with biometrics if they turned it on).
- **Biometric unlock with mock tokens.** The saved refresh token is not rotated on unlock
  (like Keycloak's default). With rotation, the new token would be re-encrypted after a
  second prompt, or device binding would replace the stored token (see above).
- **Payments and Cards** are placeholders, as the brief allows.
- **One backend.** The `dev` and `prod` flavours point at the same public API; the split
  shows where a real environment address would go.
- **Dependency versions** are pinned to the set the app was built and tested with. Lint
  reports newer versions; they were left alone to keep the build stable.
- **Baseline profile benchmarks** need a physical device for meaningful numbers, so they
  are not part of the normal build.
- **No offline cache.** Customer data is cached in memory only; a Room or DataStore cache
  would allow showing last-known data offline.
- **No CI pipeline.** Tests, lint and the release build are run locally. A pipeline would
  run them on every push, add static security scanning, and sign the release build with
  secrets.
