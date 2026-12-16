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

## Issue 1 - Message longer than 255 characters

![img_1.png](screenshots/img_1.png)

in the schema, the data type is varchar 255, changed it to text 
![img_2.png](screenshots/img_2.png)
![img_3.png](screenshots/img_3.png)

It works now,
![img_4.png](screenshots/img_4.png)

## Issue 2 - Concurrency and Thread Safety

2 clients sending a message at the same time caused errors
![img_5.png](screenshots/img_5.png)

Multiple clients sending at the same time made multiple threads write to the same client's StreamObserver at once causing errors.

Used synchronization locks to prevent simultaneous writes to client streams and also added try catch blocks so that one failed connection does not interrupt others.

![img_6.png](screenshots/img_6.png)
![img_7.png](screenshots/img_7.png)