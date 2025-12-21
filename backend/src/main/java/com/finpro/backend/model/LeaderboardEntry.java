package com.finpro.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "leaderboard")
public class LeaderboardEntry {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String playerName;
    private Double score;  // XP and level combined as score
    private Integer level;
    private Long xp;
    private String tankType;
    private Long timestamp;
    
    // Default constructor
    public LeaderboardEntry() {
    }
    
    // Constructor with parameters
    public LeaderboardEntry(String playerName, Double score, Integer level, Long xp, String tankType) {
        this.playerName = playerName;
        this.score = score;
        this.level = level;
        this.xp = xp;
        this.tankType = tankType;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public Integer getLevel() {
        return level;
    }
    
    public void setLevel(Integer level) {
        this.level = level;
    }
    
    public Long getXp() {
        return xp;
    }
    
    public void setXp(Long xp) {
        this.xp = xp;
    }
    
    public String getTankType() {
        return tankType;
    }
    
    public void setTankType(String tankType) {
        this.tankType = tankType;
    }
    
    public Long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}