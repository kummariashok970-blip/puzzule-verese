package com.puzzleverse.config;

import com.puzzleverse.entity.Difficulty;
import com.puzzleverse.entity.Puzzle;
import com.puzzleverse.entity.PuzzleCategory;
import com.puzzleverse.entity.Role;
import com.puzzleverse.entity.Score;
import com.puzzleverse.entity.User;
import com.puzzleverse.repository.PuzzleCategoryRepository;
import com.puzzleverse.repository.PuzzleRepository;
import com.puzzleverse.repository.ScoreRepository;
import com.puzzleverse.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds default categories, sample puzzles, and demo accounts on first startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ScoreRepository scoreRepository;
    private final PuzzleCategoryRepository categoryRepository;
    private final PuzzleRepository puzzleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ScoreRepository scoreRepository,
                           PuzzleCategoryRepository categoryRepository,
                           PuzzleRepository puzzleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.scoreRepository = scoreRepository;
        this.categoryRepository = categoryRepository;
        this.puzzleRepository = puzzleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        PuzzleCategory logic = ensureCategory("Logical Reasoning",
                "Deduction, syllogisms, sequence patterns, and structured logic problems.", "bi-diagram-3");
        PuzzleCategory math = ensureCategory("Mathematical Puzzles",
                "Number theory, algebra riddles, probability, and clever calculations.", "bi-calculator");
        PuzzleCategory riddles = ensureCategory("Riddles",
                "Classic lateral-thinking word riddles and clever metaphors.", "bi-lightbulb");
        PuzzleCategory brain = ensureCategory("Brain Teasers",
                "Lateral thinking traps, spatial twists, and quick-wit challenges.", "bi-lightning-charge");
        PuzzleCategory gk = ensureCategory("General Knowledge",
                "Science, computing, history, and global trivia challenges.", "bi-globe2");

        if (puzzleRepository.count() == 0) {
            seedPuzzles(logic, math, riddles, brain, gk);
        }

        ensureUser("admin", "admin@puzzleverse.edu", "admin123", "PuzzleVerse Admin", Role.ADMIN, "#4f46e5", 0, 0, 0, 0, 0, 0);
        ensureUser("alex", "alex@puzzleverse.edu", "player123", "Alex Mercer", Role.USER, "#6366f1", 125, 4, 4, 1, 74, 3);
        ensureUser("maya", "maya@puzzleverse.edu", "player123", "Maya Lin", Role.USER, "#7c3aed", 95, 3, 3, 0, 52, 3);
        ensureUser("rohan", "rohan@puzzleverse.edu", "player123", "Rohan Sharma", Role.USER, "#2563eb", 60, 2, 2, 2, 68, 1);
    }

    private PuzzleCategory ensureCategory(String name, String description, String icon) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new PuzzleCategory(name, description, icon)));
    }

    private void ensureUser(String username, String email, String rawPassword, String fullName,
                            Role role, String avatarColor,
                            int points, int solved, int correct, int incorrect, long totalTime, int streak) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        User user = new User(username, email, passwordEncoder.encode(rawPassword), fullName, role);
        user.setAvatarColor(avatarColor);
        user.setBio(role == Role.ADMIN
                ? "Platform curator & challenge designer."
                : "Competitive puzzle solver on PuzzleVerse.");
        User saved = userRepository.save(user);

        if (role == Role.USER) {
            Score score = new Score(saved);
            score.setTotalPoints(points);
            score.setPuzzlesSolved(solved);
            score.setCorrectAnswers(correct);
            score.setIncorrectAnswers(incorrect);
            score.setTotalTimeSeconds(totalTime);
            score.setCurrentStreak(streak);
            score.setBestStreak(streak);
            scoreRepository.save(score);
        }
    }

    private void seedPuzzles(PuzzleCategory logic, PuzzleCategory math, PuzzleCategory riddles,
                             PuzzleCategory brain, PuzzleCategory gk) {
        List<Puzzle> seed = List.of(
                createPuzzle("Keys Without Locks",
                        "What has keys that open no locks, space but no room, and lets you enter without going inside?",
                        "A piano", "A computer keyboard", "A map", "A safe", "B",
                        "A computer keyboard has keys, a spacebar, and an Enter key!",
                        Difficulty.EASY, 45, false, riddles),

                createPuzzle("Next Number in Sequence",
                        "Find the next number in the sequence: 2, 6, 12, 20, 30, ?",
                        "36", "40", "42", "44", "C",
                        "The differences increase by 2 each step: +4, +6, +8, +10, +12 -> 30 + 12 = 42.",
                        Difficulty.EASY, 45, false, math),

                createPuzzle("The Silent Timekeeper",
                        "What has hands and a face, yet cannot clap or smile?",
                        "A statue", "A mirror", "A clock", "A robot", "C",
                        "A clock has hour and minute hands plus a clock face.",
                        Difficulty.EASY, 45, false, riddles),

                createPuzzle("Odd One Out Logic",
                        "Which of the following does NOT belong with the others: Triangle, Square, Cube, Pentagon?",
                        "Triangle", "Square", "Cube", "Pentagon", "C",
                        "Triangle, Square, and Pentagon are 2D shapes; a Cube is 3D.",
                        Difficulty.EASY, 45, false, logic),

                createPuzzle("Planet Closest to the Sun",
                        "Which planet in our solar system is closest to the Sun?",
                        "Venus", "Mercury", "Mars", "Earth", "B",
                        "Mercury orbits closest to the Sun.",
                        Difficulty.EASY, 45, false, gk),

                createPuzzle("The Race Overtake",
                        "You are running in a marathon and overtake the person in 2nd place. What position are you in now?",
                        "1st place", "2nd place", "3rd place", "4th place", "B",
                        "Overtaking the runner in 2nd place puts you in 2nd place!",
                        Difficulty.MEDIUM, 60, false, brain),

                createPuzzle("Syllogism Check",
                        "All programmers drink coffee. Some coffee drinkers are night owls. Which conclusion MUST be true?",
                        "All programmers are night owls",
                        "Some programmers are night owls",
                        "No programmers are night owls",
                        "None of the above necessarily follows", "D",
                        "The night owls among coffee drinkers might not overlap with programmers.",
                        Difficulty.MEDIUM, 60, false, logic),

                createPuzzle("Bat and Ball Classic",
                        "A bat and a ball together cost $1.10. The bat costs $1.00 more than the ball. How much does the ball cost?",
                        "$0.10", "$0.05", "$0.15", "$0.20", "B",
                        "Let ball = x, then bat = x + 1.00. Solving 2x + 1.00 = 1.10 gives x = $0.05.",
                        Difficulty.MEDIUM, 60, true, math),

                createPuzzle("HTTP Status for Not Found",
                        "Which HTTP status code indicates that a requested resource could not be found on the server?",
                        "401", "403", "404", "500", "C",
                        "HTTP 404 indicates Not Found; 401 is Unauthorized, 403 Forbidden, and 500 Internal Server Error.",
                        Difficulty.MEDIUM, 60, false, gk),

                createPuzzle("Window Washer Twist",
                        "A window washer cleans a 25-story building and slips off a 20-foot ladder, yet suffers zero injuries. Why?",
                        "He landed in a fountain",
                        "He was standing on the bottom rung",
                        "He had a parachute",
                        "The building had soft grass", "B",
                        "He slipped from the very bottom rung of the ladder, inches above the ground.",
                        Difficulty.MEDIUM, 60, false, brain),

                createPuzzle("Two Doors of Truth & Lies",
                        "You face two doors: one leads to freedom, one to a trap. Guard A always tells the truth; Guard B always lies, and you do not know who is who. What single question to either guard guarantees finding the freedom door?",
                        "Which door leads to freedom?",
                        "Are you the truth-teller?",
                        "Which door would the other guard say leads to freedom?",
                        "Does Door 1 lead to a trap?", "C",
                        "Both guards will point to the trap door when asked what the OTHER guard would say, so choose the opposite door.",
                        Difficulty.HARD, 90, false, logic),

                createPuzzle("Missing Clock Angle",
                        "What is the smaller angle (in degrees) between the hour hand and the minute hand of a clock at 3:15?",
                        "0 degrees", "7.5 degrees", "15 degrees", "22.5 degrees", "B",
                        "At 3:15, the minute hand is at 90 degrees, while the hour hand is at 97.5 degrees. Difference = 7.5 degrees.",
                        Difficulty.HARD, 90, false, math),

                createPuzzle("Lily Pad Doubling",
                        "In a lake, a patch of lily pads doubles in size every day. If it takes 48 days to cover the entire lake, how many days did it take to cover half the lake?",
                        "24 days", "36 days", "47 days", "46 days", "C",
                        "Because it doubles daily, the day right before full coverage (Day 47) it covered half the lake.",
                        Difficulty.HARD, 90, false, brain),

                createPuzzle("The Echoing Spirit",
                        "I speak without a mouth and hear without ears. I have nobody, yet I come alive with wind. What am I?",
                        "A shadow", "An echo", "A cloud", "A whistle", "B",
                        "An echo reflects sound waves without mouth or ears.",
                        Difficulty.HARD, 75, false, riddles),

                createPuzzle("Binary Bit Capacity",
                        "What is the maximum unsigned decimal integer that can be represented using exactly 8 bits (1 byte)?",
                        "128", "255", "256", "512", "B",
                        "An 8-bit unsigned integer ranges from 0 to 2^8 - 1 = 255.",
                        Difficulty.HARD, 75, false, gk)
        );

        puzzleRepository.saveAll(seed);
    }

    private Puzzle createPuzzle(String title, String question,
                                String a, String b, String c, String d,
                                String correct, String explanation,
                                Difficulty difficulty, int timeLimitSeconds,
                                boolean isDaily, PuzzleCategory category) {
        Puzzle p = new Puzzle();
        p.setTitle(title);
        p.setQuestion(question);
        p.setOptionA(a);
        p.setOptionB(b);
        p.setOptionC(c);
        p.setOptionD(d);
        p.setCorrectOption(correct);
        p.setExplanation(explanation);
        p.setDifficulty(difficulty);
        p.setBasePoints(difficulty.getBasePoints());
        p.setTimeLimitSeconds(timeLimitSeconds);
        p.setDaily(isDaily);
        p.setDailyDate(isDaily ? LocalDate.now() : null);
        p.setActive(true);
        p.setCategory(category);
        return p;
    }
}
