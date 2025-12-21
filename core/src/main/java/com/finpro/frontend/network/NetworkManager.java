package com.finpro.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.finpro.frontend.game.entities.PlayerTank;

public class NetworkManager {
    private boolean isServer;
    private boolean isConnected;
    private String serverAddress;
    private int port;
    
    public NetworkManager() {
        this.isConnected = false;
        this.port = 54721; // Default port for our game
    }
    
    public void startServer() {
        isServer = true;
        // In a real implementation, this would start a server
        Gdx.app.log("NetworkManager", "Server started on port " + port);
        isConnected = true;
    }
    
    public void connectToServer(String address) {
        isServer = false;
        this.serverAddress = address;
        // In a real implementation, this would connect to a server
        Gdx.app.log("NetworkManager", "Connecting to server at " + address);
        isConnected = true;
    }
    
    public void sendPlayerUpdate(PlayerTank player) {
        // Send player position, rotation, health, etc to other players
        if (isConnected) {
            // In a real implementation, this would serialize and send data
            String data = "POS:" + player.getPosition().x + "," + player.getPosition().y +
                         ":ROT:" + player.getRotation() +
                         ":HEALTH:" + player.getHealth();
            Gdx.app.log("NetworkManager", "Sending update: " + data);
        }
    }
    
    public void disconnect() {
        isConnected = false;
        Gdx.app.log("NetworkManager", "Disconnected from network");
    }
    
    public boolean isConnected() {
        return isConnected;
    }
    
    public boolean isServer() {
        return isServer;
    }
    
    /**
     * Interface for handling HTTP response callbacks
     */
    public interface HttpResponseListener {
        void handleHttpResponse(String result);
        void handleAsyncHttpResponse(String result);
        void failed(Throwable t);
    }
    
    /**
     * Sends an HTTP request
     */
    public void sendHttpRequest(Net.HttpRequest request, HttpResponseListener listener) {
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatus().getStatusCode();
                if (statusCode == 200) {
                    listener.handleHttpResponse(httpResponse.getResultAsString());
                    listener.handleAsyncHttpResponse(httpResponse.getResultAsString());
                } else {
                    listener.failed(new Exception("HTTP request failed with status: " + statusCode));
                }
            }

            @Override
            public void failed(Throwable t) {
                listener.failed(t);
            }
            
            @Override
            public void cancelled() {
                listener.failed(new Exception("HTTP request was cancelled"));
            }
        });
    }
}