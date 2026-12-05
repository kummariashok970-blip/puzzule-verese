# PuzzleVerse – Global Puzzle Challenge Platform

PuzzleVerse is a full-stack Java Spring Boot + MySQL web application where players can register, log in, solve timed puzzles across five categories and three difficulty tiers, earn base and speed-bonus points, unlock achievement badges, and compete on a live Global Leaderboard.

---

## Technology Stack

- **Backend:** Java (JDK 21 bytecode target), Spring Boot 3.5.16, Spring MVC, Spring Security 6, Spring Data JPA / Hibernate, Bean Validation
- **Frontend:** HTML5, CSS3, JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js 4, Thymeleaf
- **Database:** MySQL 8.x (`puzzleverse`)
- **Build Tool:** Apache Maven

---

## Project Folder Structure

```text
puzzleverse/
├── pom.xml
├── README.md
├── database/
│   ├── schema.sql
│   └── sample_data.sql
└── src/
    ├── main/
    │   ├── java/com/puzzleverse/
    │   │   ├── PuzzleVerseApplication.java
    │   │   ├── config/
    │   │   │   ├── DataInitializer.java
    │   │   │   ├── GlobalModelAttributes.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── AdminController.java
    │   │   │   ├── DashboardController.java
    │   │   │   ├── HomeController.java
    │   │   │   ├── LeaderboardController.java
    │   │   │   ├── PuzzleApiController.java
    │   │   │   └── PuzzleController.java
    │   │   ├── dto/
    │   │   │   ├── BadgeDto.java
    │   │   │   ├── DashboardStatsDto.java
    │   │   │   ├── LeaderboardEntryDto.java
    │   │   │   ├── ProfileUpdateRequest.java
    │   │   │   ├── PuzzleFormRequest.java
    │   │   │   ├── RegisterRequest.java
    │   │   │   ├── SolveResultResponse.java
    │   │   │   └── SolveSubmissionRequest.java
    │   │   ├── entity/
    │   │   │   ├── Difficulty.java
    │   │   │   ├── Puzzle.java
    │   │   │   ├── PuzzleCategory.java
    │   │   │   ├── Role.java
    │   │   │   ├── Score.java
    │   │   │   ├── User.java
    │   │   │   └── UserAttempt.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── repository/
    │   │   │   ├── PuzzleCategoryRepository.java
    │   │   │   ├── PuzzleRepository.java
    │   │   │   ├── ScoreRepository.java
    │   │   │   ├── UserAttemptRepository.java
    │   │   │   └── UserRepository.java
    │   │   └── service/
    │   │       ├── AchievementService.java
    │   │       ├── CustomUserDetailsService.java
    │   │       ├── DashboardService.java
    │   │       ├── LeaderboardService.java
    │   │       ├── PuzzleService.java
    │   │       ├── PuzzleSolveService.java
    │   │       └── UserService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── static/
    │       │   ├── css/style.css
    │       │   └── js/app.js
    │       └── templates/
    │           ├── fragments/layout.html
    │           ├── admin/
    │           │   ├── dashboard.html
    │           │   └── puzzle-form.html
    │           ├── dashboard.html
    │           ├── error.html
    │           ├── index.html
    │           ├── leaderboard.html
    │           ├── login.html
    │           ├── profile.html
    │           ├── puzzle-solve.html
    │           ├── puzzles.html
    │           └── register.html
    └── test/java/com/puzzleverse/
        └── PuzzleVerseApplicationTests.java
```

---

## Database Setup (MySQL)

1. Ensure MySQL Server is running on `localhost:3306`.
2. (Optional) Execute the schema script manually:
   ```sql
   SOURCE database/schema.sql;
   SOURCE database/sample_data.sql;
   ```
   > Note: `application.properties` also enables `createDatabaseIfNotExist=true`, Hibernate `ddl-auto=update`, and `DataInitializer` automatically seeds the 5 categories, 15 puzzles, and demo accounts on first startup.

3. Update credentials in `src/main/resources/application.properties` if your MySQL root user uses a password:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```

---

## How to Run Locally

1. **Build and run tests:**
   ```bash
   mvn test
   ```
2. **Start the Spring Boot application:**
   ```bash
   mvn spring-boot:run
   ```
3. **Open in your browser:**
   - Application URL: `http://localhost:8085`

---

## Demo Accounts

| Role   | Username | Password   | Notes |
|--------|----------|------------|-------|
| Admin  | `admin`  | `admin123` | Access to `/admin` (add/edit/delete puzzles, manage users) |
| Player | `alex`   | `player123`| Pre-seeded player on the leaderboard |
| Player | `maya`   | `player123`| Pre-seeded player on the leaderboard |
| Player | `rohan`  | `player123`| Pre-seeded player on the leaderboard |

You can also register any new player account at `/register`.

---

## Scoring & Anti-Cheat Rules

- **Base Points:** Easy = `10`, Medium = `20`, Hard = `30`
- **Speed Bonus:** `<= 15s` (+10), `<= 30s` (+5), `<= 45s` (+2)
- **Daily Challenge Bonus:** `+5` extra points on the featured daily puzzle
- **Duplicate Prevention:** Each puzzle view issues a one-time `attemptToken` backed by server-side session timing, and solving an already-completed puzzle runs in Practice Mode (`0` duplicate points awarded).
