---
description: Build Android Debug APK using Gradle
---

1. Ensure you are in the project root.
2. Run the Gradle build command:
```powershell
./gradlew assembleDebug
```
3. Locate the output APK:
```powershell
Get-ChildItem -Path "app/build/outputs/apk/debug" -Filter "*.apk" -Recurse
```
4. Notify the user of the build status and APK location.
