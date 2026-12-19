# HangOwler NativeBeta 2.0

- Ship the native Android app through the verified in-app Orion updater.
- Keep HangOwler App Lock independent of the phone screen lock, with six-digit PIN and password setup, confirmation, and unlock options.
- Keep screen-off relocking enabled independently of the Android device lock.
- Include the Device section for reviewing active sessions and signing out other devices.
- Provide Wi-Fi-only and Wi-Fi + mobile data download choices in Update Center.
- Verify the signed APK package, version, SHA-256 digest, and signing certificate before Android installation.
- Keep the existing NativeBeta application identity and signing certificate for in-place upgrades.

The native App Lock setup and unlock surfaces follow the selected HangOwler light/dark palette. Update Center and the in-app install prompt share the saved download-network preference. This release is built and published only after Android compilation, unit tests, and signing-certificate verification succeed.
