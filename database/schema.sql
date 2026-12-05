-- =========================================================
-- PuzzleVerse – Global Puzzle Challenge Platform
-- MySQL Database Schema
-- =========================================================

CREATE DATABASE IF NOT EXISTS puzzleverse
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE puzzleverse;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    bio VARCHAR(300) DEFAULT '',
    avatar_color VARCHAR(20) DEFAULT '#6366f1',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- 2. Puzzle Categories Table
CREATE TABLE IF NOT EXISTS puzzle_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    icon VARCHAR(50) NOT NULL DEFAULT 'bi-puzzle'
) ENGINE=InnoDB;

-- 3. Puzzles Table
CREATE TABLE IF NOT EXISTS puzzles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    question TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option VARCHAR(1) NOT NULL,
    explanation TEXT,
    difficulty VARCHAR(20) NOT NULL,
    base_points INT NOT NULL,
    time_limit_seconds INT NOT NULL DEFAULT 60,
    is_daily BOOLEAN NOT NULL DEFAULT FALSE,
    daily_date DATE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    category_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_puzzles_category
        FOREIGN KEY (category_id) REFERENCES puzzle_categories(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_puzzles_difficulty (difficulty),
    INDEX idx_puzzles_category (category_id),
    INDEX idx_puzzles_daily (is_daily)
) ENGINE=InnoDB;

-- 4. User Attempts Table
CREATE TABLE IF NOT EXISTS user_attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    puzzle_id BIGINT NOT NULL,
    selected_option VARCHAR(1) NOT NULL,
    is_correct BOOLEAN NOT NULL,
    time_taken_seconds INT NOT NULL,
    points_earned INT NOT NULL DEFAULT 0,
    bonus_points INT NOT NULL DEFAULT 0,
    attempt_token VARCHAR(64) NOT NULL UNIQUE,
    attempted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attempts_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_attempts_puzzle
        FOREIGN KEY (puzzle_id) REFERENCES puzzles(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_attempts_user (user_id),
    INDEX idx_attempts_puzzle (puzzle_id),
    INDEX idx_attempts_user_puzzle (user_id, puzzle_id, is_correct)
) ENGINE=InnoDB;

-- 5. Scores Table
CREATE TABLE IF NOT EXISTS scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    total_points INT NOT NULL DEFAULT 0,
    puzzles_solved INT NOT NULL DEFAULT 0,
    correct_answers INT NOT NULL DEFAULT 0,
    incorrect_answers INT NOT NULL DEFAULT 0,
    total_time_seconds BIGINT NOT NULL DEFAULT 0,
    current_streak INT NOT NULL DEFAULT 0,
    best_streak INT NOT NULL DEFAULT 0,
    last_updated DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_scores_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_scores_points (total_points DESC, total_time_seconds ASC)
) ENGINE=InnoDB;
