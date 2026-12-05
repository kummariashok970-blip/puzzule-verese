package com.puzzleverse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * JSON payload sent when a player submits a puzzle answer.
 */
public class SolveSubmissionRequest {

    @NotBlank(message = "Please select an answer option")
    @Pattern(regexp = "^[ABCD]$", message = "Selected option must be A, B, C, or D")
    private String selectedOption;

    @Min(value = 0, message = "Elapsed time cannot be negative")
    private int clientElapsedSeconds;

    @NotBlank(message = "Attempt token is required")
    private String attemptToken;

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public int getClientElapsedSeconds() {
        return clientElapsedSeconds;
    }

    public void setClientElapsedSeconds(int clientElapsedSeconds) {
        this.clientElapsedSeconds = clientElapsedSeconds;
    }

    public String getAttemptToken() {
        return attemptToken;
    }

    public void setAttemptToken(String attemptToken) {
        this.attemptToken = attemptToken;
    }
}
