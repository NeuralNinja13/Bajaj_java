# Bajaj Finserv Health | Qualifier 1 | JAVA

This Spring Boot app follows the exact steps from the assignment PDF:
1. On startup, POST to `/hiring/generateWebhook/JAVA` with your details.
2. Determine your question by the last two digits of `regNo` (odd -> q1.sql, even -> q2.sql).
3. Submit the final SQL to the returned `webhook` URL using the provided JWT in the `Authorization` header.

## Configure
Edit `src/main/resources/application.properties` and set:
```
bfh.name=Your Name
bfh.regNo=REGXXXXX
bfh.email=you@example.com
```
If your last two digits are odd, `sql/q1.sql` is used; if even, edit `sql/q2.sql` accordingly.

## Build & Run
```bash
./mvnw -v   # if you don't have maven wrapper, use: mvn -v
mvn clean package
java -jar target/bajaj-qualifier-java-0.0.1-SNAPSHOT.jar
```

No controllers are exposed; the flow runs on startup via `CommandLineRunner`.

## Notes
- Uses `WebClient`.
- Sends `Authorization: <accessToken>` exactly as provided by the generateWebhook response.
- Final SQL for Q1 is pre-filled as per your earlier solution.
