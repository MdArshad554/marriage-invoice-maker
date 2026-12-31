# MD Scan & Print — Android starter

Open this folder in Android Studio, allow Gradle sync, install Android SDK API 35, then run on an Android phone.

Features:
- Launches the phone camera to capture a document photo.
- Shows a preview.
- Creates a one-page PDF.
- Opens Android's system print screen so the user can select an available printer.

Printer availability depends on Android's installed print service/plugin and printer compatibility.

Limitations: the camera intent currently returns a small preview thumbnail, not a full-resolution scan. Automatic edge detection, perspective correction, multi-page scanning, gallery import and a production-ready PDF save/share flow are not included yet. This is starter source code, not a built or tested APK.
