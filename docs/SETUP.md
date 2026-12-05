# GharSet setup

GharSet has an Android app and a FastAPI backend. The APK talks to a shared backend; it does not run Python or a database on the phone.

## Run the backend locally

Python 3 and a virtual environment are required.

```sh
cd backend
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements-dev.txt
.venv/bin/alembic upgrade head
.venv/bin/uvicorn app.main:app --reload
```

The API runs at `http://127.0.0.1:8000`, with interactive documentation at `/docs`.

## Run the Android app

1. Open `android/` in Android Studio and start an emulator running Android 8.0 (API 26) or newer.
2. Run the `app` configuration. The normal debug build uses the shared demo backend.
3. To use your local backend instead, build from `android/` with:

   ```sh
   ./gradlew :app:assembleDebug -PlocalfixApiBaseUrl=http://10.0.2.2:8000
   ```

The emulator address `10.0.2.2` points to the backend on your computer. A locally run backend uses its own database unless you configure it to use Neon. If you use your own Firebase project, put its `google-services.json` in `android/app/`; Git ignores this file.

## Host a shared pilot

1. Create a Neon PostgreSQL project. Keep its connection string private.
2. Enable Email/Password in Firebase Authentication, create the first manager account, and copy that user's UID. Keep your service-account JSON outside Git.
3. Connect the repository to Render and create a Blueprint from `render.yaml`. Set `DATABASE_URL`, `LOCALFIX_FIREBASE_CREDENTIALS_JSON`, `LOCALFIX_BOOTSTRAP_MANAGER_UID`, the property name, and apartment labels. If you fork the project, change `LOCALFIX_FIREBASE_PROJECT_ID` in `render.yaml` to your Firebase project ID.
4. When `/health/ready` works on Render, add your Firebase `google-services.json` to `android/app/` and build from `android/` with:

   ```sh
   ./gradlew :app:assembleDebug -PlocalfixApiBaseUrl=https://YOUR-SERVICE.onrender.com
   ```

5. Share `android/app/build/outputs/apk/debug/app-debug.apk`, then sign in as manager and create resident and worker invites. Other people only need the APK and their invite codes; they do not need Python, Neon, or Render accounts.

Render's free service can sleep when idle, so the first request may take a minute. The pilot depends on internet access and the free backend's availability. Photos use the database's storage allowance; back up data you care about.
