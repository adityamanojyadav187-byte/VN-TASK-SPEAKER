# VN Task Speaker — Android Studio project

This is the Android Studio source project (not a prebuilt APK).

## Build on Windows
1. Install Android Studio.
2. Extract this ZIP to a folder such as `C:\\VN_Task_Speaker`.
3. In Android Studio choose **Open** and select the `VN_Task_Speaker` folder.
4. Allow the initial Gradle and Android SDK downloads; wait for Gradle Sync.
5. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Android Studio normally creates `app\\build\\outputs\\apk\\debug\\app-debug.apk`.

## App features included
- Add tasks by typing.
- Voice entry through Android's speech-recognition service (not Google Assistant or Google Calendar).
- Simple natural date/time parsing for common phrases such as `today at 9:30 PM`, `tomorrow 8 AM`, `aaj 9:30 pm`, and `kal 8 am`.
- Local task storage, reminder notifications, 5-minute repeat scheduling, and an **I HAVE STARTED** action.
- Reschedule future alarms after device reboot.
- Dark navy and teal interface.

## Phone setup
Allow notifications and exact alarms when prompted. Keep the phone powered on. Battery restrictions imposed by some phone makers can delay background reminders.

## Important
This project has not been compiled or tested on a physical phone in this chat. The parser handles common English/Hinglish time phrases, not every possible sentence; check the displayed date/time before relying on a reminder. Android's speech recognition requires a compatible recognition service on the device and may require internet.
