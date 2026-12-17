# Portal Open Settings (`dev.portal.opensettings`)

Tiny helper APK for a Meta Portal / Portal+ stuck in the **OOBE** (Setup Wizard that never finishes
because the Meta device identity / "ProxyUser" creation fails when the signed GUID cannot be
generated). It exists to break the catch-22: *you cannot enable ADB until you leave the OOBE, and
you cannot leave the OOBE without ADB.*

## What it does

Launches the Portal Settings app directly on its **Debug** tab:

```java
Intent i = new Intent("com.facebook.aloha.system.settings.DEBUG_TAB");
i.setClassName("com.facebook.alohaapps.settings",
               "com.facebook.aloha.system.settings.SettingsActivity");
i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
startActivity(i);
```

Verified on a Portal+ (`aloha`, Android 9):

* `com.facebook.aloha.system.settings.SettingsActivity` is **exported=true** with no permission;
* launched **without** an action it finishes itself
  (`aloha.SettingsActivity: Handled intent action - finishing Activity`);
* launched with `com.facebook.aloha.system.settings.DEBUG_TAB` it opens the **Depurar** tab, which
  contains *"Abrir configuración de depuración de legado"* and *"Launch Android Settings"* (from
  there reach ADB Enabled / developer options).
* Chrome cannot launch it by itself: the firmware has **no `BROWSABLE` intent filter** on any
  app, and the debug activity is not exported. An installed app (`startActivity`) can.

## Usage (the OOBE catch-22 workaround)

1. In the stuck Portal's browser (full Chrome reached from the OOBE Terms SSL dialog), download
   `opensettings.apk` from this repo.
2. Open the download → Android asks to allow installing unknown apps → allow for Chrome → install.
3. Open the app → Portal **Ajustes → Depurar** tab.
4. Enable ADB (through *Abrir configuración de depuración de legado* / *Launch Android Settings*
   → developer options → USB debugging; or the Portal's own *ADB Enabled* switch if present).
5. Connect USB, `adb devices`, accept the key.

Then skip the OOBE (works with zero Meta accounts):

```sh
adb shell settings put global device_provisioned 1
adb shell settings put secure user_setup_complete 1
adb shell pm disable-user --user 0 com.facebook.alohaapps.devicesetup
adb shell pm disable-user --user 0 com.facebook.alohaapps.superframe
adb install immortal.apk     # e.g. com.immortal.launcher.fork
adb shell cmd package set-home-activity com.immortal.launcher.fork/.HomeActivity
adb reboot
```

## Build

```sh
./scripts/build.sh     # aapt2 + d8 + zipalign + apksigner (debug keystore)
```

## License

MIT
