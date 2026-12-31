# SOSI - donnees de demonstration (PowerShell)
# Local :  powershell -NoProfile -ExecutionPolicy Bypass -File sosi-seed-data.ps1
# AWS   :  ... -File sosi-seed-data.ps1 -Ip 13.50.250.245
param([string]$Ip = "localhost")
$gw = "http://${Ip}:4200/gateway"; $kc = "http://${Ip}:4200/auth"

function Tok($u,$p){ (Invoke-RestMethod -Method Post -Uri "$kc/realms/sosi/protocol/openid-connect/token" -ContentType "application/x-www-form-urlencoded" -Body @{grant_type="password";client_id="api-gateway";username=$u;password=$p}).access_token }
function Api($m,$path,$tok,$body){
  $h=@{Authorization="Bearer $tok"}
  if($body){ Invoke-RestMethod -Method $m -Uri "$gw$path" -Headers $h -ContentType "application/json" -Body ($body|ConvertTo-Json -Depth 5) }
  else { Invoke-RestMethod -Method $m -Uri "$gw$path" -Headers $h }
}
$sara = Tok "sara" "sara123"; $admin = Tok "admin1" "admin123"

Write-Host "Communaute : groupe, publication, commentaire, reaction, membre" -ForegroundColor Cyan
$g = Api Post "/api/groups" $admin @{nom="Groupe de soutien etudiant"; description="Echanges et entraide entre etudiantes"}
$p = Api Post "/api/posts" $admin @{groupeId=$g.id; auteurId="sara"; titre="Gerer le stress des examens"; contenu="Comment faites-vous pour rester calmes avant les examens ?"}
Api Post "/api/posts/$($p.id)/comments" $admin @{publicationId=$p.id; auteurId="admin1"; contenu="Courage, une pause chaque heure aide beaucoup."} | Out-Null
Api Post "/api/posts/$($p.id)/reactions" $admin @{publicationId=$p.id; utilisateurId="admin1"; type="soutien"} | Out-Null
Api Post "/api/groups/$($g.id)/join?utilisateurId=sara" $admin $null | Out-Null
Write-Host "  OK groupe $($g.id)" -ForegroundColor Green

Write-Host "Medical : hopitaux" -ForegroundColor Cyan
Api Post "/api/hopitaux" $admin @{nom="Hopital Charles Nicolle"; adresse="Boulevard 9 Avril, Tunis"; tel="71 578 000"; serviceUrgenceDispo=$true} | Out-Null
Api Post "/api/hopitaux" $admin @{nom="Clinique El Manar"; adresse="Rue Ibn Sina, Ariana"; tel="71 885 000"; serviceUrgenceDispo=$false} | Out-Null
Write-Host "  OK 2 hopitaux" -ForegroundColor Green

Write-Host "Bien-etre : questionnaire de sara" -ForegroundColor Cyan
$q=@{gender="FEMME"; age=22}
foreach($f in "stressExperience","anxietyTension","sleepProblems","restlessness","headaches","irritability","concentrationProblems","sadnessLowMood","healthIssues","lonelinessIsolation","academicOverload","peerCompetition","relationshipStress","workEnvironment","lackRelaxationTime","homeEnvironment","classAttendance","weightChanges"){ $q[$f]=4 }
$r = Api Post "/api/bien-etre/questionnaires" $sara $q
Write-Host "  OK prediction creee" -ForegroundColor Green
Write-Host "`nTermine. Dans le front, connecte-toi avec sara / sara123 pour voir les donnees Bien-etre (elles appartiennent a sara)." -ForegroundColor Cyan
