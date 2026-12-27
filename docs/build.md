# Building DWR Runner

The release was built with JDK 21, the included Gradle 8.14.5 wrapper, Android SDK 35, Build Tools 35.0.1, NDK 24.0.8215888 and CMake 3.22.1. The app targets ARM64. Set JAVA_HOME and ANDROID_HOME, or configure the SDK path in an untracked local.properties file.

## Windows PowerShell

```powershell
git clone https://github.com/Lucasavelar90/winlator-dwr-android.git
Set-Location winlator-dwr-android
git checkout v11.3-dwr.1
.\app\src\dwstart\build.ps1 -Sdk $env:ANDROID_HOME
.\gradlew.bat :app:assembleRelease
```

The PowerShell step rebuilds the bundled Win64 helper from [dwstart.c](../app/src/dwstart/dwstart.c) using the Android NDK's Clang and LLD. It imports kernel32 and XInput from Wine and has no game dependency. Its compiled copy is committed so a normal Android build can also use it directly. For a debug build use `:app:assembleDebug`.

The unsigned release APK is in `app/build/outputs/apk/release/`. Use Android Studio or the SDK's zipalign and apksigner with your own key. Never commit signing keys, passwords or local SDK configuration. Android requires the same signing key for updates. A self-signed build cannot update a differently signed release in place.

## Host checks

From the repository root after a release build, with JDK tools on PATH, run these checks in PowerShell.

```powershell
$classes = "app/build/intermediates/javac/release/compileReleaseJavaWithJavac/classes"
java -ea -cp $classes tests/VerifyGamepad.java
javac -d build/checks app/src/main/java/com/winlator/core/RuntimePaths.java tests/VerifyPaths.java
java -cp build/checks com.winlator.core.VerifyPaths
```

The package name and embedded runtime paths must be changed together. The bundled runtimes contain fixed-length absolute paths. The app substitutes the same number of ASCII bytes during extraction of the built-in runtime archives. User-selected archives bypass this step. Keep the Java namespace intact for JNI.

## Device checks

Use a clean install, confirm the file layout and try a cold start at least twice. Test touch Start during the intro, D-pad and shoulder buttons in settings, controller attach/detach, a held button across disconnection, diagonal movement, and save/load in a disposable test slot. Do not run a second Winlator session concurrently.
