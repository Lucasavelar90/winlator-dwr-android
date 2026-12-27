<img src="docs/icon.png" width="104" align="right" alt="An orange hatchling in a digital egg">

# DWR Runner

Run the Windows edition of **Digimon World: Reloaded** on ARM64 Android using a dedicated [Winlator](https://github.com/brunodev85/winlator-app) container. Touch controls and an Android gamepad share player 1.

**[Download the beta APK](https://github.com/Lucasavelar90/winlator-dwr-android/releases/tag/v11.3-dwr.1)** · [Português do Brasil](docs/pt-BR.md) · [Build from source](docs/build.md) · [Changes](CHANGES.md)

This independent community project is unaffiliated with Digibaguette, Bandai Namco and the Winlator team. The APK contains the runner only. You need the Windows mod and your own original US PlayStation disc. Please do not post game files, disc images or saves in issues.

## Setup

1. Get the Windows installer from [Digibaguette’s Reloaded Discord](https://discord.com/invite/Cqv5Z89wbR) and install the mod on your PC. See the [developer announcement](https://www.youtube.com/watch?v=sQS3P-NjXw8).
2. Copy your installed game folder to your phone. Keep its subfolders and supporting files together. Place the BIN and CUE made from your own US disc alongside the executable. The expected layout in internal storage is shown below.
3. Install the ARM64 APK from Releases. Open **DWR Runner** and grant storage access so Winlator can read the files. First launch prepares Wine and a 1280 × 720 container. Allow time for the game to load.
4. If asked for an executable, select `Digimon World Reloaded.exe`. Press **Start** when the intro is playing.

```text
Download/
└── Digimon World Reloaded/
    ├── Digimon World Reloaded.exe
    ├── Digimon World Reloaded.pck
    ├── Digimon World (USA).bin
    ├── Digimon World (USA).cue
    └── … remaining files from your installation
```

**Only use trusted files.** The runner can automatically start a matching executable in Downloads or a supported game folder. Windows programs running inside Wine can access shared storage exposed by the container. Keep unrelated disc images out of the game folder.

## Controls and saves

- Use the left stick or D-pad to move. A confirms, B cancels, Y opens the menu and Start pauses or skips the intro.
- A physical gamepad recognized by Android hides the overlay on input. Touch the screen or disconnect the controller to bring it back. Both sources use one XInput device.
- Saves live inside this app’s Wine container under `%APPDATA%\Digimon World Reloaded\saves`. The package `io.dwrplayer` has separate data from `com.winlator`. No automatic save migration. Back up your saves before clearing data or uninstalling either app.
- If input stops working, check Android controller recognition, close other Winlator sessions and restart the runner. If startup fails, check the file layout, storage permission and Vulkan support.

## Compatibility

The reference configuration used a Galaxy S25 Ultra (Adreno 830), Reloaded 1.4.8 and Winlator 11.3. The development build passed on-device menu and intro tests with touch and an emulated USB gamepad. The separate-package beta passed build and host-side checks. **Device testing of this beta and physical controller coverage are pending.** Different GPUs and Android versions may behave differently.

For a bug report, include the device model, Android version, GPU, game version, controller mode and steps to reproduce. Remove personal paths and identifiers from logs.

## Credits and licensing

Based on [BrunoSX’s Winlator app](https://github.com/brunodev85/winlator-app/tree/94a5a4ee02a775705d421fa45f05110baf4bcf0d). Winlator and the fork changes are covered by [GNU LGPL 2.1](LICENSE). [Upstream credits](docs/upstream.md) include Wine, Box64, Mesa, DXVK, VKD3D and other components, which retain their own licenses. See [distribution notes](docs/components.md).

Digimon World: Reloaded is a fan project by Digibaguette. Digimon and its marks belong to their respective owners. The new launcher illustration was generated for this fork. No art was extracted from the game.
