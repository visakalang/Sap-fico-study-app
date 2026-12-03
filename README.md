# SAP FICO Learning Academy (Android)
Native Android shell (Java) with an offline course UI. No third-party libraries. Needs Android 10 or newer.

## Get the APK - option A: GitHub (no software to install)
1. Create a free account at github.com and a new repository (private is fine).
2. Unzip this project and upload everything inside the SapFicoAcademy folder, keeping the folders.
   The hidden folder .github must be included. If it is missing, choose "Add file > Create new file",
   name it .github/workflows/build.yml and paste the contents of that file.
3. Open the Actions tab, choose "Build APK" and wait for a green tick (Run workflow if it has not started).
4. Open the run and download "sap-fico-apk". Unzip it to get app-debug.apk.
5. Copy it to your phone, open it, and allow "Install unknown apps" when asked.

## Option B: Android Studio
Open the folder, let it sync, then Build > Build APK(s). The APK is in app/build/outputs/apk/debug/.

## After installing
More > Study reminders: set times, switch on, Save, allow notifications, then send a test.
If reminders are late or missing, set the app's battery use to Unrestricted.
Uninstalling erases progress. A debug APK built on a different machine may require uninstalling first.

## Editing the course
Change content/*.txt then run: python3 tools/build_content.py (needs reportlab).

## Limits
Not connected to SAP. Independent study material, not affiliated with SAP SE.
Beginner-level concise course: add SAP Help Portal reading and hands-on system practice.
Verify transaction codes and Fiori app names against your SAP release.
