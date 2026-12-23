# Testing

GitHub Actions runs these checks on every push. See the repository's **Actions** tab.

- **Build:** debug and release builds, Android lint, unit tests
- **Emulators:** a storage test, then `scripts/emulator_work_profile_test.py`

The emulator script goes through Android's real setup screens, checks that the Work Profile exists, asks for an app's Play Store page in it, and opens the personal and work copies separately. It uses a command in place of tapping Install, because Play Store needs a Google account.

## Not covered: check on a real phone

- [ ] Play Protect allows installation and setup
- [ ] Installing an app from Play Store in the Work Profile
- [ ] Pausing and resuming the Work Profile
- [ ] Phones from different makers, such as Samsung, Xiaomi, Oppo and Vivo
- [ ] Bengali text and layout on a small screen
