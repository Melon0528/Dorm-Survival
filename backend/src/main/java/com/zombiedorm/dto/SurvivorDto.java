package com.zombiedorm.dto;

import com.zombiedorm.model.Survivor;

public class SurvivorDto {

    private String id;
    private String name;
    private String role;
    private String roleDisplayName;
    private String trait;
    private int stamina;
    private int intelligence;
    private int combat;
    private int effectiveStamina;
    private int effectiveCombat;
    private int health;
    private int maxHealth;
    private String infectionStage;
    private String infectionDescription;
    private boolean alive;
    private boolean inDorm;
    private String statusMessage;
    private int hungerDays;
    private int thirstDays;
    private String hungerStatus;
    private String thirstStatus;

    public static SurvivorDto from(Survivor survivor) {
        SurvivorDto dto = new SurvivorDto();
        dto.id = survivor.getId();
        dto.name = survivor.getName();
        dto.role = survivor.getRole().name();
        dto.roleDisplayName = survivor.getRole().getDisplayName();
        dto.trait = survivor.getRole().getTrait();
        dto.stamina = survivor.getStamina();
        dto.intelligence = survivor.getIntelligence();
        dto.combat = survivor.getCombat();
        dto.effectiveStamina = survivor.getEffectiveStamina();
        dto.effectiveCombat = survivor.getEffectiveCombat();
        dto.health = survivor.getHealth();
        dto.maxHealth = survivor.getMaxHealth();
        dto.infectionStage = survivor.getInfectionStage().getDisplayName();
        dto.infectionDescription = survivor.getInfectionStage().getDescription();
        dto.alive = survivor.isAlive();
        dto.inDorm = survivor.isInDorm();
        dto.statusMessage = survivor.getStatusMessage();
        dto.hungerDays = survivor.getHungerDays();
        dto.thirstDays = survivor.getThirstDays();
        dto.hungerStatus = statusLabel(survivor.getHungerDays(), "饱腹", "饥饿", "极度饥饿");
        dto.thirstStatus = statusLabel(survivor.getThirstDays(), "水分充足", "口渴", "严重脱水");
        return dto;
    }

    private static String statusLabel(int days, String ok, String warning, String danger) {
        if (days <= 0) {
            return ok;
        }
        if (days == 1) {
            return warning + " 1 天";
        }
        return danger + " " + days + " 天";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getRoleDisplayName() { return roleDisplayName; }
    public String getTrait() { return trait; }
    public int getStamina() { return stamina; }
    public int getIntelligence() { return intelligence; }
    public int getCombat() { return combat; }
    public int getEffectiveStamina() { return effectiveStamina; }
    public int getEffectiveCombat() { return effectiveCombat; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public String getInfectionStage() { return infectionStage; }
    public String getInfectionDescription() { return infectionDescription; }
    public boolean isAlive() { return alive; }
    public boolean isInDorm() { return inDorm; }
    public String getStatusMessage() { return statusMessage; }
    public int getHungerDays() { return hungerDays; }
    public int getThirstDays() { return thirstDays; }
    public String getHungerStatus() { return hungerStatus; }
    public String getThirstStatus() { return thirstStatus; }
}
