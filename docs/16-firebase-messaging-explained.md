# Firebase Messaging (FCM) Explained

This doc explains token flow and how it is used in this app.

## What an FCM token is
A device token identifies the app instance. Firebase uses it to deliver pushes.

## Why it exists
- Allows Firebase to target a device.
- Changes when the app is reinstalled or token is rotated.

## Where token flow is handled
- `app/src/main/java/com/example/engagepulse/notifications/FcmNotificationService.kt`

### Token refresh in this app (real code)
```kotlin
override fun onNewToken(token: String) {
    super.onNewToken(token)
    analytics.logEvent(
        "fcm_token_refreshed",
        Bundle().apply { putString("token", token.take(16)) },
    )
}
```

## Manual token fetch (concept)
If you need to fetch manually, the Firebase API uses:
```
FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val token = task.result
        // use token
    }
}
```
This project relies on `onNewToken` instead of manual fetch.

## When the token changes
- App reinstall
- Data cleared
- Token rotation by Firebase

## Where it is used
Currently, the app only logs the token (truncated) for debugging.
No backend is configured in this repo.

## How it connects to notifications
FCM uses the token to deliver messages. The app shows them in:
- `FcmNotificationService` (`onMessageReceived`).

## How it connects to backend (conceptually)
A backend usually stores the token per user and sends targeted pushes.
This repo does not include a backend.

## How to test token generation
- Install the app on a device/emulator with Google Play Services.
- Watch Logcat for `fcm_token_refreshed`.

## How to debug FCM issues
- Ensure `google-services.json` is present.
- Confirm notification permission (Android 13+).
- Check Logcat from `FcmNotificationService`.

## How to verify in Firebase Console
- Use Firebase Console → Cloud Messaging → send test message to device.
