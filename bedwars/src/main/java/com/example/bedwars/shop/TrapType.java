package com.example.bedwars.shop;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public enum TrapType {

    ALARM("It's a Trap!", "Reveals and announces intruders.", new PotionEffect(PotionEffectType.GLOWING, 100, 0)),
    SPEED_DOWN("Counter-Offensive Trap", "Slows intruders down.", new PotionEffect(PotionEffectType.SLOW, 200, 1)),
    BLINDNESS("Miner Fatigue Trap", "Blinds and slows mining of intruders.",
            new PotionEffect(PotionEffectType.SLOW_DIGGING, 200, 1)),
    ITS_A_TRAP("It's a Trap! (Blindness)", "Blinds intruders.", new PotionEffect(PotionEffectType.BLINDNESS, 100, 0));

    private final String displayName;
    private final String description;
    private final PotionEffect effect;

    TrapType(String displayName, String description, PotionEffect effect) {
        this.displayName = displayName;
        this.description = description;
        this.effect = effect;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public PotionEffect getEffect() {
        return effect;
    }
}
