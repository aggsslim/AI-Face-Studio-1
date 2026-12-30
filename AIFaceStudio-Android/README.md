# AI Face Studio — Android starter

This is the first Android project foundation, not a completed face-swap product.

## Included
- Kotlin + Jetpack Compose dark UI
- CameraX live preview
- Front/back camera switch
- Android Photo Picker for a reference image
- Basic device/API information display
- Explicit status that the AI model and system-wide virtual camera are not implemented

## Build
1. Open this folder in Android Studio (JDK 17).
2. Allow Gradle sync and install Android SDK Platform 35.
3. Connect an Android phone and grant camera permission.
4. Run the `app` configuration.

## Important technical limits
CameraX provides camera frames to this app for its own processing and preview. It does not replace the camera source seen by unrelated apps.

Android's `VirtualDeviceManager` is a system-level virtual-device facility and its availability depends on OEM configuration and privileged permissions. It must not be assumed to provide an arbitrary third-party virtual camera on an OPPO phone.

## Next engineering milestones
1. Add face landmark detection (MediaPipe Face Landmarker).
2. Integrate a properly licensed on-device face transformation model.
3. Implement frame conversion, inference, compositing, and performance controls.
4. Test on the exact OPPO model and ColorOS version.
5. Investigate OEM-supported virtual-camera options; keep this separate from the standard app.


## Build APK without Android Studio (GitHub Actions)
1. Create a GitHub repository and upload the contents of this project.
2. Open the repository's **Actions** tab.
3. Select **Build AI Face Studio APK** and click **Run workflow** (or push to `main`/`master`).
4. When the workflow completes, open its run and download the `AI-Face-Studio-debug-apk` artifact.
5. Extract the artifact ZIP and install `app-debug.apk` on the OPPO phone. You may need to allow installation from that browser/file manager.

The workflow builds a debug APK. It does not add AI face replacement or a system-wide virtual camera; those features are not implemented in this starter.
