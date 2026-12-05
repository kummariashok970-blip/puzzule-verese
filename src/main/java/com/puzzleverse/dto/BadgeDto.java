package com.puzzleverse.dto;

/**
 * Achievement badge awarded dynamically based on player milestones.
 */
public record BadgeDto(
        String id,
        String title,
        String description,
        String icon,
        String colorClass,
        boolean unlocked
) {
}
