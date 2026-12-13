# Time Capsule Messages

Write a message, pick an unlock date and time, and the message cannot be read until then.

- Java 17+, Spring Boot 4.2.0, Maven
- Thymeleaf pages styled by one plain CSS file (no JavaScript, no transitions or animations)
- MySQL 8 through Spring Data JPA (Java Persistence API)
- Passwords stored as BCrypt hashes
- Login state kept in `HttpSession`; `AuthInterceptor` blocks `/dashboard` and `/capsule/**` for visitors who are not signed in

## Files

| File | Purpose |
|---|---|
| `schema.sql` | Creates the database and the `users` and `capsules` tables |
| `application.properties` | Database username and password |
| `model/User.java`, `model/Capsule.java` | One class per table |
| `repository/UserRepository.java`, `repository/CapsuleRepository.java` | Database queries |
| `web/AuthController.java` | Home, sign up, sign in, sign out |
| `web/CapsuleController.java` | Dashboard, create capsule, view capsule |
| `web/AuthInterceptor.java` | Redirects to `/signin` when nobody is signed in |
| `config/WebConfig.java` | Lists the pages the interceptor protects |
| `templates/*.html` | The five pages |
| `static/css/style.css` | Colours, fonts and layout for all five pages |
| `static/fonts/` | The two typefaces (Fraunces, Plus Jakarta Sans) with their open-font licences; bundled so the pages need no internet |

## Prerequisites

- JDK (Java Development Kit) 17 or newer: `java -version`
- Maven: `mvn -version`
- MySQL 8 running on `localhost:3306`

No MySQL installed but Docker Desktop is? Start one with:

```
docker run --name timecapsule-mysql -e MYSQL_ROOT_PASSWORD=your_password -p 3306:3306 -d mysql:8
```

## Run

All commands from the project folder (the one containing `pom.xml`).

1. Create the database and tables:

   ```
   mysql -u root -p -e "source schema.sql"
   ```

   Docker variant:

   ```
   docker cp schema.sql timecapsule-mysql:/schema.sql
   docker exec timecapsule-mysql mysql -uroot -pyour_password -e "source /schema.sql"
   ```

2. Open `src/main/resources/application.properties` and replace `CHANGE_ME` with your MySQL password.

3. Start the app:

   ```
   mvn spring-boot:run
   ```

4. Open http://localhost:8080

No Maven on PATH: open the folder in IntelliJ IDEA (it bundles Maven) and run `TimeCapsuleApplication`.

## Pages

| Page | What it does |
|---|---|
| `/` | Goes to `/dashboard` if signed in, else `/signin` |
| `/signup` | Saves a new row in `users`; rejects empty fields and an email that already exists |
| `/signin` | Checks email and password against `users`; stores the user id in the session |
| `/dashboard` | Lists the signed-in user's capsules as Locked and Unlocked |
| `/capsule/new` | Title, message, unlock date and time (must be in the future) |
| `/capsule/{id}` | Shows the message only to its owner and only after the unlock time; 404 for anyone else's capsule |
| `/signout` | Ends the session |

## Checklist to test it

1. Sign up, then in MySQL run `SELECT id, email, password_hash FROM timecapsule.users;`
   Expected: one row; `password_hash` starts with `$2a$` and is not the password you typed.
2. Sign in with a wrong password. Expected: "Invalid email or password".
   Sign in with the right password. Expected: the dashboard opens.
3. Sign out, then open `http://localhost:8080/dashboard`. Expected: you are sent to `/signin`.
4. Create a capsule that unlocks 2 minutes from now. Expected: it is listed under Locked.
   Click it. Expected: "This capsule is locked until ..." and the message is not on the page (check View Page Source).
5. After the unlock time, reload the dashboard. Expected: the capsule is under Unlocked and opens with its message.
6. Note the capsule address (for example `/capsule/1`). Sign out, sign up as a second user, open that address.
   Expected: a 404 error page, and the second user's dashboard is empty.

## Common errors

- `Access denied for user 'root'@'localhost'`: wrong username or password in `application.properties`.
- `Public Key Retrieval is not allowed`: change the URL to `jdbc:mysql://localhost:3306/timecapsule?allowPublicKeyRetrieval=true`.
- `Unknown database 'timecapsule'`: step 1 was skipped.
- `Port 8080 was already in use`: change `server.port` in `application.properties`.

## Left out to keep the code simple

- CSRF (Cross-Site Request Forgery) protection and a new session id at sign-in
- Server-side length checks (only the HTML `maxlength` limits apply)
- Edit/delete, email delivery, attachments
- Unlock times use the server's clock
