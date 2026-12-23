# Architecture

One Gradle module, `app`, split into packages under `com.zclone.android`:

| Package | Responsibility |
| --- | --- |
| `core` | Database, theme and shared UI components |
| `domain` | Models, repository interfaces and use cases |
| `data` | Repository implementations and dependency wiring |
| `device` | Android system calls: `admin`, `profile`, `apps` |
| `feature` | One package per screen, each with its view model |

Screens read state from view models, which use `domain`. `DevicePolicyManager`, `LauncherApps`, `UserManager` and `PackageManager` are used only in `device`.

## How the two copies work together

1. The personal copy starts Android's own setup flow (`ACTION_PROVISION_MANAGED_PROFILE`).
2. Android creates the Work Profile, installs Z-Clone in it and makes that copy the profile's administrator.
3. The work copy names and enables the profile, and allows one request from the personal side: `ADD_TO_WORK`.
4. `ADD_TO_WORK` carries a package name. The work copy opens that app's Play Store page; the user installs it.
5. The personal copy lists and opens apps in both profiles through `LauncherApps`.

If another app manages the Work Profile, steps 1 to 4 do not apply. Z-Clone still lists and opens apps, and can open Play Store's first page.
