package com.finpro.frontend.network;

import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpStatus;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.entities.Tank;

/**
 * A client for interacting with the leaderboard backend API
 */
public class LeaderboardClient {
    
    private static final String BASE_URL = "http://localhost:80/api/leaderboard";
    private NetworkManager networkManager;
    
    public LeaderboardClient(NetworkManager networkManager) {
        this.networkManager = networkManager;
    }
    
    /**
     * Sends a player's score to the backend
     */
    public void submitScore(PlayerTank playerTank, String playerName, NetworkManager.HttpResponseListener listener) {
        // Check if network manager is available
        if (networkManager == null) {
            System.err.println("NetworkManager is null, cannot submit score");
            if (listener != null) {
                listener.failed(new Exception("NetworkManager is null"));
            }
            return;
        }
        
        // Create the JSON payload
        String jsonPayload = createScoreJson(playerTank, playerName);
        
        // Create the HTTP request
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(BASE_URL + "/score");
        request.setContent(jsonPayload);
        request.setHeader("Content-Type", "application/json");
        
        // Send the request
        networkManager.sendHttpRequest(request, new NetworkManager.HttpResponseListener() {
            @Override
            public void handleHttpResponse(String result) {
                if (listener != null) {
                    listener.handleHttpResponse(result);
                }
            }
            
            @Override
            public void handleAsyncHttpResponse(String result) {
                if (listener != null) {
                    listener.handleAsyncHttpResponse(result);
                }
            }
            
            @Override
            public void failed(Throwable t) {
                System.err.println("Failed to submit score: " + t.getMessage());
                if (listener != null) {
                    listener.failed(t);
                }
            }
        });
    }
    
    /**
     * Gets the top 10 scores from the backend
     */
    public void getTop10Scores(NetworkManager.HttpResponseListener listener) {
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(BASE_URL + "/top10");
        
        networkManager.sendHttpRequest(request, listener);
    }
    
    /**
     * Creates a JSON string representing the player's score data
     */
    private String createScoreJson(PlayerTank playerTank, String playerName) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"playerName\":\"").append(playerName).append("\",");
        json.append("\"score\":").append(playerTank.getLevel() + (playerTank.getExperience() / 1000.0)).append(","); // Combined score
        json.append("\"level\":").append(playerTank.getLevel()).append(",");
        json.append("\"xp\":").append(playerTank.getExperience()).append(",");
        json.append("\"tankType\":\"").append(playerTank.getClass().getSimpleName()).append("\"");
        json.append("}");
        
        return json.toString();
    }
}