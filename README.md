<picture>
  <source media="(prefers-color-scheme: dark)" srcset="android/app/src/main/res/drawable-night-nodpi/gharset_wordmark.png">
  <img src="android/app/src/main/res/drawable-nodpi/gharset_wordmark.png" alt="GharSet" width="250">
</picture>

**Home repairs, handled.** GharSet brings residents, property managers, and maintenance workers into one shared apartment repair workflow.

[Download the Android APK](releases/GharSet-v0.1.2-debug.apk) · [Watch the three flows](#watch-the-walkthroughs) · [Set up the project](docs/SETUP.md)

> [!IMPORTANT]
> **The first load may be slow.** The demo backend runs on Render's free service and can sleep when idle. Give it a minute to wake up if sign-in or requests take longer than usual.

## Why I built it

In my apartment, a repair could start in a chat, continue over a phone call, and end without anyone knowing who was handling it. I wanted a simple way for the people already living and working in the building to report a problem and follow it through. I couldn't find an app that fit this local workflow, so I built GharSet.

## One request, three workspaces

One request moves through three workspaces: a resident reports it, a manager assigns it, and a worker records the repair. The resident can then review the result.

| Resident | Manager | Worker |
| :---: | :---: | :---: |
| <img src="assets/readme/resident-home.jpeg" width="220" alt="Resident home with a report button and active repair" /> | <img src="assets/readme/manager-queue.jpeg" width="220" alt="Manager property queue with requests needing assignment" /> | <img src="assets/readme/worker-jobs.jpeg" width="220" alt="Worker job list with repair status" /> |
| Report an issue and track its status. | Prioritize requests and assign the right worker. | View assigned jobs and submit completion details. |

## Watch the walkthroughs

Play each workspace flow here on GitHub.

| Resident · 64s | Manager · 34s | Worker · 60s |
| :---: | :---: | :---: |
| [▶ Play resident flow](https://github.com/user-attachments/assets/f9480d6a-53fb-4850-b0ee-c1c1c46c8744) | [▶ Play manager flow](https://github.com/user-attachments/assets/8a7ee675-f87b-4268-bd7a-98548ff844e6) | [▶ Play worker flow](https://github.com/user-attachments/assets/2f65dd46-f9bb-45de-bdf7-586f65ab570b) |

<details>
<summary><strong>More screens: welcome, requests, profile, and dark mode</strong></summary>
<br />

| Splash | Sign in | Create an account |
| :---: | :---: | :---: |
| <img src="assets/readme/splash.jpeg" width="190" alt="GharSet splash screen" /> | <img src="assets/readme/sign-in.jpeg" width="190" alt="GharSet sign-in screen" /> | <img src="assets/readme/create-account.jpeg" width="190" alt="Account creation with an apartment invite code" /> |

| My requests | Profile | Dark mode |
| :---: | :---: | :---: |
| <img src="assets/readme/resident-requests.jpeg" width="190" alt="Resident request tracking screen" /> | <img src="assets/readme/resident-profile.jpeg" width="190" alt="Resident profile and apartment details" /> | <img src="assets/readme/dark-mode.jpeg" width="190" alt="GharSet sign-in screen in dark mode" /> |

</details>

## What it does

- **Residents** report issues with an optional photo, choose urgency and access time, and track repairs through completion. Drafts and failed submissions stay on the phone until they can be sent.
- **Managers** see the property's queue, invite residents and workers, set priorities, and assign jobs.
- **Workers** see their assignments, record progress, and submit repair notes and evidence. Residents can confirm the fix or request more work.

## Try it

The [v0.1.2 APK](releases/GharSet-v0.1.2-debug.apk) installs on Android 8.0 or newer. It is a debug-signed pilot build connected to the shared demo backend. A manager invite code is needed to create a resident account. The app needs internet access; it does not run the server on your phone.

## Built with

- **Android:** Kotlin, Jetpack Compose, Room, Firebase Authentication
- **Backend:** FastAPI, PostgreSQL on Neon, Render

To run your own backend or build the Android app, see the [setup guide](docs/SETUP.md). This is a personal apartment pilot, shared as an APK rather than through an app store.
