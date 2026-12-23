# Z-Clone-Android

An Android Work Profile assistant built with Kotlin and Jetpack Compose. It helps authorized team members set up and use a second, separate installation of supported apps through Android's official Work Profile.

**Status:** Phase 2 (project initialization). The app shows one basic screen; Work Profile features are not added yet.

## What it aims to do

- Check whether a device supports a Work Profile
- Guide the user through Android's official setup flow
- Show which apps are in the Personal and Work profiles, and open them where Android allows it

## What it does not do

- Offer unlimited instances: the target is two environments, Personal and Work
- Use virtualization, or modify or repackage other apps
- Read messages, notifications, OTPs or passwords
- Silently create profiles, or silently install or remove apps

## Planned technology

Kotlin, Jetpack Compose, Material 3, MVVM with Clean Architecture, Hilt, Room, DataStore, Coroutines and Flow, Gradle Kotlin DSL.

## Documentation

- [Roadmap](docs/ROADMAP.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Limitations and privacy](docs/LIMITATIONS_AND_PRIVACY.md)
- [Git workflow](docs/GIT_WORKFLOW.md)

## Distribution

Distributed as an APK to authorized team members, not through Google Play.
