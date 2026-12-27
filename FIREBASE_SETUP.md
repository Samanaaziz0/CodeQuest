# Firebase setup

CodeQuest compiles and runs **without** Firebase (you get a local "guest" mode). Authentication,
Google Sign-In, leaderboards and profile-photo upload need the steps below.

| Feature | Needs |
|---|---|
| Email/password sign-up, sign-in, reset, verification | `google-services.json` + Email/Password provider |
| Continue with Google | the above + Google provider + Web client ID in `strings.xml` + SHA-1 registered |
| Global / weekly leaderboard | Firestore + `firestore.rules` |
| Profile photo upload (backup copy) | Firebase Storage + `storage.rules` |
| Local lessons, quizzes, XP, streaks, achievements, playground, reminders | nothing (works offline) |

## 1. Create the project
1. Open <https://console.firebase.google.com> -> **Add project**.
2. **Add app -> Android**. Package name: `com.codequest.app`.
3. Add your debug **SHA-1** (needed for Google Sign-In):
   `./gradlew signingReport` (or Android Studio -> Gradle -> app -> Tasks -> android -> signingReport).
4. Download **google-services.json** and place it at `app/google-services.json`.
   (It is git-ignored. Do not commit it. Never add service-account JSON files to this project.)

## 2. Authentication
Console -> Build -> Authentication -> Sign-in method: enable **Email/Password** and **Google**.

For Google Sign-In the app uses Credential Manager and needs the OAuth **Web client ID**:
Console -> Authentication -> Sign-in method -> Google -> *Web SDK configuration* -> copy **Web client ID**,
then edit `app/src/main/res/values/strings.xml`:
```xml
<string name="codequest_web_client_id" translatable="false">1234567890-abc.apps.googleusercontent.com</string>
```
Rebuild. Until you do this the Google button shows a configuration message instead of failing silently.

## 3. Firestore
Console -> Build -> Firestore Database -> Create database, then paste `firestore.rules` from the project root
into the Rules tab and **Publish**.

Data structure written by the app:
```
users/{uid}                      displayName, xp, level, currentStreak, longestStreak, updatedAt
weeks/{mondayISO}/entries/{uid}  displayName, xp (XP earned that week), updatedAt
```
Both queries are single-field `orderBy("xp")`, so **no composite index is needed**.

### Security-rules limits (read this)
The rules guarantee: only signed-in users read; a user can only write **their own** document; XP can never decrease
and cannot jump by more than 1000 per write. Because XP is computed on the device, a determined user with a
modified app could still inflate **their own** score. For a competitive production leaderboard, compute XP in a
Cloud Function / trusted backend and make the client documents read-only.

## 4. Storage (optional)
Console -> Build -> Storage -> Get started, then paste `storage.rules`. Photos are stored at `avatars/{uid}.jpg`.
The app keeps the photo locally and uploads a backup copy; it does not download it on other devices yet.

## 5. Run
Sync Gradle, run on a device/emulator **with Google Play services**.
