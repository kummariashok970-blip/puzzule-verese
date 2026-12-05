package com.puzzleverse.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Category grouping for puzzles (e.g., Logical Reasoning, Mathematical Puzzles).
 */
@Entity
@Table(name = "puzzle_categories")
public class PuzzleCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, length = 50)
    private String icon = "bi-puzzle";

    @OneToMany(mappedBy = "category")
    private List<Puzzle> puzzles = new ArrayList<>();

    public PuzzleCategory() {
    }

    public PuzzleCategory(String name, String description, String icon) {
        this.name = name;
        this.description = description;
        this.icon = icon;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public List<Puzzle> getPuzzles() {
        return puzzles;
    }

    public void setPuzzles(List<Puzzle> puzzles) {
        this.puzzles = puzzles;
    }
}
