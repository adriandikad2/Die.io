package com.finpro.frontend.game.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

public class PlayerTank extends Tank {
    private float level;
    private float experience;
    private float experienceToNextLevel;
    private float speedUpgrade;
    private float healthUpgrade;
    private float damageUpgrade;
    private float bulletSpeedUpgrade;
    
    // Base bullet damage
    private float baseDamage;
    
    // Tank type for different upgrade paths
    private TankType tankType;
    
    public enum TankType {
        BASIC,
        FLANK_GUARD,
        TRAPPER,
        SMASHER,
        ASSASSIN,
        DESTROYER
    }
    
    public PlayerTank(float x, float y) {
        super(x, y, 20f, Color.GREEN); // Green for player tank
        
        // Set initial tank type
        this.tankType = TankType.BASIC;
        
        // Add a barrel for shooting
        addBarrel(20f, 0, 0, 30f, 5f); // Positioned at front of tank (offsetX, offsetY, rotation, length, width)
        
        this.level = 1;
        this.experience = 0;
        this.experienceToNextLevel = 100;
        this.speedUpgrade = 0;
        this.healthUpgrade = 0;
        this.damageUpgrade = 0;
        this.bulletSpeedUpgrade = 0;
        this.baseDamage = 25f; // default bullet damage
    }
    
    public void gainExperience(float exp) {
        experience += exp;
        
        // Check for level up
        if (experience >= experienceToNextLevel) {
            levelUp();
        }
    }
    
    private boolean upgradeSelectionPending = false;
    private int selectedUpgradeOption = -1; // 0=health, 1=damage, 2=speed

    private void levelUp() {
        level++;
        experience -= experienceToNextLevel; // Remove used experience
        experienceToNextLevel = (float) (100 * Math.pow(1.2, level - 1)); // Exponential growth
        
        // Set flag to indicate that an upgrade selection is needed
        upgradeSelectionPending = true;
        
        // Heal to full on level up
        setCurrentHealth(getMaxHealth());
    }
    
    public void selectUpgrade(int option) {
        if (!upgradeSelectionPending) return;
        
        switch (option) {
            case 0: // Health upgrade
                upgradeHealth();
                break;
            case 1: // Damage upgrade
                upgradeDamage();
                break;
            case 2: // Speed upgrade
                upgradeSpeed();
                break;
        }
        
        upgradeSelectionPending = false;
        selectedUpgradeOption = option;
    }
    
    public void applySelectedUpgrade() {
        if (selectedUpgradeOption != -1) {
            selectUpgrade(selectedUpgradeOption);
            selectedUpgradeOption = -1; // Reset
        }
    }
    
    public boolean isUpgradeSelectionPending() {
        return upgradeSelectionPending;
    }
    
    public void upgradeSpeed() {
        speedUpgrade++;
        // Update actual speed based on upgrades - each upgrade adds +10 to speed
    }
    
    public void upgradeHealth() {
        healthUpgrade++;
        // Update actual health based on upgrades - each upgrade adds +10 to max health
        setMaxHealth(getMaxHealth() + 10);
        setCurrentHealth(getHealth() + 10); // Also heal by 10 HP
    }
    
    public void upgradeDamage() {
        damageUpgrade++;
        // Increase bullet damage - each upgrade adds +10 to damage
    }
    
    public void upgradeFireRate() {
        bulletSpeedUpgrade++;
        // Reduce cooldown for faster fire rate
        setBarrelCooldown(Math.max(0.05f, getBarrelCooldown() - 0.02f)); // Minimum 0.05 seconds between shots
    }
    
    @Override
    public void shoot() {
        // Only shoot if cooldown is ready
        if (canShoot()) {
            resetCooldown();
        }
    }
    
    // Getters
    public float getLevel() { return level; }
    public float getExperience() { return experience; }
    public float getExperienceToNextLevel() { return experienceToNextLevel; }
    
    
    
    // Additional getters/setters
    public void setCurrentHealth(float health) {
        // Use Tank implementation to actually update health
        super.setCurrentHealth(health);
    }
    
    public float getMaxHealth() {
        return super.getMaxHealth() + (healthUpgrade * 10); // Each upgrade adds 10 max health
    }
    
    public float getSpeed() {
        return 100f + (speedUpgrade * 10); // Base speed + upgrades
    }
    
    public float getBulletDamage() {
        // Each damage upgrade adds +10 damage
        return baseDamage + (damageUpgrade * 10f);
    }
    
    public TankType getTankType() {
        return tankType;
    }
    
    public void setTankType(TankType tankType) {
        this.tankType = tankType;
        // Update tank appearance and capabilities based on type
        updateTankBasedOnType();
    }
    
    private void updateTankBasedOnType() {
        // Clear existing barrels
        // Note: This would require modifying the Tank class to allow barrel removal
        // For now, we'll just add barrels based on type
        
        switch (tankType) {
            case BASIC:
                // Already has basic barrel
                break;
            case FLANK_GUARD:
                // Add side barrels
                addBarrel(0, 15f, 90, 25f, 5f); // Side barrel
                addBarrel(0, -15f, -90, 25f, 5f); // Side barrel
                break;
            case TRAPPER:
                // Trapper shoots traps that stay in place
                // Modify barrel to shoot slower, bigger bullets
                break;
            case SMASHER:
                // Larger body that grows as it consumes shapes
                // Increase radius
                super.setRadius(30f);
                break;
            case ASSASSIN:
                // Long, narrow barrel for long range
                // Modify barrel properties
                break;
            case DESTROYER:
                // Multiple barrels for high damage
                addBarrel(15f, 10f, 30f, 25f, 5f);
                addBarrel(15f, -10f, -30f, 25f, 5f);
                break;
        }
    }
    
}