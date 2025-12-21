package com.finpro.backend.repository;

import com.finpro.backend.model.LeaderboardEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {
    
    @Query("SELECT l FROM LeaderboardEntry l ORDER BY l.score DESC")
    List<LeaderboardEntry> findTop10ByOrderByScoreDesc();
    
    @Query("SELECT l FROM LeaderboardEntry l ORDER BY l.score DESC LIMIT 10")
    List<LeaderboardEntry> findTop10Scores();
    
    List<LeaderboardEntry> findTop10ByOrderByLevelDesc();
}