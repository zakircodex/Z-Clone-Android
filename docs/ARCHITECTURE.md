# Architecture (planned)

This describes the intended structure. Code is added from Phase 2.

| Area | Responsibility |
| --- | --- |
| `app` | Application entry point, navigation, dependency wiring |
| `core` | Shared code: `common`, `database`, `security`, `ui` |
| `domain` | Models, repository interfaces and use cases |
| `data` | Local storage and repository implementations |
| `feature` | Screens: `dashboard`, `appselection`, `workprofile`, `appmanagement`, `settings`, `help` |
| `device` | Android system integration: `compatibility`, `profile`, `apps`, `admin` |

## Rules

- UI does not call Android system APIs directly; it goes through use cases.
- `domain` does not depend on UI or storage code.
- `DevicePolicyManager`, `LauncherApps`, `UserManager` and `PackageManager` are used only in `device`.
