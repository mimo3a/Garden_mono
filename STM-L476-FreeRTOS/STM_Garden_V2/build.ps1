# Builds the firmware with the ST tools that VS Code installs.
# Usage: ./build.ps1 [-Preset Debug|Release]
#        ./build.ps1 -Test    runs the host tests on this computer, no board needed
param(
    [ValidateSet('Debug', 'Release')][string]$Preset = 'Debug',
    [switch]$Test
)

$bundles = Join-Path $env:LOCALAPPDATA 'stm32cube\bundles'
foreach ($tool in 'gnu-tools-for-stm32\13.3*', 'cmake\4.*', 'ninja\1.*') {
    $bin = Get-Item (Join-Path $bundles "$tool\bin") -ErrorAction SilentlyContinue | Select-Object -Last 1
    if (-not $bin) {
        Write-Host "Not found: $bundles\$tool. Install the STM32Cube extension for VS Code (see BUILD.md)."
        exit 1
    }
    # First in PATH: another arm-none-eabi-gcc on this computer may be too old.
    $env:PATH = "$bin;$env:PATH"
}

if ($Test) {
    Push-Location (Join-Path $PSScriptRoot 'tests')
    try {
        cmake --workflow --preset host
        exit $LASTEXITCODE
    } finally {
        Pop-Location
    }
}

Push-Location $PSScriptRoot
try {
    cmake --preset $Preset
    if ($LASTEXITCODE -eq 0) { cmake --build --preset $Preset }
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
