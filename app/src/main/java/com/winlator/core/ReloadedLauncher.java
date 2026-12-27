package com.winlator.core;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;

import com.winlator.MainActivity;
import com.winlator.R;
import com.winlator.XServerDisplayActivity;
import com.winlator.box64.Box64Preset;
import com.winlator.container.AudioDrivers;
import com.winlator.container.Container;
import com.winlator.container.ContainerManager;
import com.winlator.container.DXWrappers;
import com.winlator.container.GraphicsDrivers;
import com.winlator.container.Shortcut;
import com.winlator.win32.MSLink;
import com.winlator.xenvironment.RootFS;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * Auto-provisions a pre-tuned Winlator container for Digimon World: Reloaded
 * and launches Digimon World Reloaded.exe directly when found on device storage.
 */
public abstract class ReloadedLauncher {
    public static final String CONTAINER_NAME = "Digimon World Reloaded";
    public static final String GAME_EXE_NAME = "Digimon World Reloaded.exe";
    public static final String DEFAULT_SCREEN_SIZE = "1280x720";
    public static final String VIRTUAL_GAMEPAD_PROFILE_ID = "3";

    private static final String PREF_GAME_EXE_PATH = "reloaded_exe_path";
    private static final String PREF_GAME_BIN_PATH = "reloaded_bin_path";
    private static boolean autoLaunchAttempted = false;

    public static void onRootFSReady(final MainActivity activity) {
        if (autoLaunchAttempted || activity.isFinishing() || activity.isDestroyed()) return;
        autoLaunchAttempted = true;

        final ContainerManager manager = new ContainerManager(activity);
        Container existing = findReloadedContainer(manager);
        if (existing != null) {
            prepareAndLaunch(activity, existing);
            return;
        }

        activity.preloaderDialog.show(R.string.creating_container);
        JSONObject data = buildDefaultContainerConfig(activity);
        manager.createContainerAsync(data, (container) -> {
            activity.preloaderDialog.closeOnUiThread();
            if (container != null) {
                prepareAndLaunch(activity, container);
            }
        });
    }

    private static String selectGraphicsDriver(Context context) {
        short adrenoId = GPUHelper.getAdrenoModelId(context);
        if (adrenoId >= 800) {
            return GraphicsDrivers.VORTEK + "," + GraphicsDrivers.DEFAULT_OPENGL_DRIVER;
        }
        return GraphicsDrivers.getDefaultDriver(context);
    }

    private static Container findReloadedContainer(ContainerManager manager) {
        for (Container container : manager.getContainers()) {
            if (CONTAINER_NAME.equalsIgnoreCase(container.getName())) return container;
        }
        return null;
    }

    private static JSONObject buildDefaultContainerConfig(Context context) {
        JSONObject data = new JSONObject();
        try {
            data.put("name", CONTAINER_NAME);
            data.put("screenSize", DEFAULT_SCREEN_SIZE);
            data.put("envVars", Container.DEFAULT_ENV_VARS);
            data.put("graphicsDriver", selectGraphicsDriver(context));
            data.put("dxwrapper", DXWrappers.DXVK);
            data.put("audioDriver", AudioDrivers.ALSA);
            data.put("wincomponents", Container.DEFAULT_WINCOMPONENTS);
            data.put("drives", Container.DEFAULT_DRIVES);
            data.put("startupSelection", Container.STARTUP_SELECTION_ESSENTIAL);
            data.put("box64Preset", Box64Preset.INTERMEDIATE);
            data.put("cpuList", Container.getFallbackCPUList());
            data.put("cpuListWoW64", Container.getFallbackCPUList());
        }
        catch (JSONException ignored) {}
        return data;
    }

    private static void prepareAndLaunch(final MainActivity activity, final Container container) {
        Executors.newSingleThreadExecutor().execute(() -> {
            WineUtils.createDosdevicesSymlinks(container, false);

            File exeFile = findGameExe(activity);
            if (exeFile == null) {
                activity.runOnUiThread(() -> {
                    activity.refreshHomeFragment();
                    showMissingGameDialog(activity, container);
                });
                return;
            }

            launchGame(activity, container, exeFile);
        });
    }

    private static void launchGame(final MainActivity activity, final Container container, final File exeFile) {
        PreferenceManager.getDefaultSharedPreferences(activity)
            .edit()
            .putString(PREF_GAME_EXE_PATH, exeFile.getAbsolutePath())
            .apply();

        File binFile = findDiscBin(activity, exeFile.getParentFile());
        if (binFile != null) {
            PreferenceManager.getDefaultSharedPreferences(activity)
                .edit()
                .putString(PREF_GAME_BIN_PATH, binFile.getAbsolutePath())
                .apply();
            ensureDisqueTxt(container, binFile);
        }

        File shortcutFile = ensureShortcut(container, exeFile);
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            activity.refreshHomeFragment();
            Intent intent = new Intent(activity, XServerDisplayActivity.class);
            intent.putExtra("container_id", container.id);
            if (shortcutFile != null && shortcutFile.isFile()) {
                intent.putExtra("shortcut_path", shortcutFile.getPath());
            }
            else {
                intent.putExtra("exec_path", exeFile.getAbsolutePath());
            }
            activity.startActivity(intent);
        });
    }

    private static File findGameExe(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedPath = prefs.getString(PREF_GAME_EXE_PATH, "");
        if (!savedPath.isEmpty()) {
            File savedFile = new File(savedPath);
            if (savedFile.isFile()) return savedFile;
        }

        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File extStorageDir = Environment.getExternalStorageDirectory();

        File[] candidates = new File[]{
            new File(downloadsDir, "Digimon World Reloaded/" + GAME_EXE_NAME),
            new File(downloadsDir, "DigimonWorldReloaded/" + GAME_EXE_NAME),
            new File(extStorageDir, "Digimon World Reloaded/" + GAME_EXE_NAME),
            new File(extStorageDir, "DigimonWorldReloaded/" + GAME_EXE_NAME),
            new File(extStorageDir, "Games/Digimon World Reloaded/" + GAME_EXE_NAME),
            new File(extStorageDir, "Games/DigimonWorldReloaded/" + GAME_EXE_NAME),
            new File(downloadsDir, GAME_EXE_NAME)
        };

        for (File candidate : candidates) {
            if (candidate.isFile()) return candidate;
        }

        File[] downloadChildren = downloadsDir.listFiles();
        if (downloadChildren != null) {
            for (File child : downloadChildren) {
                if (child.isDirectory()) {
                    File exe = new File(child, GAME_EXE_NAME);
                    if (exe.isFile()) return exe;
                }
            }
        }
        return null;
    }

    private static File findDiscBin(Context context, File gameDir) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String savedPath = prefs.getString(PREF_GAME_BIN_PATH, "");
        if (!savedPath.isEmpty()) {
            File savedFile = new File(savedPath);
            if (savedFile.isFile()) return savedFile;
        }

        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File extStorageDir = Environment.getExternalStorageDirectory();

        File[] candidates = new File[]{
            new File(gameDir, "Digimon World (USA).bin"),
            new File(downloadsDir, "Digimon World (USA)/Digimon World (USA).bin"),
            new File(downloadsDir, "DigimonWorld/Digimon World (USA).bin"),
            new File(downloadsDir, "Digimon World (USA).bin"),
            new File(extStorageDir, "Digimon World (USA)/Digimon World (USA).bin")
        };

        for (File candidate : candidates) {
            if (candidate.isFile()) return candidate;
        }

        File binInGameDir = findBinWithCue(gameDir);
        if (binInGameDir != null) return binInGameDir;

        File[] downloadChildren = downloadsDir.listFiles();
        if (downloadChildren != null) {
            for (File child : downloadChildren) {
                if (child.isDirectory()) {
                    File bin = findBinWithCue(child);
                    if (bin != null) return bin;
                }
            }
        }
        return findBinWithCue(downloadsDir);
    }

    private static File findBinWithCue(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;

        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase(Locale.ENGLISH).endsWith(".bin")) {
                String baseName = FileUtils.getBasename(file.getPath());
                if (new File(dir, baseName + ".cue").isFile() || new File(dir, baseName + ".CUE").isFile()) {
                    return file;
                }
            }
        }
        return null;
    }

    private static void ensureDisqueTxt(Container container, File binFile) {
        File appDataDir = new File(container.getRootDir(), ".wine/drive_c/users/" + RootFS.USER + "/AppData/Roaming/Digimon World Reloaded");
        File disqueFile = new File(appDataDir, "disque.txt");

        if (disqueFile.isFile()) {
            String existing = FileUtils.readString(disqueFile).trim();
            if (!existing.isEmpty()) {
                String unixPath = WineUtils.dosToUnixPath(existing, container);
                if (!unixPath.isEmpty() && new File(unixPath).isFile()) return;
            }
        }

        String dosBinPath = WineUtils.unixToDOSPath(binFile.getAbsolutePath(), container);
        if (dosBinPath == null || dosBinPath.isEmpty()) return;

        if (!appDataDir.isDirectory()) appDataDir.mkdirs();
        FileUtils.writeString(disqueFile, dosBinPath);
    }

    private static File ensureShortcut(Container container, File exeFile) {
        File desktopDir = new File(container.getUserDir(), "Desktop");
        if (!desktopDir.isDirectory()) desktopDir.mkdirs();

        String dosExePath = WineUtils.unixToDOSPath(exeFile.getAbsolutePath(), container);
        if (dosExePath == null || dosExePath.isEmpty()) return null;

        File lnkFile = new File(desktopDir, CONTAINER_NAME + ".lnk");
        if (!lnkFile.isFile()) {
            MSLink.LinkInfo linkInfo = new MSLink.LinkInfo();
            linkInfo.targetPath = dosExePath;
            linkInfo.iconLocation = dosExePath;
            linkInfo.showCommand = MSLink.SW_SHOWMAXIMIZED;
            MSLink.createFile(linkInfo, lnkFile);
        }

        File desktopFile = new File(desktopDir, CONTAINER_NAME + ".desktop");
        if (!desktopFile.isFile()) {
            String escapedDosPath = StringUtils.escapeDOSPath(dosExePath);
            String content = "[Desktop Entry]\n"
                + "Name=" + CONTAINER_NAME + "\n"
                + "Exec=env WINEPREFIX=\"/home/" + RootFS.USER + "/.wine\" wine " + escapedDosPath + "\n"
                + "Type=Application\n"
                + "StartupWMClass=" + GAME_EXE_NAME + "\n\n"
                + "[Extra Data]\n"
                + "controlsProfile=" + VIRTUAL_GAMEPAD_PROFILE_ID + "\n"
                + "forceFullscreen=1\n"
                + "box64Preset=" + Box64Preset.INTERMEDIATE + "\n"
                + "execDosPath=" + dosExePath + "\n";
            FileUtils.writeString(desktopFile, content);
        }
        else {
            Shortcut shortcut = new Shortcut(container, desktopFile);
            if (!dosExePath.equals(shortcut.getExtra("execDosPath"))) {
                shortcut.putExtra("execDosPath", dosExePath);
                shortcut.saveData();
            }
        }
        return desktopFile;
    }

    private static void showMissingGameDialog(final MainActivity activity, final Container container) {
        if (activity.isFinishing() || activity.isDestroyed()) return;

        String downloadsPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath();
        String message = "Copie a pasta do jogo do PC para:\n"
            + downloadsPath + "/Digimon World Reloaded/\n\n"
            + "E coloque também o arquivo Digimon World (USA).bin (com o .cue) nessa pasta ou em:\n"
            + downloadsPath + "/Digimon World (USA)/\n\n"
            + "Se já copiou para outro local do celular, clique em \"Selecionar .exe\".";

        new AlertDialog.Builder(activity)
            .setTitle(CONTAINER_NAME)
            .setMessage(message)
            .setPositiveButton("Selecionar .exe", (dialog, which) -> openExePicker(activity, container))
            .setNegativeButton("Abrir Winlator", null)
            .show();
    }

    private static void openExePicker(final MainActivity activity, final Container container) {
        activity.setOpenFileCallback((uri) -> {
            if (uri == null) return;
            String resolved = resolvePathFromUri(uri);
            if (resolved == null || !new File(resolved).isFile()) {
                AppUtils.showToast(activity, "Não foi possível resolver o caminho do arquivo. Coloque a pasta em Download/Digimon World Reloaded.");
                return;
            }
            Executors.newSingleThreadExecutor().execute(() -> launchGame(activity, container, new File(resolved)));
        });

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        activity.startActivityForResult(intent, MainActivity.OPEN_FILE_REQUEST_CODE);
    }

    private static String resolvePathFromUri(Uri uri) {
        String path = FileUtils.getFilePathFromUri(uri);
        if (path != null) return path;

        if ("com.android.providers.downloads.documents".equals(uri.getAuthority())) {
            String docId = DocumentsContract.getDocumentId(uri);
            if (docId != null && docId.startsWith("raw:")) {
                return docId.substring(4);
            }
        }
        return null;
    }
}
