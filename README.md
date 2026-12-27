# NEPTUNE: UPI Payment Reconciliation Platform
Problem ID: HL-T-FIN-36

## Implemented
- Upload bank and merchant CSVs (POST /reconcile)
- Match by UTR: matched, amount mismatch, missing, duplicate

## Tech
Java, Spring Boot. Planned: MySQL

## Run
cd backend
.\mvnw.cmd spring-boot:run

## Test (from the main folder)
curl.exe -F "bank=@bank.csv" -F "merchant=@merchant.csv" http://localhost:8080/reconcile

## AI usage
An AI assistant (Claude) wrote the reconciliation code and guided the setup.

## Team
Manya Tripathi, Md. Aquil Imam, Muskan Kumari, Misha Patle![alt text]