# Z-Clone-Android

An Android Work Profile assistant built with Kotlin and Jetpack Compose. It helps authorized team members set up and use a second, separate installation of supported apps through Android's official Work Profile.

**Status:** 0.2.0, test version. It passes automated tests on Android emulators. Version 0.1.0 set up a Work Profile on one real phone. Read [the Play Protect limitation](docs/LIMITATIONS_AND_PRIVACY.md) before sharing it.

## What it does

- Check whether a device supports a Work Profile
- Guide the user through Android's official setup flow
- Show which apps are in the Personal and Work profiles, and open them where Android allows it

## What it does not do

- Offer unlimited instances: the target is two environments, Personal and Work
- Use virtualization, or modify or repackage other apps
- Read messages, notifications, OTPs or passwords
- Silently create profiles, or silently install or remove apps

## Technology

Kotlin, Jetpack Compose, Material 3, MVVM with Clean Architecture, Hilt, Room, DataStore, Coroutines and Flow, Gradle Kotlin DSL.

## Documentation

- [Roadmap](docs/ROADMAP.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Limitations and privacy](docs/LIMITATIONS_AND_PRIVACY.md)
- [Testing](docs/TESTING.md)
- [Release, installation and updates](docs/RELEASE.md)
- [Release notes](docs/RELEASE_NOTES.md)
- [Git workflow](docs/GIT_WORKFLOW.md)

## Distribution

Distributed as an APK to authorized team members, not through Google Play.
