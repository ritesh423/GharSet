# GharSet

GharSet is an Android app for reporting and tracking maintenance problems in apartment buildings. The repository and internal package still use the original LocalFix name.

**Download:** [GharSet v0.1.1 Android APK](releases/GharSet-v0.1.1-debug.apk) (Android 8.0 or newer, debug-signed pilot build). The APK is configured for the project's shared demo backend. Sign-in and request tracking require that backend to be available.

<img src="assets/screenshots/gharset-sign-in.png" width="240" alt="GharSet sign-in screen with the updated logo and illustration">

I started this project because of a problem I have seen in my own apartment. Most maintenance complaints are shared through phone calls, chat messages, or in-person conversations. It becomes difficult to know who is handling an issue, whether any progress has been made, or if the complaint was forgotten completely.

My first goal is to use LocalFix in my apartment and improve it from feedback by actual residents and maintenance workers. I plan to share an APK directly, not publish it in an app store.

> **Current status:** The resident → manager → worker flow works in the Android app and FastAPI backend. The shared demo backend is configured on Render with a Neon database; check its availability before inviting people to install the APK.

## Resident experience

<table>
  <tr>
    <td align="center"><img src="assets/screenshots/resident-home.png" width="250" alt="LocalFix resident home screen"><br><strong>Resident home</strong></td>
    <td align="center"><img src="assets/screenshots/resident-requests.png" width="250" alt="LocalFix resident requests screen"><br><strong>Request tracking</strong></td>
    <td align="center"><img src="assets/screenshots/request-detail.png" width="250" alt="LocalFix request details screen"><br><strong>Request details</strong></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/screenshots/create-request-details.png" width="250" alt="LocalFix request form details"><br><strong>Issue details</strong></td>
    <td align="center"><img src="assets/screenshots/create-request-preferences.png" width="250" alt="LocalFix photo, urgency, and access-time form"><br><strong>Visit preferences</strong></td>
    <td align="center"><img src="assets/screenshots/resident-profile.png" width="250" alt="LocalFix resident profile screen"><br><strong>Resident profile</strong></td>
  </tr>
  <tr>
    <td colspan="3" align="center"><img src="assets/screenshots/splash.png" width="250" alt="LocalFix splash screen"><br><strong>Launch experience</strong></td>
  </tr>
</table>

## What the app does

- Residents sign in, join their apartment using a manager's invite code, report an issue with an optional photo, and follow it through completion. Unfinished forms and failed submissions stay on the device until they can be sent.
- Managers see the property's requests, invite residents and workers, set priorities, and assign work.
- Workers see their assigned jobs, start a repair, and submit a completion note, parts used, and a photo. Residents can then confirm the repair or ask for more work, with a rating and feedback.
- The backend checks who can access each property and keeps ticket history in PostgreSQL. Repeated requests and retries do not create duplicate tickets.
- People check the app for changes; there are no push notifications in this small pilot.

Issue and worker completion photos are stored privately by the backend and are shown only to the people allowed to view the ticket.

## Architecture

```text
Jetpack Compose UI
        │
ViewModel + StateFlow
        │
Repositories ──────────── Room (drafts and pending actions)
        │
      JSON API
        │
FastAPI → Service layer → SQLAlchemy → SQLite locally / Neon PostgreSQL when hosted
                                          └────→ private ticket photos
```

I built it one complete flow at a time, from the Android screen through the API to the database.

## Tech stack

| Area | Technologies |
| --- | --- |
| Android | Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coroutines, StateFlow |
| Local data | Room, schema migrations, Android Photo Picker, Coil |
| Backend | Python, FastAPI, Pydantic, Uvicorn |
| Persistence | SQLAlchemy, Alembic, SQLite for local development, Neon PostgreSQL for the shared server and photos |
| Shared setup | Render free web service, Docker, Firebase Authentication |
| Testing | JUnit, Compose UI tests, Room migration tests, FastAPI TestClient, Ruff, Android Lint |

## Run the developer demo locally

### Backend

Python 3 and a virtual environment are required.

```shell
cd backend
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements-dev.txt
.venv/bin/alembic upgrade head
.venv/bin/uvicorn app.main:app --reload
```

The API runs at `http://127.0.0.1:8000`; interactive API documentation is available at `http://127.0.0.1:8000/docs`.

### Android

1. Open the `android` directory in Android Studio.
2. Start an Android emulator running API 26 or newer.
3. Run the `app` configuration.

The normal debug build connects to the shared demo backend on Render, so resident, manager, and worker accounts see the same database. To test against a Python server on your computer instead, run `./gradlew :app:assembleDebug -PlocalfixApiBaseUrl=http://10.0.2.2:8000`; that server uses its own database unless you configure it to use Neon. If you build with your own Firebase project, put its `google-services.json` in `android/app/`; Git ignores this file.

## Share the APK with your apartment

One shared backend is needed: the APK does **not** run Python or the database on the phone. After the owner sets it up, everyone else only installs the APK, signs in, and joins with an invite code.

1. Create a **free Neon PostgreSQL** project and keep its direct connection string private.
2. In Firebase Authentication, enable Email/Password, create the first manager account, and copy that user's **UID**. Keep your service-account JSON outside Git.
3. Connect the repo to Render and create a Blueprint from `render.yaml`. Add `DATABASE_URL`, `LOCALFIX_FIREBASE_CREDENTIALS_JSON`, `LOCALFIX_BOOTSTRAP_MANAGER_UID`, your property name, and comma-separated apartment labels as Render environment values. If you fork the project, also change `LOCALFIX_FIREBASE_PROJECT_ID` in `render.yaml` to your Firebase project ID.
4. When `/health/ready` works on Render, put your Firebase `google-services.json` in `android/app/` and build from `android/` with `./gradlew :app:assembleDebug -PlocalfixApiBaseUrl=https://YOUR-SERVICE.onrender.com`. Share the resulting `android/app/build/outputs/apk/debug/app-debug.apk` directly. The URL option makes the target explicit for a shared APK.
5. Sign in as manager, create resident and worker invites, and share those codes with the right people. They do not need Python, Neon, or Render accounts.

The APK needs internet to talk to the shared server. Render's free service sleeps when idle, so its first request may take about a minute. Photos use the database's free storage allowance. Back up data you care about; this is a personal pilot, not a service with uptime guarantees.

LocalFix is for the maintenance team already working in an apartment, not a marketplace for outside service providers. The manager web dashboard and app-store release are outside this personal-project scope.
