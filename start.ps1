# =============================================================
#  Vignan Parent Portal Chatbot - Startup Script
#  Run this instead of 'mvn spring-boot:run' every time.
#  It loads runtime variables from .env into the current process
#  after clearing stale WhatsApp overrides.
# =============================================================

$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path $envFile)) {
	Write-Error ".env file not found at $envFile"
	exit 1
}

@(
	"WHATSAPP_ACCESS_TOKEN",
	"WHATSAPP_PHONE_NUMBER_ID",
	"WHATSAPP_GRAPH_API_VERSION",
	"WHATSAPP_VERIFY_TOKEN",
	"MYSQL_URL",
	"MYSQL_USERNAME",
	"MYSQL_PASSWORD",
	"SPRING_DATASOURCE_URL",
	"SPRING_DATASOURCE_USERNAME",
	"SPRING_DATASOURCE_PASSWORD",
	"JWT_SECRET",
	"JWT_EXP_MINUTES",
	"OTP_EXP_MINUTES",
	"APP_SEED_DEMO_DATA",
	"SMS_ENABLED",
	"SMS_TWILIO_ACCOUNT_SID",
	"SMS_TWILIO_AUTH_TOKEN",
	"SMS_FROM_NUMBER",
	"SMS_API_BASE_URL",
	"ACADEMIC_ADMIN_CONTACT",
	"CLASS_ADVISOR_CONTACT",
	"FACULTY_CONTACT",
	"SPRING_APPLICATION_JSON"
) | ForEach-Object {
	if (Test-Path "env:$_") {
		Remove-Item "env:$_"
	}
}

function Get-EnvValueFromFile([string]$filePath, [string]$key) {
	$match = Select-String -Path $filePath -Pattern "^$key=" | Select-Object -First 1
	if ($null -eq $match) {
		return $null
	}
	return ($match.Line -replace "^$key=", "").Trim()
}

$env:WHATSAPP_ACCESS_TOKEN = Get-EnvValueFromFile $envFile "WHATSAPP_ACCESS_TOKEN"
$env:WHATSAPP_PHONE_NUMBER_ID = Get-EnvValueFromFile $envFile "WHATSAPP_PHONE_NUMBER_ID"
$env:WHATSAPP_GRAPH_API_VERSION = Get-EnvValueFromFile $envFile "WHATSAPP_GRAPH_API_VERSION"
$env:WHATSAPP_VERIFY_TOKEN = Get-EnvValueFromFile $envFile "WHATSAPP_VERIFY_TOKEN"
$env:MYSQL_URL = Get-EnvValueFromFile $envFile "MYSQL_URL"
$env:MYSQL_USERNAME = Get-EnvValueFromFile $envFile "MYSQL_USERNAME"
$env:MYSQL_PASSWORD = Get-EnvValueFromFile $envFile "MYSQL_PASSWORD"
$env:JWT_SECRET = Get-EnvValueFromFile $envFile "JWT_SECRET"
$env:JWT_EXP_MINUTES = Get-EnvValueFromFile $envFile "JWT_EXP_MINUTES"
$env:OTP_EXP_MINUTES = Get-EnvValueFromFile $envFile "OTP_EXP_MINUTES"
$env:APP_SEED_DEMO_DATA = Get-EnvValueFromFile $envFile "APP_SEED_DEMO_DATA"
$env:SMS_ENABLED = Get-EnvValueFromFile $envFile "SMS_ENABLED"
$env:SMS_TWILIO_ACCOUNT_SID = Get-EnvValueFromFile $envFile "SMS_TWILIO_ACCOUNT_SID"
$env:SMS_TWILIO_AUTH_TOKEN = Get-EnvValueFromFile $envFile "SMS_TWILIO_AUTH_TOKEN"
$env:SMS_FROM_NUMBER = Get-EnvValueFromFile $envFile "SMS_FROM_NUMBER"
$env:SMS_API_BASE_URL = Get-EnvValueFromFile $envFile "SMS_API_BASE_URL"
$env:ACADEMIC_ADMIN_CONTACT = Get-EnvValueFromFile $envFile "ACADEMIC_ADMIN_CONTACT"
$env:CLASS_ADVISOR_CONTACT = Get-EnvValueFromFile $envFile "CLASS_ADVISOR_CONTACT"
$env:FACULTY_CONTACT = Get-EnvValueFromFile $envFile "FACULTY_CONTACT"

Write-Host ""
Write-Host "======================================"
Write-Host "  Starting Vignan Parent Portal Bot   "
Write-Host "  URL: http://localhost:8080          "
Write-Host "  Health: http://localhost:8080/health"
Write-Host "======================================"
Write-Host ""

& mvn spring-boot:run

