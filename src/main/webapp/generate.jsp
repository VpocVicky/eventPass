<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Pass Generated Successfully</title>
    <!-- Link to Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" xintegrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <!-- Optional: Link for Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">

    <style>
        body {
            background-color: #e9ecef; /* Light gray background */
        }
        .pass-card {
            max-width: 500px;
            margin-top: 50px;
            background-color: #ffffff;
            border: 1px solid #d4edda; /* Green border for success theme */
        }
        .qr-container {
            padding: 15px;
            background-color: #f8f9fa; /* Slightly different background for the QR code area */
            border-radius: 5px;
        }
        .qr-code {
            max-width: 100%;
            height: auto;
            border: 4px solid #28a745; /* Green border around the QR code */
            border-radius: 8px;
        }
    </style>
</head>
<body>
    <div class="container">
        <!-- Success Card -->
        <div class="card pass-card mx-auto shadow-lg">
            <div class="card-header bg-success text-white text-center py-3">
                <i class="bi bi-check-circle-fill me-2 fs-4"></i>
                <h2 class="h4 mb-0">Registration Complete!</h2>
            </div>

            <div class="card-body p-4 text-center">
                <h3 class="card-title text-success mb-4">Pass Generated Successfully</h3>

                <p class="lead">
                    Your Event Pass ID is: <b class="text-primary">${passId}</b>
                </p>

                <!-- QR Code Display Area -->
                <div class="qr-container mb-4">
                    <p class="mb-2 text-muted">Please present this QR Code for verification:</p>
                    <img src="${qrPath}" alt="QR Code" class="qr-code" style="width:300px; height:300px;">
                </div>

                <p class="text-small text-danger">
                    **Do not share this QR code publicly.**
                </p>
            </div>

            <div class="card-footer bg-light d-flex justify-content-center py-3">
                <!-- Navigation Buttons -->
                <a href="index.html" class="btn btn-outline-primary mx-2">
                    <i class="bi bi-person-fill-add me-1"></i> Back to Registration
                </a>
                <a href="verify.html" class="btn btn-outline-info mx-2">
                    <i class="bi bi-qr-code-scan me-1"></i> Go to Verify QR (Admin)
                </a>
            </div>
        </div>
    </div>

    <!-- Link to Bootstrap JS (Optional) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" xintegrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>
</body>
</html>