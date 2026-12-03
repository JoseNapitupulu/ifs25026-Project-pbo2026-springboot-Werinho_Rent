# Aktifkan aturan keamanan Git untuk proyek ini.
# Jalankan sekali setelah clone:  .\scripts\setup-git.ps1
$ErrorActionPreference = "Stop"

if (-not (Test-Path -LiteralPath ".git")) {
    git init -b main
}

# Hook disimpan di repo (.githooks) agar ikut ter-version dan dipakai semua kontributor.
git config core.hooksPath .githooks

# Pastikan file sensitif benar-benar diabaikan.
$ignored = git check-ignore .env 2>$null
if ($ignored) {
    Write-Host "OK: .env di-ignore."
} else {
    Write-Warning ".env TIDAK di-ignore. Periksa .gitignore!"
}

Write-Host "OK: pre-commit hook aktif (core.hooksPath = .githooks)."
Write-Host "Hook akan memblokir commit berisi .env, kunci privat, dump DB, dan pola token."