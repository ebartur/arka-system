param(
    [string]$Realm = 'arka',
    [string]$ClientId = 'arka-test-client',
    [string]$Username = 'tester',
    [string]$Password = 'Test12345*',
    [switch]$AccessTokenOnly
)

$ErrorActionPreference = 'Stop'

$tokenUrl = "http://localhost:8086/realms/$Realm/protocol/openid-connect/token"
$body = @{
    client_id  = $ClientId
    grant_type = 'password'
    username   = $Username
    password   = $Password
}

$response = Invoke-RestMethod -Method Post -Uri $tokenUrl -ContentType 'application/x-www-form-urlencoded' -Body $body

if ($AccessTokenOnly) {
    $response.access_token
}
else {
    $response | ConvertTo-Json -Depth 6
}
