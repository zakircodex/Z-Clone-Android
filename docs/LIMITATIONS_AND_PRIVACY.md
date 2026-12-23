# Limitations and privacy

## Known constraints

- The target is one Work Profile per device, so two environments in total.
- The user must start and approve Work Profile setup.
- The app that creates the profile becomes its administrator (profile owner).
- A device that already has a Work Profile, or is managed by an organization, may refuse setup.
- Removing the Work Profile deletes the apps and data inside it. The app must explain this first.

Behavior on specific devices is **unverified** until it is tested in Phase 3.

## Privacy rules

- Store only Z-Clone's own settings.
- Never collect OTPs, passwords, messages or notification content.
- Never bypass another app's authentication or modify its APK.
- Never silently install or remove apps.
- Request only the permissions a feature needs.
- Use Android Keystore for any sensitive local secret.
