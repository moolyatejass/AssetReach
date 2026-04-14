---
description: Launch Android emulator and install current APK
---

1. List available emulators:
```powershell
emulator -list-avds
```
2. Start the preferred emulator (if not already running):
```powershell
# This command runs in the background
Start-Process "emulator" -ArgumentList "-avd $($ARGUMENTS ? $ARGUMENTS : 'Pixel_5_API_34')" -WindowStyle Hidden
```
3. Wait for device to be online:
```powershell
adb wait-for-device
```
4. Install the debug APK:
```powershell
$Apk = (Get-ChildItem -Path "app/build/outputs/apk/debug" -Filter "*.apk" -Recurse)[0].FullName
adb install -r $Apk
```
5. Launch the main activity.
