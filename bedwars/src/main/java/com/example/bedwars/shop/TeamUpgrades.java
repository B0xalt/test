package com.example.bedwars.shop;

import java.util.ArrayDeque;
import java.util.Deque;

public class TeamUpgrades {

    public static final int MAX_FORGE_TIER = 2;
    public static final int MAX_SHARPENED_LEVEL = 4;
    public static final int MAX_REINFORCED_LEVEL = 4;
    public static final int MAX_QUEUED_TRAPS = 4;

    private int forgeTier = 0;
    private int sharpenedLevel = 0;
    private int reinforcedLevel = 0;
    private boolean healPool = false;
    private final Deque<TrapType> trapQueue = new ArrayDeque<>();

    public int getForgeTier() {
        return forgeTier;
    }

    public boolean upgradeForge() {
        if (forgeTier >= MAX_FORGE_TIER) {
            return false;
        }
        forgeTier++;
        return true;
    }

    public int getSharpenedLevel() {
        return sharpenedLevel;
    }

    public boolean upgradeSharpened() {
        if (sharpenedLevel >= MAX_SHARPENED_LEVEL) {
            return false;
        }
        sharpenedLevel++;
        return true;
    }

    public int getReinforcedLevel() {
        return reinforcedLevel;
    }

    public boolean upgradeReinforced() {
        if (reinforcedLevel >= MAX_REINFORCED_LEVEL) {
            return false;
        }
        reinforcedLevel++;
        return true;
    }

    /** Each reinforced level cuts incoming damage by 5%, capped at 20%. */
    public double damageReductionMultiplier() {
        return 1.0 - (reinforcedLevel * 0.05);
    }

    public boolean isHealPool() {
        return healPool;
    }

    public void setHealPool(boolean healPool) {
        this.healPool = healPool;
    }

    public Deque<TrapType> getTrapQueue() {
        return trapQueue;
    }

    public boolean queueTrap(TrapType trap) {
        if (trapQueue.size() >= MAX_QUEUED_TRAPS) {
            return false;
        }
        trapQueue.addLast(trap);
        return true;
    }

    public TrapType pollTrap() {
        return trapQueue.pollFirst();
    }

    public void reset() {
        forgeTier = 0;
        sharpenedLevel = 0;
        reinforcedLevel = 0;
        healPool = false;
        trapQueue.clear();
    }

    public static int forgeCost(int currentTier) {
        return switch (currentTier) {
            case 0 -> 4; // iron, tier 1
            case 1 -> 8; // gold, tier 2 -- cost paid in gold from here on
            default -> Integer.MAX_VALUE;
        };
    }

    public static int sharpenedCost(int currentLevel) {
        return 4 + currentLevel * 4; // diamonds
    }

    public static int reinforcedCost(int currentLevel) {
        return 2 + currentLevel * 2; // diamonds
    }

    public static final int TRAP_COST_DIAMONDS = 1;
    public static final int HEAL_POOL_COST_DIAMONDS = 3;
}
