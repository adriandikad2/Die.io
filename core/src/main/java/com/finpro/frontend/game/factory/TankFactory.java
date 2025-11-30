package com.finpro.frontend.game.factory;

import com.badlogic.gdx.graphics.Color;
import com.finpro.frontend.game.entities.PlayerTank;
import com.finpro.frontend.game.entities.Tank;

/**
 * Factory Method pattern implementation for creating different types of tanks
 */
public abstract class TankFactory {
    
    public enum TankType {
        BASIC,
        FLANK_GUARD,
        TRAPPER,
        SMASHER
    }
    
    // Factory method - subclasses will implement this
    public abstract Tank createTank(float x, float y, TankType type);
    
    // Concrete factory implementation
    public static class DefaultTankFactory extends TankFactory {
        @Override
        public Tank createTank(float x, float y, TankType type) {
            switch (type) {
                case BASIC:
                    PlayerTank basicTank = new PlayerTank(x, y);
                    basicTank.addBarrel(20f, 0, 0, 30f, 5f);
                    return basicTank;
                    
                case FLANK_GUARD:
                    PlayerTank flankGuard = new PlayerTank(x, y);
                    flankGuard.addBarrel(20f, 0, 0, 30f, 5f); // Main barrel
                    flankGuard.addBarrel(0, 15f, 90, 25f, 5f); // Side barrel
                    flankGuard.addBarrel(0, -15f, -90, 25f, 5f); // Side barrel
                    return flankGuard;
                    
                case TRAPPER:
                    PlayerTank trapper = new PlayerTank(x, y);
                    // Trapper shoots traps that stay in place
                    trapper.addBarrel(20f, 0, 0, 20f, 8f);
                    return trapper;
                    
                case SMASHER:
                    PlayerTank smasher = new PlayerTank(x, y);
                    // Smasher has a larger body that grows as it consumes shapes
                    smasher.addBarrel(30f, 0, 0, 35f, 6f);
                    return smasher;
                    
                default:
                    return new PlayerTank(x, y);
            }
        }
    }
    
    // Static method to get a factory instance
    public static TankFactory getFactory() {
        return new DefaultTankFactory();
    }
}