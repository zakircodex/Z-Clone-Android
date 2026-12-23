# Release, installation and updates

## Create the signing key (once)

1. In Android Studio, choose **Build > Generate Signed App Bundle or APK**, then **APK** and **Next**.
2. Under **Key store path**, choose **Create new**. Save the file outside the project folder.
3. Choose strong passwords and fill in the certificate name.

Back up the key file and passwords in a safe place. Without them, installed copies cannot be updated. Never commit or share them.

## Build a signed APK

Continue in the same window: choose the **release** variant, then **Create**. The APK is written to `app/release/`.

To build from the command line instead, create `keystore.properties` in the project root. Git ignores it.

```
storeFile=C:/path/to/key.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then run `gradlew assembleRelease`.

## Install

1. Send the APK to a team member through a channel they trust.
2. They open it, and allow that source to install apps when Android asks.
3. If Play Protect blocks it, stop. See [Limitations and privacy](LIMITATIONS_AND_PRIVACY.md).

## Update

1. Raise `versionCode` by one, and `versionName`, in `app/build.gradle.kts`.
2. Add an entry to [Release notes](RELEASE_NOTES.md).
3. Sign with the **same key** and install over the old version. Do not uninstall the work copy first.
