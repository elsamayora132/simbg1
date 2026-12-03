# Load test + stress test SIMBG1 dengan JMeter.
# Token dan API key dibaca dari environment, tidak ditulis di file:
#   $env:SIMBG_TOKEN = "<token ADMIN>" ; $env:SIMBG_API_KEY = "<API_KEY SIMBG1>"
# Lokal : .\jalankan-tes.ps1
# AWS   : .\jalankan-tes.ps1 -Hostname 52.87.56.189   (beri tahu kelompok dulu, jangan saat demo)
# Parameter dikirim lewat file run.properties (bukan argumen -J) supaya aman dari masalah kutipan PowerShell.
# run.properties berisi token, dihapus otomatis di akhir dan JANGAN dikomit.
param(
  [string]$Hostname = "localhost",
  [int]$Port = 8081,
  [string]$Token = $env:SIMBG_TOKEN,
  [string]$ApiKey = $env:SIMBG_API_KEY,
  [int[]]$StressThreads = @(50, 100, 150)
)
if (-not (Get-Command jmeter -ErrorAction SilentlyContinue)) { Write-Error "jmeter tidak ada di PATH"; exit 1 }
if (-not $Token) { Write-Error "Isi `$env:SIMBG_TOKEN"; exit 1 }
if (-not (Test-Path "simbg1-load-stress.jmx")) { Write-Error "simbg1-load-stress.jmx tidak ada di folder ini. Jalankan dari folder qa/"; exit 1 }

$stamp = Get-Date -Format "yyyyMMdd-HHmmss"
$out = "hasil\$stamp"
New-Item -ItemType Directory -Path $out | Out-Null
$props = "run.properties"

function Jalankan([string]$nama, [int]$jumlahUser, [int]$durasi) {
  Write-Host "=== $nama : $jumlahUser user, $durasi detik ===" -ForegroundColor Cyan
  @(
    "host=$Hostname", "port=$Port", "token=$Token", "apikey=$ApiKey",
    "threads=$jumlahUser", "ramp=10", "duration=$durasi"
  ) | Set-Content -Path $props -Encoding ASCII

  jmeter -n -t simbg1-load-stress.jmx -q $props -l "$out\$nama.jtl" -e -o "$out\laporan-$nama"

  # Pemeriksaan: pastikan benar-benar ada request yang terkirim
  $baris = @(Import-Csv "$out\$nama.jtl" -ErrorAction SilentlyContinue)
  $gagal = @($baris | Where-Object { $_.success -eq 'false' }).Count
  if ($baris.Count -eq 0) {
    Write-Warning "$nama : 0 request terkirim. Hasil tidak valid, cek jmeter.log."
  } else {
    Write-Host ("{0} : {1} request, {2} gagal" -f $nama, $baris.Count, $gagal) -ForegroundColor Green
  }
}

try {
  Jalankan "load-20" 20 60
  foreach ($t in $StressThreads) { Jalankan "stress-$t" $t 60 }
} finally {
  Remove-Item $props -ErrorAction SilentlyContinue
}
Write-Host "Selesai. Buka $out\laporan-*\index.html" -ForegroundColor Green