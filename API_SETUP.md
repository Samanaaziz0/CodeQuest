# Code-execution API (Judge0) setup

The Practice tab sends your code over HTTPS to a **Judge0** server (`POST /submissions?wait=true`) with Retrofit/OkHttp/Gson.
Code is never executed on the phone. All settings live in `ApiConfig.java` and are injected as `BuildConfig` fields from
`local.properties`, so no key is committed.

## Option A - public Judge0 CE (no key)
Default: `JUDGE0_BASE_URL=https://ce.judge0.com/`. Public instances are rate limited and their availability is outside
this project's control. If it is unreachable the app shows **"Offline practice mode - code was NOT executed"**.

## Option B - RapidAPI-hosted Judge0
Add to `local.properties` (see `local.properties.example`):
```
JUDGE0_BASE_URL=https://judge0-ce.p.rapidapi.com/
JUDGE0_API_KEY=<your RapidAPI key>
JUDGE0_KEY_HEADER=X-RapidAPI-Key
JUDGE0_HOST_HEADER=X-RapidAPI-Host
JUDGE0_HOST=judge0-ce.p.rapidapi.com
```

## Option C - self-hosted Judge0 (recommended)
Run Judge0 yourself and set `JUDGE0_BASE_URL` to it. If you protect it with an auth token, set
`JUDGE0_KEY_HEADER=X-Auth-Token`, `JUDGE0_API_KEY=<token>` and leave `JUDGE0_HOST` empty.

## Production note: keys inside an APK are NOT secret
Anything in `BuildConfig` can be extracted from the APK. For a released app, put a small backend proxy in front of Judge0
(the proxy holds the key, authenticates Firebase users, rate-limits) and point `JUDGE0_BASE_URL` at the proxy with no key.

## Language IDs used
Python 71, Java 62 (class must be `Main`), C++ 54, JavaScript 63 - edit in `models/Languages.java` if your Judge0 differs.
