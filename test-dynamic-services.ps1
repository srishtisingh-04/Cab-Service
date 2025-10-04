# Test Cab Booking System Services
Write-Host "🚀 Testing Cab Booking System with Dynamic Configuration" -ForegroundColor Green
Write-Host "=====================================================" -ForegroundColor Green

$baseUrl = "http://localhost:8081/api"

# Test 1: Check if application is running
Write-Host "`n1. Checking application status..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/users" -Method GET -ErrorAction Stop
    Write-Host "✅ Application is running!" -ForegroundColor Green
    Write-Host "   Status Code: $($response.StatusCode)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Application not responding: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 2: Register a Passenger
Write-Host "`n2. Testing Passenger Registration..." -ForegroundColor Yellow
$passengerData = @{
    name = "John Doe"
    email = "john@example.com"
    password = "password123"
    phoneNumber = "+1234567890"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/users/register" -Method POST -Body $passengerData -ContentType "application/json"
    Write-Host "✅ Passenger registered successfully!" -ForegroundColor Green
    Write-Host "   User ID: $($response.user.id)" -ForegroundColor Cyan
    Write-Host "   Name: $($response.user.name)" -ForegroundColor Cyan
    Write-Host "   Email: $($response.user.email)" -ForegroundColor Cyan
    Write-Host "   Token: $($response.token.Substring(0,20))..." -ForegroundColor Cyan
    $passengerId = $response.user.id
    $passengerToken = $response.token
} catch {
    Write-Host "❌ Passenger registration failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "   Response: $responseBody" -ForegroundColor Red
    }
}

# Test 3: Register a Driver
Write-Host "`n3. Testing Driver Registration..." -ForegroundColor Yellow
$driverData = @{
    name = "Jane Smith"
    email = "jane@example.com"
    password = "password123"
    phoneNumber = "+1234567891"
    licenseNumber = "DL123456789"
    vehicleNumber = "ABC123"
    vehicleModel = "Toyota Camry"
    vehicleColor = "White"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/register" -Method POST -Body $driverData -ContentType "application/json"
    Write-Host "✅ Driver registered successfully!" -ForegroundColor Green
    Write-Host "   User ID: $($response.user.id)" -ForegroundColor Cyan
    Write-Host "   Name: $($response.user.name)" -ForegroundColor Cyan
    Write-Host "   License: DL123456789" -ForegroundColor Cyan
    Write-Host "   Vehicle: ABC123" -ForegroundColor Cyan
    $driverId = $response.user.id
    $driverToken = $response.token
} catch {
    Write-Host "❌ Driver registration failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Login
Write-Host "`n4. Testing Login..." -ForegroundColor Yellow
$loginData = @{
    email = "john@example.com"
    password = "password123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -Body $loginData -ContentType "application/json"
    Write-Host "✅ Login successful!" -ForegroundColor Green
    Write-Host "   User: $($response.user.name)" -ForegroundColor Cyan
    Write-Host "   Role: $($response.user.role)" -ForegroundColor Cyan
    Write-Host "   Token: $($response.token.Substring(0,20))..." -ForegroundColor Cyan
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Update Driver Status
Write-Host "`n5. Testing Driver Status Update..." -ForegroundColor Yellow
$authHeaders = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $driverToken"
}

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/1/status?status=ONLINE" -Method PUT -Headers $authHeaders
    Write-Host "✅ Driver status updated successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
    Write-Host "   Available: $($response.isAvailable)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Driver status update failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: Update Driver Location
Write-Host "`n6. Testing Driver Location Update..." -ForegroundColor Yellow
$locationData = @{
    latitude = 28.6139
    longitude = 77.2090
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/1/location" -Method PUT -Body $locationData -Headers $authHeaders
    Write-Host "✅ Driver location updated successfully!" -ForegroundColor Green
    Write-Host "   Latitude: $($response.currentLatitude)" -ForegroundColor Cyan
    Write-Host "   Longitude: $($response.currentLongitude)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Driver location update failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 7: Get Available Drivers
Write-Host "`n7. Testing Get Available Drivers..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/available" -Method GET
    Write-Host "✅ Available drivers retrieved successfully!" -ForegroundColor Green
    Write-Host "   Number of available drivers: $($response.Count)" -ForegroundColor Cyan
    if ($response.Count -gt 0) {
        Write-Host "   First driver: $($response[0].name) - $($response[0].vehicleNumber)" -ForegroundColor Cyan
    }
} catch {
    Write-Host "❌ Get available drivers failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 8: Request a Ride
Write-Host "`n8. Testing Ride Request..." -ForegroundColor Yellow
$rideData = @{
    pickupLatitude = 28.6139
    pickupLongitude = 77.2090
    destinationLatitude = 28.5355
    destinationLongitude = 77.3910
    pickupAddress = "Connaught Place, New Delhi"
    destinationAddress = "India Gate, New Delhi"
} | ConvertTo-Json

$passengerAuthHeaders = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $passengerToken"
}

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/rides/request?passengerId=$passengerId" -Method POST -Body $rideData -Headers $passengerAuthHeaders
    Write-Host "✅ Ride requested successfully!" -ForegroundColor Green
    Write-Host "   Ride ID: $($response.id)" -ForegroundColor Cyan
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
    Write-Host "   Estimated Fare: ₹$($response.estimatedFare)" -ForegroundColor Cyan
    Write-Host "   From: $($response.pickupAddress)" -ForegroundColor Cyan
    Write-Host "   To: $($response.destinationAddress)" -ForegroundColor Cyan
    $rideId = $response.id
} catch {
    Write-Host "❌ Ride request failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎉 Service Testing Complete!" -ForegroundColor Green
Write-Host "=========================" -ForegroundColor Green
Write-Host "`n📊 H2 Database Console: http://localhost:8081/api/h2-console" -ForegroundColor Cyan
Write-Host "   JDBC URL: jdbc:h2:mem:cabbooking" -ForegroundColor Cyan
Write-Host "   Username: admin" -ForegroundColor Cyan
Write-Host "   Password: secret123" -ForegroundColor Cyan
Write-Host "`n🔧 Dynamic Configuration Used:" -ForegroundColor Cyan
Write-Host "   Server Port: 8081 (from SERVER_PORT env var)" -ForegroundColor Cyan
Write-Host "   Database: H2 In-Memory (from DB_URL env var)" -ForegroundColor Cyan
Write-Host "   Database User: admin (from DB_USERNAME env var)" -ForegroundColor Cyan
Write-Host "   JWT Secret: Custom (from JWT_SECRET env var)" -ForegroundColor Cyan
