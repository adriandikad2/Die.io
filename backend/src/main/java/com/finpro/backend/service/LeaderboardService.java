package com.finpro.backend.service;

import com.finpro.backend.model.LeaderboardEntry;
import com.finpro.backend.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LeaderboardService {
    
    @Autowired
    private LeaderboardRepository leaderboardRepository;
    
    public LeaderboardEntry saveScore(LeaderboardEntry entry) {
        return leaderboardRepository.save(entry);
    }
    
    public List<LeaderboardEntry> getTop10Scores() {
        return leaderboardRepository.findTop10Scores();
    }
    
    public List<LeaderboardEntry> getTop10ByLevel() {
        return leaderboardRepository.findTop10ByOrderByLevelDesc();
    }
    
    public List<LeaderboardEntry> getAllScores() {
        return leaderboardRepository.findAll();
    }
}