# Chat App

A group chat built with Kotlin, Spring Boot, gRPC and Postgres.

## Modules
- `proto`: the gRPC contract
- `server`: Spring Boot gRPC server, saves messages to Postgres
- `client`: command-line client

## Run
Needs Java 21 and Docker.

1. Start Postgres (first time only):
   `docker run --name chat-db -e POSTGRES_PASSWORD=pass -e POSTGRES_DB=chat -p 5432:5432 -d postgres:16`
2. Start the server:
   `.\gradlew :server:bootRun`
3. Build the client:
   `.\gradlew :client:installDist`
4. Run it in two terminals, with different names:
   `.\client\build\install\client\bin\client.bat alice`

## Known limitations
- Concurrent sends to one stream are not synchronized
- One failed send can interrupt a broadcast
- Little input validation
- Single server instance, no authentication, one chat room