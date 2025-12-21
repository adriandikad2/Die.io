package com.finpro.backend.controller;

import com.finpro.backend.model.LeaderboardEntry;
import com.finpro.backend.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@CrossOrigin(origins = "*") // Allow requests from the game client
public class LeaderboardController {
    
    @Autowired
    private LeaderboardService leaderboardService;
    
    @PostMapping("/score")
    public ResponseEntity<LeaderboardEntry> saveScore(@RequestBody LeaderboardEntry entry) {
        LeaderboardEntry savedEntry = leaderboardService.saveScore(entry);
        return ResponseEntity.ok(savedEntry);
    }
    
    @GetMapping("/top10")
    public ResponseEntity<List<LeaderboardEntry>> getTop10Scores() {
        List<LeaderboardEntry> topScores = leaderboardService.getTop10Scores();
        return ResponseEntity.ok(topScores);
    }
    
    @GetMapping("/top10bylevel")
    public ResponseEntity<List<LeaderboardEntry>> getTop10ByLevel() {
        List<LeaderboardEntry> topByLevel = leaderboardService.getTop10ByLevel();
        return ResponseEntity.ok(topByLevel);
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<LeaderboardEntry>> getAllScores() {
        List<LeaderboardEntry> allScores = leaderboardService.getAllScores();
        return ResponseEntity.ok(allScores);
    }
}