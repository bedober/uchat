# UChat Hybrid Android

A Kotlin + Jetpack Compose Android wrapper for the existing UChat website at https://uchat.zite.so.

- Package: `com.siege.uchat`
- Minimum Android: 12 (API 31)
- Website UI and features remain served by the existing UChat platform.
- JavaScript, DOM storage and cookies are enabled for the web application and sign-in flow.
- WebView's local cache is enabled for previously visited resources.
- Main-frame network failures show an offline recovery screen; retry reloads UChat.
- Android Back navigates the WebView history.

## Build

Open this directory in Android Studio with JDK 17 and Android SDK 35, or use the repository GitHub Actions workflow. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Offline behavior

This wrapper enables the WebView's local HTTP cache and DOM storage. It does not claim that live chats, calls, marketplace transactions or wallet operations work without internet. Full offline page availability depends on the website's own service-worker/cache configuration and on which pages/resources have previously been loaded.

## Security

Only HTTPS web content is allowed. File/content access and mixed content are disabled. Authentication, payments and all business rules remain on the existing UChat service; no secrets are embedded in the APK.
