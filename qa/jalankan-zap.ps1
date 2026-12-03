# Security scan ZAP untuk SIMBG1.
# Contoh lokal : $env:SIMBG_TOKEN="..." ; .\jalankan-zap.ps1
# Contoh AWS   : .\jalankan-zap.ps1 -Target "52.87.56.189:8081"
param(
  [string]$Target = "host.docker.internal:8081",
  [string]$Token = $env:SIMBG_TOKEN
)
if (-not $Token) { Write-Error "Isi dulu: `$env:SIMBG_TOKEN = '<token ADMIN>'"; exit 1 }
$tmp = "zap-run.yaml"   # berisi token, JANGAN dikomit
(Get-Content "zap-simbg1.yaml") -replace '__TARGET__', $Target -replace '__TOKEN__', $Token | Set-Content $tmp
docker run --rm -v "${PWD}:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable zap.sh -cmd -autorun /zap/wrk/$tmp
Remove-Item $tmp -ErrorAction SilentlyContinue
Write-Host "Selesai. Buka zap-simbg1.html"
