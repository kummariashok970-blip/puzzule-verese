import java.util.*;
import java.io.*;

public class PuzzleVerse {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Score> leaderboard = new ArrayList<>();

    static class Puzzle {
        String question;
        String answer;

        Puzzle(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }

    static class Score {
        String name;
        int points;
        long time;

        Score(String name, int points, long time) {
            this.name = name;
            this.points = points;
            this.time = time;
        }
    }

    static ArrayList<Puzzle> easy = new ArrayList<>();
    static ArrayList<Puzzle> medium = new ArrayList<>();
    static ArrayList<Puzzle> hard = new ArrayList<>();

    public static void main(String[] args) {

        addPuzzles();
        loadLeaderboard();

        System.out.println("================================");
        System.out.println("       WELCOME TO PUZZLEVERSE");
        System.out.println("================================");

        System.out.print("Enter Player Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            name = "Player";
        }

        int choice;

        do {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Play Puzzle");
            System.out.println("2. View Leaderboard");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            choice = readChoice();

            switch (choice) {

                case 1:
                    playGame(name);
                    break;

                case 2:
                    showLeaderboard();
                    break;

                case 3:
                    System.out.println("Thank you for playing PuzzleVerse!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 3);

        sc.close();
    }

    static void addPuzzles() {

        easy.add(new Puzzle(
            "What has keys but no locks?",
            "keyboard"
        ));

        easy.add(new Puzzle(
            "What has hands but cannot clap?",
            "clock"
        ));

        medium.add(new Puzzle(
            "What has cities but no houses?",
            "map"
        ));

        medium.add(new Puzzle(
            "What gets wetter as it dries?",
            "towel"
        ));

        hard.add(new Puzzle(
            "I speak without a mouth and hear without ears. What am I?",
            "echo"
        ));

        hard.add(new Puzzle(
            "What comes once in a minute, twice in a moment?",
            "m"
        ));
    }

    static int readChoice() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void playGame(String name) {

        System.out.println("\nSelect Difficulty:");
        System.out.println("1. Easy");
        System.out.println("2. Medium");
        System.out.println("3. Hard");
        System.out.print("Enter choice: ");

        int level = readChoice();

        ArrayList<Puzzle> selected;

        switch (level) {
            case 1:
                selected = easy;
                break;

            case 2:
                selected = medium;
                break;

            case 3:
                selected = hard;
                break;

            default:
                System.out.println("Invalid difficulty!");
                return;
        }

        Random random = new Random();

        Puzzle p = selected.get(
            random.nextInt(selected.size())
        );

        System.out.println("\nYour Puzzle:");
        System.out.println(p.question);

        long start = System.currentTimeMillis();

        System.out.print("Enter your answer: ");
        String userAnswer = sc.nextLine();

        long end = System.currentTimeMillis();

        long seconds = (end - start) / 1000;

        int points = 0;

        if (userAnswer.trim().equalsIgnoreCase(p.answer)) {

            System.out.println("Correct Answer!");

            int bonus = (int) Math.max(0, 30 - seconds);
            points = 10 + bonus;

        } else {

            System.out.println("Wrong Answer!");
            System.out.println("Correct Answer: " + p.answer);
        }

        System.out.println("Time Taken: " + seconds + " seconds");
        System.out.println("Your Score: " + points);

        leaderboard.add(new Score(name, points, seconds));

        saveLeaderboard();

        System.out.println("Leaderboard Updated!");
    }

    static void showLeaderboard() {

        if (leaderboard.isEmpty()) {
            System.out.println("\nNo scores available!");
            return;
        }

        leaderboard.sort((a, b) -> {
            if (a.points != b.points) {
                return Integer.compare(b.points, a.points);
            }
            return Long.compare(a.time, b.time);
        });

        System.out.println("\n========== LEADERBOARD ==========");

        System.out.printf("%-10s %-15s %-10s %-10s%n",
                "Rank", "Player", "Score", "Time");

        int limit = Math.min(10, leaderboard.size());

        for (int i = 0; i < limit; i++) {

            Score s = leaderboard.get(i);

            System.out.printf("%-10d %-15s %-10d %-10d%n",
                    i + 1, s.name, s.points, s.time);
        }
    }

    static void saveLeaderboard() {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter("leaderboard.txt"))) {

            for (Score s : leaderboard) {

                writer.println(
                    s.name.replace("\t", " ")
                    + "\t" + s.points
                    + "\t" + s.time
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving leaderboard!");
        }
    }

    static void loadLeaderboard() {

        File file = new File("leaderboard.txt");

        if (!file.exists()) {
            return;
        }

        try (Scanner reader = new Scanner(file)) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine();
                String[] data = line.split("\t");

                if (data.length == 3) {

                    String name = data[0];
                    int points = Integer.parseInt(data[1]);
                    long time = Long.parseLong(data[2]);

                    leaderboard.add(
                        new Score(name, points, time)
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading leaderboard!");
        }
    }
}