package com.puzzleverse.dto;

/**
 * JSON response returned after evaluating a puzzle answer submission.
 */
public class SolveResultResponse {

    private boolean correct;
    private boolean duplicatePrevented;
    private String message;
    private String selectedOption;
    private String correctOption;
    private String correctOptionText;
    private String explanation;
    private int basePointsEarned;
    private int bonusPointsEarned;
    private int totalPointsEarned;
    private int timeTakenSeconds;
    private int updatedTotalPoints;
    private int currentRank;
    private int currentStreak;

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    public boolean isDuplicatePrevented() {
        return duplicatePrevented;
    }

    public void setDuplicatePrevented(boolean duplicatePrevented) {
        this.duplicatePrevented = duplicatePrevented;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public String getCorrectOptionText() {
        return correctOptionText;
    }

    public void setCorrectOptionText(String correctOptionText) {
        this.correctOptionText = correctOptionText;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public int getBasePointsEarned() {
        return basePointsEarned;
    }

    public void setBasePointsEarned(int basePointsEarned) {
        this.basePointsEarned = basePointsEarned;
    }

    public int getBonusPointsEarned() {
        return bonusPointsEarned;
    }

    public void setBonusPointsEarned(int bonusPointsEarned) {
        this.bonusPointsEarned = bonusPointsEarned;
    }

    public int getTotalPointsEarned() {
        return totalPointsEarned;
    }

    public void setTotalPointsEarned(int totalPointsEarned) {
        this.totalPointsEarned = totalPointsEarned;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(int timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public int getUpdatedTotalPoints() {
        return updatedTotalPoints;
    }

    public void setUpdatedTotalPoints(int updatedTotalPoints) {
        this.updatedTotalPoints = updatedTotalPoints;
    }

    public int getCurrentRank() {
        return currentRank;
    }

    public void setCurrentRank(int currentRank) {
        this.currentRank = currentRank;
    }

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }
}
