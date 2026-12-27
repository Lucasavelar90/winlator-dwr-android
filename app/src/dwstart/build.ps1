param([Parameter(Mandatory=$true)][string]$Sdk)
$ErrorActionPreference = "Stop"
$bin = Join-Path $Sdk "ndk\24.0.8215888\toolchains\llvm\prebuilt\windows-x86_64\bin"
$buildDir = Join-Path $PSScriptRoot "..\..\build\dwstart"
New-Item -ItemType Directory -Force $buildDir | Out-Null
Push-Location $buildDir
try {
    $imports = @{
        kernel32 = @("Sleep","GetCommandLineW","CreateProcessW","WaitForSingleObject","GetExitCodeProcess","CloseHandle","GetLastError","ExitProcess")
        xinput1_4 = @("XInputGetState")
    }
    foreach ($module in $imports.Keys) {
        @("LIBRARY $module.dll","EXPORTS") + $imports[$module] | Set-Content "$module.def" -Encoding ascii
        & "$bin\ld.lld.exe" -flavor link /dll /noentry "/def:$module.def" /machine:x64 "/implib:$module.lib" "/out:$module.dll"
        if ($LASTEXITCODE) { throw "Failed to make imports for $module" }
    }
    & "$bin\clang.exe" --target=x86_64-pc-windows-msvc -ffreestanding -Wall -Werror -Os -c "$PSScriptRoot\dwstart.c" -o dwstart.obj
    if ($LASTEXITCODE) { throw "Failed to compile dwstart" }
    & "$bin\ld.lld.exe" -flavor link /entry:entry /nodefaultlib /subsystem:windows /machine:x64 /timestamp:0 /out:dwstart.exe dwstart.obj kernel32.lib xinput1_4.lib
    if ($LASTEXITCODE) { throw "Failed to link dwstart" }
    & "$bin\llvm-objdump.exe" -p dwstart.exe | Select-String "DLL Name|XInputGetState|CreateProcessW"
    Copy-Item dwstart.exe "$PSScriptRoot\..\main\assets\dwstart.exe"
} finally {
    Pop-Location
}
