// Wine may publish player 1 after the game's one-time SDL enumeration.
// Stay in the game's working directory and let Wine finish creating the pad.
// Standalone Win64 / no CRT. See build.ps1 for the two import libraries.
typedef unsigned int DWORD;
typedef unsigned short WCHAR;
typedef void* HANDLE;
typedef struct {
    DWORD size;
    WCHAR *reserved, *desktop, *title;
    DWORD x, y, width, height, cols, rows, fill, flags;
    unsigned short show, reservedSize;
    void *reservedData;
    HANDLE in, out, err;
} StartupInfo;
typedef struct { HANDLE process, thread; DWORD pid, tid; } ProcessInfo;
typedef struct { DWORD packet; unsigned short buttons; unsigned char lt, rt; short lx, ly, rx, ry; } State;
#define IMPORT __declspec(dllimport)
IMPORT DWORD XInputGetState(DWORD, State*);
IMPORT void Sleep(DWORD);
IMPORT WCHAR* GetCommandLineW(void);
IMPORT int CreateProcessW(const WCHAR*, WCHAR*, void*, void*, int, DWORD, void*, const WCHAR*, StartupInfo*, ProcessInfo*);
IMPORT DWORD WaitForSingleObject(HANDLE, DWORD);
IMPORT int GetExitCodeProcess(HANDLE, DWORD*);
IMPORT int CloseHandle(HANDLE);
IMPORT DWORD GetLastError(void);
IMPORT void ExitProcess(DWORD);
static WCHAR command[32768] = L"\"Digimon World Reloaded.exe\"";
static StartupInfo startup;
static ProcessInfo child;

void entry(void) {
    State state;
    for (int n = 0; n < 80; ++n) {
        if (XInputGetState(0, &state) == 0) break;
        Sleep(100);
    }

    // Preserve the shortcut's arguments verbatim, excluding this launcher's name.
    const WCHAR *args = GetCommandLineW();
    int quoted = 0;
    while (*args) {
        if (*args == '"') quoted = !quoted;
        else if (!quoted && (*args == ' ' || *args == '\t')) break;
        ++args;
    }
    unsigned int i = 0;
    while (command[i]) ++i;
    while (*args && i < 32767) command[i++] = *args++;
    command[i] = 0;
    startup.size = sizeof(startup);
    if (!CreateProcessW(L".\\Digimon World Reloaded.exe", command, 0, 0, 0, 0, 0, 0, &startup, &child)) {
        ExitProcess(GetLastError());
        return;
    }
    CloseHandle(child.thread);
    WaitForSingleObject(child.process, 0xffffffffu);
    DWORD result = 0;
    GetExitCodeProcess(child.process, &result);
    CloseHandle(child.process);
    ExitProcess(result);
}
