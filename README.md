# Tutor Booking and Session Tracker (Core Java + JDBC + MySQL)

Domain: **Community and Services**. MVC + DAO architecture, JSP/Servlet, JDBC `PreparedStatement`, JDBC transactions, Bootstrap 5.
No Spring / Hibernate / JPA.

## Architecture
```
Browser -> AuthFilter (role check) -> Servlet (controller) -> DAO (JDBC) -> MySQL
                                   -> forwards to JSP (view) with model objects
```
| Layer | Package / folder |
|---|---|
| Controllers | `controller` (AuthServlet, AdminServlet, TutorServlet, LearnerServlet, BaseServlet) |
| DAO | `dao` (TutorDAO, LearnerDAO, SessionDAO, AvailabilityDAO, AdminDAO) |
| Models | `model` (Tutor, Learner, BookingSession, Availability, Admin, SessionFilter) |
| Utilities | `util` (DatabaseConnection, PasswordUtil [PBKDF2], Validator, FormHelper, BookingException) |
| Security filter | `filter/AuthFilter` |
| Views | `src/main/webapp/WEB-INF/views/{admin,tutor,learner,common}` |
| Static | `src/main/webapp/{css,js,images}` |
| DB script | `database/database.sql` |

## Requirements
JDK 11+, MySQL 8.x, **Apache Tomcat 9.x** (javax.* namespace - do NOT use Tomcat 10+), Maven (bundled with Eclipse/IntelliJ).
Internet access is needed in the browser for Bootstrap / icons / Chart.js CDNs.

## Setup
1. **Database**: run `database/database.sql` (MySQL Workbench, or `mysql -u root -p < database/database.sql`). It creates `tutor_booking_db` with sample data.
2. **Credentials**: edit `src/main/resources/db.properties` (username / password / URL).
3. **Import**
   - Eclipse: *File > Import > Maven > Existing Maven Projects*.
   - IntelliJ: *File > Open* and select `pom.xml`.
4. **Run on Tomcat 9**
   - Eclipse: right-click project > *Run As > Run on Server* (Tomcat 9).
   - IntelliJ: *Run > Edit Configurations > Tomcat Server > Local*, add artifact `TutorBookingSystem:war exploded`, set application context to `/TutorBookingSystem`.
   - Or `mvn clean package` and copy `target/TutorBookingSystem.war` to Tomcat's `webapps/`.
5. Open `http://localhost:8080/TutorBookingSystem/`

## Demo accounts
| Role | Login | Password |
|---|---|---|
| Admin | admin@tutorbooking.com (or `admin`) | admin123 |
| Tutor | anita.sharma@tutor.com (and 4 more) | tutor123 |
| Learner | aarav.kumar@learner.com (and 3 more) | learner123 |

Passwords are stored as PBKDF2-HMAC-SHA256 hashes (`iterations:salt:hash`).

## Feature map
- **Admin** (`/admin/*`): dashboard stats + chart from DB, tutor CRUD with search/filter (name, subject, min experience, max rate), learner CRUD + search, all sessions with filters (keyword, status, date), status change, delete.
- **Tutor** (`/tutor/*`): dashboard, profile (subjects, hourly rate), weekly availability slots, approve/reject requests, upcoming/completed sessions, mark Completed/Cancelled.
- **Learner** (`/learner/*`): dashboard, browse/search tutors, tutor profile, booking with auto-calculated amount, confirmation page, booking history / upcoming / completed, cancel.

## Business rules (enforced in `SessionDAO` inside JDBC transactions)
- `book()`: locks the tutor row (`SELECT ... FOR UPDATE`), verifies the slot lies inside the tutor's published availability, rejects overlaps with the tutor's Pending/Approved sessions and with the learner's own sessions, computes `total_amount = hourly_rate x minutes / 60` from the DB rate, then inserts.
- `updateStatus()`: locks the session row, checks ownership (tutor/learner id), allowed current status, past-session cancellation, and re-checks overlap when reactivating.
- Learners may cancel only Pending/Approved future sessions; tutors may Approve/Reject only Pending, Complete/Cancel only Approved; admin may set any status.
- A tutor with no availability slots cannot be booked.

## Notes
- Sample session dates are relative to the day `database.sql` is imported.
- Deleting a tutor/learner cascades to their sessions (FK `ON DELETE CASCADE`).
- DB connection failures show a friendly error page (see `BaseServlet`).
- Not included (out of scope for a mini project): CSRF tokens, email verification, password reset, payments.

## Troubleshooting
- *"Unable to connect to the database"*: MySQL not running or wrong `db.properties`.
- *404 / ClassNotFound for javax.servlet*: you are on Tomcat 10+; use Tomcat 9.
- Port/context differ: adjust the URL to your server's context path.
