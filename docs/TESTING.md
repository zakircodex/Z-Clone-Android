# Testing

GitHub Actions runs these checks on every push. See the repository's **Actions** tab.

- **Build:** debug and release builds, Android lint, unit tests
- **Emulators (Android 11, 14 and 16):** a storage test, then `scripts/emulator_work_profile_test.py`

The emulator script goes through Android's real setup screens, checks that the Work Profile exists, asks for an app's Play Store page in it, and opens the personal and work copies separately. It uses a command in place of tapping Install, because Play Store needs a Google account. Android 16 refuses that command, so there the script opens an app that both profiles already have.

## Android 15

On the Android 15 emulator images, Android refuses setup before the user sees its terms. The log says a required Google Play services update failed. The same step works on the Android 16 image, where the update downloads during setup. Android 15 is therefore unverified, and needs a real phone.

## Not covered: check on a real phone

- [ ] Setup on Android 15
- [ ] Play Protect allows installation and setup
- [ ] Installing an app from Play Store in the Work Profile
- [ ] Pausing and resuming the Work Profile
- [ ] Phones from different makers, such as Samsung, Xiaomi, Oppo and Vivo
- [ ] Bengali text and layout on a small screen
