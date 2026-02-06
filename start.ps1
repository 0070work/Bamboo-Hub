# Start backend service in a new window
Start-Process -NoNewWindow -FilePath "cmd.exe" -ArgumentList "/k", "cd", "$PSScriptRoot", "&&", "mvn", "spring-boot:run"

# Wait for 3 seconds to ensure backend service has enough time to start
Start-Sleep -Seconds 3

# Start frontend service in a new window
Start-Process -NoNewWindow -FilePath "cmd.exe" -ArgumentList "/k", "cd", "$PSScriptRoot\frontend", "&&", "npm", "run", "serve"

# Display startup information
Write-Host "Project starting..."
Write-Host "Backend service address: http://localhost:8081"
Write-Host "Frontend service address: http://localhost:3302"
Write-Host "Please wait for services to fully start before accessing"