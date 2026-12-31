# MD Scan & Print — Android app source

## Features in this version
- Google ML Kit document scanner UI.
- Automatic document capture and edge detection.
- Crop, rotate, reorder, image filters and clean-up tools provided by the scanner.
- Import images from the gallery.
- Multi-page scan (up to the configured page limit).
- Generate a PDF, save it to a location selected by the user, or send it to Android's system print screen.
- First scanned page preview.

## Build
1. Open the `MDScanPrintAndroid` folder in Android Studio.
2. Allow Gradle sync and install Android SDK API 35.
3. Run on an Android phone with Google Play services.
4. On first scan, Google Play services may download the scanner module before it opens.
5. In Android Studio, use **Build > Build Bundle(s) / APK(s) > Build APK(s)** to create a debug APK.

## Printer compatibility
The app sends the generated PDF to Android's print framework. The printer must be supported by a print service/plugin installed on the phone and be connected as required by its manufacturer. The app cannot guarantee every printer model works without testing that model.

## Notes
- Scanning is provided by Google's on-device ML Kit document scanner; no camera permission is requested by this app.
- This repository contains Android source code, not a prebuilt or device-tested APK.
- The app needs a phone with compatible Google Play services for the scanner feature.
