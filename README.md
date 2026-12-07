# Faculty Portal

A web app for a college department. Staff apply for leave, colleagues agree to cover their classes, and the head of department approves. Teaching staff also pick the subjects they'd like to teach next term.

![Leave approvals](docs/screenshots/hod-leave.png)

## What it does

- **Leave:** apply for casual, half-day, sick, duty, privilege or maternity leave. The portal checks your balance and gives the days back if a request is cancelled or rejected.
- **Class cover:** list the classes you'll miss and who you'd like to take each one. Each colleague accepts or declines. If someone declines, you can ask someone else.
- **Approvals:** the head of department sees a request once every class is covered, then approves or rejects it.
- **Subject preferences:** the coordinator opens the odd or even term, chooses which subjects are offered, and prints who picked what.
- **Staff:** the head of department adds colleagues and resets a forgotten password with a one-time password.

| Who | Can do |
| --- | --- |
| Faculty | Leave, class cover, subject preferences |
| Non-teaching staff | Leave, including privilege leave |
| Coordinator | Everything faculty can, plus running subject preferences |
| Head of department | Everything faculty can, plus approvals, leave history, staff and the year-end reset |

## Screenshots

| | |
| --- | --- |
| ![Home](docs/screenshots/home.png) | ![Apply for leave](docs/screenshots/apply.png) |
| ![Subject preferences](docs/screenshots/subjects.png) | ![Who picked what, in dark mode](docs/screenshots/coordinator-report-dark.png) |

It works on a phone too, and follows the device's light or dark setting.

<img src="docs/screenshots/mobile-leave.png" alt="My leave on a phone" width="300">

## Run it

You need **Java 21**, **Maven 3.9** and **MySQL 8** or **MariaDB 10.6+** (XAMPP's MariaDB works).

1. Create a database and a user for the portal:

   ```sql
   CREATE DATABASE faculty_portal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'faculty_portal'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT SELECT, INSERT, UPDATE, DELETE ON faculty_portal.* TO 'faculty_portal'@'localhost';
   ```

2. Load the tables, and the demo data if you want to try it out:

   ```bash
   mysql -u root -p faculty_portal < db/schema.sql
   mysql -u root -p faculty_portal < db/sample-data.sql
   ```

3. Start it:

   ```bash
   export FP_DB_URL=jdbc:mysql://localhost:3306/faculty_portal
   export FP_DB_USER=faculty_portal
   export FP_DB_PASSWORD=choose-a-password
   mvn -q test-compile exec:exec
   ```

   Then open http://localhost:8080. Set `PORT` to use another port.

### Demo accounts

Every demo account's password is `demo-portal-2027`. Everyone in the demo data is made up.

| User name | Who |
| --- | --- |
| `cemki` | Head of Computer Engineering |
| `ceasr` | Coordinator |
| `cekns` | Faculty |
| `cerpm` | Faculty |
| `cendp` | Non-teaching staff |
| `itdaj` | Head of Information Technology |

## Deploy on Tomcat

```bash
mvn -B package -DskipTests
```

Copy `target/faculty-portal.war` to Tomcat 11's `webapps` folder, and give Tomcat these settings as environment variables or `-D` system properties.

| Setting | Default | What it is |
| --- | --- | --- |
| `FP_DB_URL` | `jdbc:mysql://localhost:3306/faculty_portal` | Database address |
| `FP_DB_USER` | `faculty_portal` | Database user |
| `FP_DB_PASSWORD` | none, required | Database password |
| `FP_DB_POOL_SIZE` | `10` | Most database connections at once |
| `FP_DB_VALIDATE` | `false` | Check at start-up that the tables match the code |
| `FP_TIME_ZONE` | `Asia/Kolkata` | Time zone for "today" and for term names |

Serve it over HTTPS, then set `<secure>true</secure>` under `cookie-config` in `src/main/webapp/WEB-INF/web.xml` so the sign-in cookie is never sent unencrypted.

## Upgrade from the first version

The first version (2017) stored passwords with Jasypt, and some columns were too small for real names. To keep your data:

1. Back up the database.
2. Run `mysql -u root -p faculty_portal < db/upgrade-2027.sql`. It is safe to run more than once.
3. Deploy the new version.

Old passwords keep working. Each one moves to the new format the next time that person signs in.

The pages have new, shorter addresses, for example `/leave/apply` in place of `/lm/leaveform.jsp`, so update any bookmarks.

## Security

- Passwords are stored with PBKDF2-HMAC-SHA256, 600,000 rounds and a random salt. Five wrong passwords in a row for one account from one address pause sign-in there for 15 minutes.
- Every page checks who you are and what your role allows, and every form carries a CSRF token.
- Pages send a strict Content-Security-Policy with no inline scripts, and everything people type is escaped before it's shown.
- Heads of department only see and act on their own department's staff and leave.
- Taking leave locks the balance row, so two requests sent at the same moment can't overdraw it.

## Development

The tests start the app in an embedded Tomcat and use it like a browser would, against a real database that they empty and refill. Point them at a database you don't need:

```bash
export FP_TEST_DB_URL=jdbc:mysql://127.0.0.1:3306/fp_test
export FP_TEST_DB_USER=fp
export FP_TEST_DB_PASSWORD=...
mvn -B verify
```

Without these settings the database tests are skipped. GitHub Actions runs all of them on MySQL 8 for every pull request.

```
db/                  schema, demo data and the upgrade script
src/main/java        model, services, servlets and security
src/main/webapp      JSP pages, tags, CSS and JavaScript
src/test/java        tests and a small dev server
Documents/           the original 2017 reports, UML diagrams and screenshots
```
