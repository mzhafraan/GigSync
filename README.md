# GigSync — Android Freelance Marketplace (Multi-Module)

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Architecture-Multi--Module-1B365D" alt="Multi-Module" />
  <img src="https://img.shields.io/badge/Networking-Retrofit_%2B_OkHttp-2E7D32" alt="Retrofit" />
</p>

**GigSync** is an Upwork-lite freelance marketplace Android application built natively with **Kotlin** and **Jetpack Compose** using a **multi-module architecture**. It separates the Client and Freelancer apps while sharing networking, authentication, models, and reusable UI components through a common `:shared` module.

> **Backend Companion Repository:** [mzhafraan/backend_gigsync](https://github.com/mzhafraan/backend_gigsync) — Laravel 11 + MySQL REST API (Sanctum, Google OAuth, Jobs, Proposals, Contracts, Milestones, Chat, Wallet, Reviews, Notifications).

---

## Module Structure

```text
GigSync/
├── app-client/       # Client app: job posting, client dashboard, applicant review
├── app-freelancer/   # Freelancer app: adaptive job feed, filtering, proposals, projects, profile
└── shared/           # Shared networking, repositories, DTOs, auth, theme, UI components & unit tests
```

---

## Key Features

### Client App (`:app-client`)
- **Job Management Dashboard (`ClientJobDashboardScreen`)** — View and manage posted projects.
- **Post Job (`PostJobScreen`)** — Create new freelance job listings connected to the backend API.
- **Applicant Review (`ApplicantListScreen`)** — Inspect incoming freelancer proposals and applicant details.

### Freelancer App (`:app-freelancer`)
- **Adaptive Two-Pane Job Exploration (`FreelancerJobsAdaptiveScreen`)** — Responsive job list and detail layout optimized for both phones and tablets.
- **Job Feed & Filtering (`FreelancerJobFeedScreen`, `JobFilterBottomSheet`)** — Browse jobs and filter by skills/criteria.
- **Proposal Workflow (`SubmitProposalScreen`, `MyProposalsScreen`, `ProposalDetailScreen`)** — Submit proposals and track their status.
- **My Projects & Profile (`FreelancerMyProjectsScreen`, `FreelancerProfileScreen`)** — Manage active projects and user profile information.
- **Authentication (`FreelancerLoginScreen`, `FreelancerRegisterScreen`)** — Email/password and Google Sign-In via Android Credential Manager.

### Shared Core (`:shared`)
- **Networking Layer** — Retrofit 2.11, OkHttp 4.12, `AuthInterceptor` (Bearer token injection), and `kotlinx.serialization`.
- **Repository Pattern** — Clean switching between `RemoteJobRepository` / `RemoteProposalRepository` and `FakeJobRepository` / `FakeProposalRepository` via `RepositoryProvider`.
- **Session Persistence** — Token and user session storage backed by Jetpack DataStore.
- **Reusable Design System** — Shared Material 3 theme, typography, top bar, buttons, error state cards, currency & date formatters.
- **Unit Testing** — 5 test suites covering authentication ViewModel logic, model serialization, and remote repositories (`shared/src/test`).

---

## Tech Stack

- **Language:** Kotlin 2.2.10 (Coroutines)
- **UI:** Jetpack Compose (Material 3, Compose BOM `2026.02.01`), Navigation Compose, Coil 2.7
- **Auth & Storage:** Android Credential Manager + Google ID (`googleid`), Jetpack DataStore
- **Networking & Serialization:** Retrofit 2.11, OkHttp 4.12, Kotlinx Serialization 1.7.3
- **Testing:** JUnit 4, `kotlinx-coroutines-test`, Espresso
- **Build System:** Gradle Version Catalog (`gradle/libs.versions.toml`), AGP 9.4.1

---

## Local Setup

1. Clone this repository and open it in **Android Studio**:
   ```bash
   git clone https://github.com/mzhafraan/GigSync.git
   ```
2. Run the companion Laravel backend from [mzhafraan/backend_gigsync](https://github.com/mzhafraan/backend_gigsync) (or switch `RepositoryProvider` to the built-in fake repositories for offline UI exploration).
3. Configure your local backend base URL in:
   - `shared/src/main/java/com/d3ifcool/freelanceos/core/network/RetrofitClient.kt`
   - Default emulator URL uses `http://10.0.2.2:8000/`.
4. *(Optional — Google Sign-In)* Replace `YOUR_GOOGLE_WEB_CLIENT_ID.apps.googleusercontent.com` in:
   - `app-freelancer/src/main/java/com/d3ifcool/freelanceos/freelancer/presentation/FreelancerLoginScreen.kt`
   - `shared/src/main/java/com/d3ifcool/freelanceos/feature/presentation/screen/LoginScreen.kt`
5. Select run configuration **`app-client`** or **`app-freelancer`**, sync Gradle, and run on an emulator or device.

---

## Unit Tests

```bash
./gradlew :shared:testDebugUnitTest
```

---

## Team Credits

Originally developed as a team coursework project (*Tugas Besar*, Application Software Engineering — Telkom University):

| Student ID | Name | GitHub |
| :--- | :--- | :--- |
| 607062430006 | Muhammad Zhafran Mufadhdhol | [@mzhafraan](https://github.com/mzhafraan) |
| 607062400093 | Riza Fahmi Muharram | [@rizafahmimuharram](https://github.com/rizafahmimuharram) |
| 607062430007 | Maikel Buala Beriman Hulu | [@MaikelBualaBerimanHulu](https://github.com/MaikelBualaBerimanHulu) |

---

*Note: This public repository is a sanitized portfolio mirror with credentials replaced by placeholders and build/IDE caches excluded.*
