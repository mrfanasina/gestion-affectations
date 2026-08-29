# ============================================================
# run.ps1 — Lance le backend Spring Boot puis le client JavaFX
# Usage (dans PowerShell) : .\run.ps1
# ============================================================

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $ScriptDir "backend"
$ClientDir  = Join-Path $ScriptDir "client-javafx"
$BackendUrl = "http://localhost:8080/api/employes"
$BackendLog = Join-Path $ScriptDir "backend.log"
$MaxTries = 60

function Cleanup {
    param([System.Diagnostics.Process]$Proc)
    if ($Proc -and -not $Proc.HasExited) {
        Write-Host ""
        Write-Host -ForegroundColor Yellow "Arret du backend (PID $($Proc.Id))..."
        Stop-Process -Id $Proc.Id -ErrorAction SilentlyContinue
        try { Wait-Process -Id $Proc.Id -Timeout 5 -ErrorAction SilentlyContinue } catch {}
    }
}

try {
    Write-Host ""
    Write-Host -ForegroundColor Green "[1/3] Demarrage du backend Spring Boot..."
    Write-Host -ForegroundColor Gray "    Logs dans : $BackendLog"

    if (Test-Path $BackendLog) { Remove-Item $BackendLog -Force }

    $BackendProc = Start-Process -FilePath "mvn.cmd" `
        -ArgumentList "spring-boot:run" `
        -WorkingDirectory $BackendDir `
        -RedirectStandardOutput $BackendLog `
        -RedirectStandardError $BackendLog `
        -NoNewWindow -PassThru

    Write-Host -ForegroundColor Green "[2/3] Attente que l'API soit disponible sur $BackendUrl ..."

    $Ready = $false
    for ($i = 0; $i -lt $MaxTries; $i++) {
        if ($BackendProc.HasExited) {
            Write-Host -ForegroundColor Red "Le backend s'est arrete de facon inattendue. Voir backend.log :"
            Get-Content $BackendLog -Tail 40
            exit 1
        }
        try {
            $resp = Invoke-WebRequest -Uri $BackendUrl -UseBasicParsing -TimeoutSec 2 -ErrorAction Stop
            if ($resp.StatusCode -eq 200) { $Ready = $true; break }
        } catch {}
        Start-Sleep -Seconds 2
    }

    if (-not $Ready) {
        Write-Host -ForegroundColor Red "Timeout : le backend n'a pas repondu apres $($MaxTries*2)s. Voir backend.log :"
        Get-Content $BackendLog -Tail 40
        Cleanup $BackendProc
        exit 1
    }
    Write-Host -ForegroundColor Green "Backend pret (PID $($BackendProc.Id))."

    Write-Host -ForegroundColor Green "[3/3] Lancement du client JavaFX (mvn javafx:run)..."
    Write-Host ""

    Set-Location $ClientDir
    & mvn.cmd javafx:run

    Write-Host ""
    Write-Host -ForegroundColor Yellow "Client ferme. Extinction du backend..."
} finally {
    Cleanup $BackendProc
}
