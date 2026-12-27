# Changes from Winlator

## v11.3-dwr.1 · 2026-12-27 · public beta

Derived from [brunodev85/winlator-app at 94a5a4e](https://github.com/brunodev85/winlator-app/tree/94a5a4ee02a775705d421fa45f05110baf4bcf0d). The following modifications were made for DWR Runner on 2026-12-27.

- MainActivity, RootFSInstaller, ReloadedLauncher, Container, Shortcut and Box64 defaults prepare a dedicated container, locate the user’s local executable and disc, and preserve paths containing spaces.
- XServerDisplayActivity, InputControlsView, GamepadHandler, WinHandler, ExternalController and GamepadState share player 1, route SDL through XInput and restore the overlay after disconnection.
- The new dwstart helper checks XInput readiness every 100 ms for up to eight seconds before starting the game. It preserves shortcut arguments and waits for the game to exit.
- Gradle, manifest, FileUtils, AppUtils, native headers, RuntimePaths and TarCompressorUtils isolate the package as io.dwrplayer. Only bundled runtime extraction relocates fixed-length paths.
- Replaced launcher resources, app labels and documentation. Added build instructions, licensing notices and host checks.

The separate package creates its own container. Existing Winlator saves are not migrated. A player confirmed normal gameplay with a GameSir X5s on a Galaxy S25 Ultra using the development build. The separate-package beta APK has yet to be tested on a phone.
