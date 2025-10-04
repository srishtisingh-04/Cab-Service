# Cab Booking System - Service Testing Script
# This script tests all the major services of the Cab Booking System

Write-Host "🚀 Testing Cab Booking System Services" -ForegroundColor Green
Write-Host "=======================================" -ForegroundColor Green

$baseUrl = "http://localhost:8080/api"
$headers = @{
    "Content-Type" = "application/json"
}

# Test 1: Register a Passenger
Write-Host "`n1. Testing Passenger Registration..." -ForegroundColor Yellow
$passengerData = @{
    name = "John Doe"
    email = "john@example.com"
    password = "password123"
    phoneNumber = "+1234567890"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/users/register" -Method POST -Body $passengerData -Headers $headers
    Write-Host "✅ Passenger registered successfully!" -ForegroundColor Green
    Write-Host "   User ID: $($response.user.id)" -ForegroundColor Cyan
    Write-Host "   Token: $($response.token.Substring(0,20))..." -ForegroundColor Cyan
    $passengerId = $response.user.id
    $passengerToken = $response.token
} catch {
    Write-Host "❌ Passenger registration failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 2: Register a Driver
Write-Host "`n2. Testing Driver Registration..." -ForegroundColor Yellow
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
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/register" -Method POST -Body $driverData -Headers $headers
    Write-Host "✅ Driver registered successfully!" -ForegroundColor Green
    Write-Host "   User ID: $($response.user.id)" -ForegroundColor Cyan
    Write-Host "   Token: $($response.token.Substring(0,20))..." -ForegroundColor Cyan
    $driverId = $response.user.id
    $driverToken = $response.token
} catch {
    Write-Host "❌ Driver registration failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 3: Login
Write-Host "`n3. Testing Login..." -ForegroundColor Yellow
$loginData = @{
    email = "john@example.com"
    password = "password123"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -Body $loginData -Headers $headers
    Write-Host "✅ Login successful!" -ForegroundColor Green
    Write-Host "   Token: $($response.token.Substring(0,20))..." -ForegroundColor Cyan
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Update Driver Status (using driver token)
Write-Host "`n4. Testing Driver Status Update..." -ForegroundColor Yellow
$authHeaders = @{
    "Content-Type" = "application/json"
    "Authorization" = "Bearer $driverToken"
}

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/1/status?status=ONLINE" -Method PUT -Headers $authHeaders
    Write-Host "✅ Driver status updated successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Driver status update failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Update Driver Location
Write-Host "`n5. Testing Driver Location Update..." -ForegroundColor Yellow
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

# Test 6: Get Available Drivers
Write-Host "`n6. Testing Get Available Drivers..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/drivers/available" -Method GET
    Write-Host "✅ Available drivers retrieved successfully!" -ForegroundColor Green
    Write-Host "   Number of available drivers: $($response.Count)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Get available drivers failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 7: Request a Ride
Write-Host "`n7. Testing Ride Request..." -ForegroundColor Yellow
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
    Write-Host "   Estimated Fare: $($response.estimatedFare)" -ForegroundColor Cyan
    $rideId = $response.id
} catch {
    Write-Host "❌ Ride request failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 8: Accept Ride
Write-Host "`n8. Testing Ride Acceptance..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/rides/$rideId/accept?driverId=1" -Method PUT -Headers $authHeaders
    Write-Host "✅ Ride accepted successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Ride acceptance failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 9: Start Ride
Write-Host "`n9. Testing Ride Start..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/rides/$rideId/start?driverId=1" -Method PUT -Headers $authHeaders
    Write-Host "✅ Ride started successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Ride start failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 10: Complete Ride
Write-Host "`n10. Testing Ride Completion..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/rides/$rideId/complete?driverId=1&actualFare=150.0" -Method PUT -Headers $authHeaders
    Write-Host "✅ Ride completed successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
    Write-Host "   Actual Fare: $($response.actualFare)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Ride completion failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 11: Create Payment
Write-Host "`n11. Testing Payment Creation..." -ForegroundColor Yellow
$paymentData = @{
    rideId = $rideId
    amount = 150.0
    paymentMethod = "CARD"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri "$baseUrl/payments/create" -Method POST -Body $paymentData -Headers $passengerAuthHeaders
    Write-Host "✅ Payment created successfully!" -ForegroundColor Green
    Write-Host "   Payment ID: $($response.id)" -ForegroundColor Cyan
    Write-Host "   Amount: $($response.amount)" -ForegroundColor Cyan
    $paymentId = $response.id
} catch {
    Write-Host "❌ Payment creation failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 12: Process Payment
Write-Host "`n12. Testing Payment Processing..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/payments/$paymentId/process" -Method PUT -Headers $passengerAuthHeaders
    Write-Host "✅ Payment processed successfully!" -ForegroundColor Green
    Write-Host "   Status: $($response.status)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Payment processing failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 13: Get All Users
Write-Host "`n13. Testing Get All Users..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/users" -Method GET -Headers $passengerAuthHeaders
    Write-Host "✅ Users retrieved successfully!" -ForegroundColor Green
    Write-Host "   Number of users: $($response.Count)" -ForegroundColor Cyan
} catch {
    Write-Host "❌ Get users failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎉 Service Testing Complete!" -ForegroundColor Green
Write-Host "=========================" -ForegroundColor Green
Write-Host "`n📊 H2 Database Console: http://localhost:8080/api/h2-console" -ForegroundColor Cyan
Write-Host "   JDBC URL: jdbc:h2:mem:testdb" -ForegroundColor Cyan
Write-Host "   Username: sa" -ForegroundColor Cyan
Write-Host "   Password: password" -ForegroundColor Cyan
