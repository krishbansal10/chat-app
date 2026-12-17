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
- Only one chat room
- No authentication

## Issue 1 - Messages longer than 255 characters failed

![img_1.png](screenshots/img_1.png)

Hibernate maps string to varchar(255) by default, so messages longer than that caused Application Error.

![img_2.png](screenshots/img_2.png)

Changed the type from string to text and altered the table so that messages are now no longer of type varchar(255)

![img_3.png](screenshots/img_3.png)

![img_4.png](screenshots/img_4.png)

## Issue 2 - Concurrency and Thread Safety

2 clients sending a message at the same time caused errors
![img_5.png](screenshots/img_5.png)

Multiple clients sending at the same time made multiple threads write to the same client's StreamObserver at once causing errors.

Used synchronization locks to prevent simultaneous writes to client streams and also added try catch blocks so that one failed connection does not interrupt the service to others.

![img_6.png](screenshots/img_6.png)
![img_7.png](screenshots/img_7.png)