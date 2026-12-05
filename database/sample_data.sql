-- =========================================================
-- PuzzleVerse – Sample Categories & Puzzle Data
-- Note: Default admin & demo player accounts are seeded
-- automatically on startup via DataInitializer with BCrypt
-- passwords. You can also execute this script manually in MySQL.
-- =========================================================

USE puzzleverse;

INSERT IGNORE INTO puzzle_categories (id, name, description, icon) VALUES
(1, 'Logical Reasoning', 'Deduction, syllogisms, sequence patterns, and structured logic problems.', 'bi-diagram-3'),
(2, 'Mathematical Puzzles', 'Number theory, algebra riddles, probability, and clever calculations.', 'bi-calculator'),
(3, 'Riddles', 'Classic lateral-thinking word riddles and clever metaphors.', 'bi-lightbulb'),
(4, 'Brain Teasers', 'Lateral thinking traps, spatial twists, and quick-wit challenges.', 'bi-lightning-charge'),
(5, 'General Knowledge', 'Science, computing, history, and global trivia challenges.', 'bi-globe2');

INSERT IGNORE INTO puzzles (
    id, title, question, option_a, option_b, option_c, option_d,
    correct_option, explanation, difficulty, base_points, time_limit_seconds,
    is_daily, daily_date, active, category_id
) VALUES
-- EASY PUZZLES (10 pts)
(1, 'Keys Without Locks',
 'What has keys that open no locks, space but no room, and lets you enter without going inside?',
 'A piano', 'A computer keyboard', 'A map', 'A safe',
 'B', 'A computer keyboard has keys, a spacebar, and an Enter key!',
 'EASY', 10, 45, FALSE, NULL, TRUE, 3),

(2, 'Next Number in Sequence',
 'Find the next number in the sequence: 2, 6, 12, 20, 30, ?',
 '36', '40', '42', '44',
 'C', 'The differences increase by 2 each step: +4, +6, +8, +10, +12 -> 30 + 12 = 42.',
 'EASY', 10, 45, FALSE, NULL, TRUE, 2),

(3, 'The Silent Timekeeper',
 'What has hands and a face, yet cannot clap or smile?',
 'A statue', 'A mirror', 'A clock', 'A robot',
 'C', 'A clock has hour/minute hands and a clock face.',
 'EASY', 10, 45, FALSE, NULL, TRUE, 3),

(4, 'Planet Closest to the Sun',
 'Which planet in our solar system is closest to the Sun?',
 'Venus', 'Mercury', 'Mars', 'Earth',
 'B', 'Mercury is the innermost planet in the Solar System.',
 'EASY', 10, 45, FALSE, NULL, TRUE, 5),

-- MEDIUM PUZZLES (20 pts)
(5, 'The Race Overtake',
 'You are running in a marathon and you overtake the person in 2nd place. What position are you in now?',
 '1st place', '2nd place', '3rd place', '4th place',
 'B', 'If you overtake the person in 2nd place, you take their 2nd place spot!',
 'MEDIUM', 20, 60, FALSE, NULL, TRUE, 4),

(6, 'Syllogism Check',
 'All programmers drink coffee. Some coffee drinkers are night owls. Which conclusion MUST be true?',
 'All programmers are night owls', 'Some programmers are night owls', 'No programmers are night owls', 'None of the above necessarily follows',
 'D', 'The night owls among coffee drinkers might not overlap with programmers.',
 'MEDIUM', 20, 60, FALSE, NULL, TRUE, 1),

(7, 'Bat and Ball Classic',
 'A bat and a ball together cost $1.10. The bat costs $1.00 more than the ball. How much does the ball cost?',
 '$0.10', '$0.05', '$0.15', '$0.20',
 'B', 'Let ball = x, then bat = x + 1.00. 2x + 1.00 = 1.10 -> x = $0.05.',
 'MEDIUM', 20, 60, TRUE, CURDATE(), TRUE, 2),

(8, 'HTTP Status for Not Found',
 'Which HTTP status code indicates that the requested resource could not be found on the server?',
 '401', '403', '404', '500',
 'C', 'HTTP 404 indicates Not Found; 401 is Unauthorized, 403 Forbidden, and 500 Internal Server Error.',
 'MEDIUM', 20, 60, FALSE, NULL, TRUE, 5),

-- HARD PUZZLES (30 pts)
(9, 'Two Doors of Truth & Lies',
 'You face two doors: one leads to freedom, one to a trap. Guard A always tells the truth; Guard B always lies, and you do not know who is who. What single question to either guard guarantees you find the freedom door?',
 'Which door leads to freedom?', 'Are you the truth-teller?', 'Which door would the other guard say leads to freedom?', 'Does Door 1 lead to a trap?',
 'C', 'Both guards will point to the trap door when asked what the OTHER guard would say, so you simply choose the opposite door.',
 'HARD', 30, 90, FALSE, NULL, TRUE, 1),

(10, 'Missing Clock Angle',
 'What is the smaller angle (in degrees) between the hour hand and the minute hand of a clock at 3:15?',
 '0 degrees', '7.5 degrees', '15 degrees', '22.5 degrees',
 'B', 'At 3:15, the minute hand is at 90 degrees, while the hour hand has moved a quarter of 30 degrees past 3 (97.5 degrees). Difference = 7.5 degrees.',
 'HARD', 30, 90, FALSE, NULL, TRUE, 2),

(11, 'Lily Pad Doubling',
 'In a lake, a patch of lily pads doubles in size every day. If it takes 48 days to cover the entire lake, how many days did it take to cover half the lake?',
 '24 days', '36 days', '47 days', '46 days',
 'C', 'Since it doubles every day, the day before full coverage (day 47) it covered half the lake.',
 'HARD', 30, 90, FALSE, NULL, TRUE, 4),

(12, 'The Echoing Spirit',
 'I speak without a mouth and hear without ears. I have nobody, yet I come alive with wind. What am I?',
 'A shadow', 'An echo', 'A cloud', 'A whistle',
 'B', 'An echo repeats sounds without a mouth or ears.',
 'HARD', 30, 60, FALSE, NULL, TRUE, 3);
