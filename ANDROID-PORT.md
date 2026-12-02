# Zeer osu! Android — initial port

This branch adds a native Android companion app to the existing Titanic! Hook repository.

## What this first APK does
- Stores an HTTPS server address locally.
- Checks whether the configured server responds to an HTTPS request.
- Offers to launch a supported osu! Android client if one is already installed.
- Builds a debug APK with GitHub Actions.

## Important compatibility boundary
The original Titanic! Hook is a Windows executable built around Windows Forms, .NET Framework, Harmony, reflection and process injection. This Android app does **not** port those Windows-specific internals and does not redirect the game's network traffic. Android applications are sandboxed, so reproducing that behavior requires a separate Android-compatible integration and a compatible game client/server protocol.

## Build
Run the **Build Zeer osu Android APK** workflow from the Actions tab. The resulting debug APK is uploaded as the `zeer-osu-android-debug` artifact.
