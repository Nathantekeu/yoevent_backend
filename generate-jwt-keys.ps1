# Generates RSA-2048 key pair for JWT signing (RS256) on Windows.
# Prerequisites: Java 11+ on PATH (uses keytool + Java to extract keys),
#                OR use Git Bash / WSL and run generate-jwt-keys.sh instead.
#
# Recommended approach (Git Bash or WSL):
#   bash generate-jwt-keys.sh >> .env
#
# If you must run on PowerShell without openssl, install it via:
#   winget install ShiningLight.OpenSSL.Light
# then run this script.

$ErrorActionPreference = "Stop"

$tmpPrivate = "$env:TEMP\yoevent_private.pem"
$tmpPkcs8   = "$env:TEMP\yoevent_pkcs8.pem"
$tmpPublic  = "$env:TEMP\yoevent_public.pem"

try {
    & openssl genrsa -out $tmpPrivate 2048 2>$null
    & openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt -in $tmpPrivate -out $tmpPkcs8
    & openssl rsa -in $tmpPrivate -pubout -out $tmpPublic 2>$null

    $privateKey = (Get-Content $tmpPkcs8 | Where-Object { $_ -notmatch "BEGIN|END" }) -join ""
    $publicKey  = (Get-Content $tmpPublic | Where-Object { $_ -notmatch "BEGIN|END" }) -join ""

    $line1 = "JWT_PRIVATE_KEY=$privateKey"
    $line2 = "JWT_PUBLIC_KEY=$publicKey"

    Add-Content -Path ".env" -Value $line1 -Encoding utf8
    Add-Content -Path ".env" -Value $line2 -Encoding utf8

    Write-Host "Keys generated and appended to .env"
} finally {
    Remove-Item -Force -ErrorAction SilentlyContinue $tmpPrivate, $tmpPkcs8, $tmpPublic
}
