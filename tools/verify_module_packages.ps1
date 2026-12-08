param(
    [ValidateSet('shared', 'useraccess', 'maintenance', 'booking', 'lostfound', 'announcements', 'billing', 'all')]
    [string[]]$Module = @('all')
)

$ErrorActionPreference = 'Stop'
$sourceRoot = Join-Path $PSScriptRoot '..\app\src\main\java\com\example\condominium_maintenance_system'
$sourceRoot = [System.IO.Path]::GetFullPath($sourceRoot)
$uiRoot = Join-Path $sourceRoot 'ui'

$expectations = @{
    useraccess = @{
        Dirs = @('activity', 'home', 'menu', 'navigation', 'order')
        Legacy = @('screens\auth', 'screens\account', 'screens\settings', 'settings')
    }
    maintenance = @{
        Dirs = @('home', 'navigation', 'order')
        Legacy = @('screens\requests')
    }
    booking = @{
        Dirs = @('home', 'navigation')
        Legacy = @('screens\booking')
    }
    lostfound = @{
        Dirs = @('home', 'navigation')
        Legacy = @('screens\community')
    }
    announcements = @{
        Dirs = @('home', 'navigation', 'notification')
        Legacy = @('screens\announcements', 'screens\notifications')
    }
    billing = @{
        Dirs = @('home', 'menu', 'navigation', 'order')
        Legacy = @('screens\billing')
    }
}

if ($Module -contains 'all') {
    $Module = @($expectations.Keys)
}

if ($Module -contains 'shared') {
    $sharedChecks = @(
        (Join-Path $sourceRoot 'navigation\AppNavGraph.kt'),
        (Join-Path $sourceRoot 'navigation\AppRoutes.kt'),
        (Join-Path $sourceRoot 'navigation\AppNavigationState.kt'),
        (Join-Path $sourceRoot 'navigation\CondoBottomBar.kt'),
        (Join-Path $sourceRoot 'ui\home\HomeScreen.kt'),
        (Join-Path $sourceRoot 'ui\previews\ScreenPreviews.kt')
    )
    $missingShared = $sharedChecks | Where-Object { -not (Test-Path -LiteralPath $_) }
    if ($missingShared) {
        throw "Shared layout is incomplete:`n$($missingShared -join "`n")"
    }
}

$errors = [System.Collections.Generic.List[string]]::new()
foreach ($name in $Module | Where-Object { $_ -ne 'shared' }) {
    $expectation = $expectations[$name]
    $moduleRoot = Join-Path $uiRoot $name
    foreach ($dir in $expectation.Dirs) {
        $path = Join-Path $moduleRoot $dir
        if (-not (Test-Path -LiteralPath $path -PathType Container)) {
            $errors.Add("Missing module directory: $path")
        }
    }
    foreach ($legacy in $expectation.Legacy) {
        $path = Join-Path $uiRoot $legacy
        if (Test-Path -LiteralPath $path) {
            $legacyFiles = @(Get-ChildItem -LiteralPath $path -Recurse -File -ErrorAction SilentlyContinue)
            if ($legacyFiles.Count -gt 0) {
                $errors.Add("Legacy package still contains files: $path")
            }
        }
    }
}

if ($errors.Count -gt 0) {
    $errors | ForEach-Object { Write-Error $_ }
    exit 1
}

Write-Output "Package layout check passed: $($Module -join ', ')"
