# SOSI - test complet pour la validation (PowerShell)
# Lancer :  powershell -NoProfile -ExecutionPolicy Bypass -File sosi-demo-test.ps1
$gw  = "http://localhost:8087"
$kc  = "http://localhost:8180"
$ok = 0; $ko = 0

function Get-Token($user, $pass) {
  $r = Invoke-RestMethod -Method Post -Uri "$kc/realms/sosi/protocol/openid-connect/token" `
       -ContentType "application/x-www-form-urlencoded" `
       -Body @{grant_type="password"; client_id="api-gateway"; username=$user; password=$pass}
  return $r.access_token
}

function Check($name, $expected, $method, $url, $token, $body) {
  $h = @{}
  if ($token) { $h["Authorization"] = "Bearer $token" }
  $code = 0
  try {
    if ($body) {
      $r = Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -Headers $h -ContentType "application/json" -Body ($body | ConvertTo-Json -Depth 5)
    } else {
      $r = Invoke-WebRequest -UseBasicParsing -Method $method -Uri $url -Headers $h
    }
    $code = [int]$r.StatusCode
  } catch {
    if ($_.Exception.Response) { $code = [int]$_.Exception.Response.StatusCode } else { $code = -1 }
  }
  if ($code -eq $expected) { Write-Host ("[OK]   {0}  -> {1}" -f $name, $code) -ForegroundColor Green; $script:ok++ }
  else { Write-Host ("[ECHEC] {0}  -> {1} (attendu {2})" -f $name, $code, $expected) -ForegroundColor Red; $script:ko++ }
}

Write-Host "`n=== 1. Authentification Keycloak ===" -ForegroundColor Cyan
try {
  $user  = Get-Token "sara" "sara123"
  $admin = Get-Token "admin1" "admin123"
  Write-Host "[OK]   Tokens sara (user) et admin1 (admin) obtenus" -ForegroundColor Green; $ok++
} catch {
  Write-Host "[ECHEC] Keycloak inaccessible : lancer 'docker compose up -d' et attendre 3 minutes" -ForegroundColor Red; exit 1
}

Write-Host "`n=== 2. Securite de la Gateway (401 / 403) ===" -ForegroundColor Cyan
Check "Sans token -> 401"                      401 GET  "$gw/api/cycles?utilisatriceId=1" $null $null
Check "Token bidon -> 401"                     401 GET  "$gw/api/cycles?utilisatriceId=1" "abc.def.ghi" $null
Check "sara (user) ajoute un hopital -> 403"   403 POST "$gw/api/hopitaux" $user @{nom="Test"; ville="Tunis"}
Check "sara (user) statistiques bien-etre -> 403" 403 GET "$gw/api/bien-etre/statistiques" $user $null
Check "admin1 statistiques bien-etre -> 200"   200 GET  "$gw/api/bien-etre/statistiques" $admin $null

Write-Host "`n=== 3. Les 6 services via la Gateway (token user) ===" -ForegroundColor Cyan
Check "Cycle        GET /api/cycles"            200 GET "$gw/api/cycles?utilisatriceId=1" $user $null
Check "Medical      GET /api/hopitaux"          200 GET "$gw/api/hopitaux" $user $null
Check "Traitements  GET /api/traitements"       200 GET "$gw/api/traitements" $user $null
Check "Communaute   GET /api/groups"            200 GET "$gw/api/groups" $user $null
Check "Bien-etre    GET /api/bien-etre/predictions/mes (Symfony)" 200 GET "$gw/api/bien-etre/predictions/mes" $user $null
Check "Aide/Don via Cycle (OpenFeign) GET /api/symptomes/centres" 200 GET "$gw/api/symptomes/centres" $user $null

Write-Host "`n=== 4. Ecriture Symfony par un user (201) ===" -ForegroundColor Cyan
$q = @{gender="FEMME"; age=22}
foreach ($f in "stressExperience","anxietyTension","sleepProblems","restlessness","headaches","irritability","concentrationProblems","sadnessLowMood","healthIssues","lonelinessIsolation","academicOverload","peerCompetition","relationshipStress","workEnvironment","lackRelaxationTime","homeEnvironment","classAttendance","weightChanges") { $q[$f] = 3 }
Check "sara POST questionnaire bien-etre -> 201" 201 POST "$gw/api/bien-etre/questionnaires" $user $q

Write-Host "`n=== 5. Eureka ===" -ForegroundColor Cyan
try {
  $apps = Invoke-RestMethod -Uri "$($gw -replace '8087','8761')/eureka/apps" -Headers @{Accept="application/json"}
  $names = $apps.applications.application | ForEach-Object { $_.name }
  Write-Host ("Services enregistres ({0}) : {1}" -f $names.Count, ($names -join ", "))
  if ($names.Count -ge 8) { Write-Host "[OK]   8 services dans Eureka" -ForegroundColor Green; $ok++ } else { Write-Host "[ECHEC] il en manque" -ForegroundColor Red; $ko++ }
} catch { Write-Host "[ECHEC] Eureka inaccessible" -ForegroundColor Red; $ko++ }

Write-Host "`n=== 6. Documentation (Swagger) ===" -ForegroundColor Cyan
Check "Swagger Gateway (Cycle)"  200 GET "$gw/swagger-ui.html" $null $null
Check "Swagger Community :8089"  200 GET "http://localhost:8089/swagger-ui.html" $null $null
Check "Swagger Traitements :8086" 200 GET "http://localhost:8086/swagger-ui.html" $null $null
Check "Swagger Symfony :8088"    200 GET "http://localhost:8088/docs/index.html" $null $null

Write-Host "`n=== 7. Front ===" -ForegroundColor Cyan
Check "Front http://localhost:4200" 200 GET "http://localhost:4200" $null $null

Write-Host ("`nRESULTAT : {0} OK, {1} echec(s)" -f $ok, $ko) -ForegroundColor Cyan
Write-Host "`nA montrer ensuite a la main (resilience) :"
Write-Host "  docker stop aide-don"
Write-Host "  puis GET /api/symptomes/centres avec le token -> 503 (Cycle gere l'indisponibilite)"
Write-Host "  docker start aide-don"
