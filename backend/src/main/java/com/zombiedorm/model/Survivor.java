package com.zombiedorm.model;

import java.util.List;
import java.util.Random;
import java.util.UUID;

public class Survivor {

    private static final Random RANDOM = new Random();
    private static final List<String> RECRUIT_NAMES = List.of(
            "小周", "阿宁", "老秦", "小孟", "阿岚", "小许", "大彭", "小顾", "阿陶", "小沈"
    );

    private String id;
    private String name;
    private CharacterRole role;
    private int stamina;
    private int intelligence;
    private int combat;
    private int health;
    private int maxHealth;
    private InfectionStage infectionStage;
    private boolean alive;
    private boolean inDorm;
    private String statusMessage;
    private int hungerDays;
    private int thirstDays;

    public Survivor() {
    }

    public static Survivor createDefault(CharacterRole role, String name) {
        int stamina;
        int intelligence;
        int combat;

        switch (role) {
            case PROGRAMMER -> {
                stamina = 50;
                intelligence = 90;
                combat = 30;
            }
            case ATHLETE -> {
                stamina = 90;
                intelligence = 40;
                combat = 85;
            }
            case SCHOLAR -> {
                stamina = 45;
                intelligence = 95;
                combat = 20;
            }
            case SOCIALITE -> {
                stamina = 60;
                intelligence = 70;
                combat = 50;
            }
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        }

        Survivor survivor = new Survivor();
        survivor.id = role.name();
        survivor.name = name;
        survivor.role = role;
        survivor.stamina = stamina;
        survivor.intelligence = intelligence;
        survivor.combat = combat;
        survivor.health = 100;
        survivor.maxHealth = 100;
        survivor.infectionStage = InfectionStage.NONE;
        survivor.alive = true;
        survivor.inDorm = true;
        survivor.statusMessage = "状态良好";
        survivor.hungerDays = 0;
        survivor.thirstDays = 0;
        return survivor;
    }

    public static Survivor createRecruit() {
        CharacterRole[] roles = CharacterRole.values();
        CharacterRole role = roles[RANDOM.nextInt(roles.length)];
        String name = RECRUIT_NAMES.get(RANDOM.nextInt(RECRUIT_NAMES.size())) + (RANDOM.nextInt(90) + 10);

        Survivor survivor = new Survivor();
        survivor.id = "recruit-" + UUID.randomUUID();
        survivor.name = name;
        survivor.role = role;
        survivor.stamina = randomStat(role == CharacterRole.ATHLETE ? 66 : 42, role == CharacterRole.ATHLETE ? 96 : 82);
        survivor.intelligence = randomStat(
                role == CharacterRole.PROGRAMMER || role == CharacterRole.SCHOLAR ? 66 : 36,
                role == CharacterRole.PROGRAMMER || role == CharacterRole.SCHOLAR ? 98 : 78
        );
        survivor.combat = randomStat(role == CharacterRole.ATHLETE ? 66 : 28, role == CharacterRole.ATHLETE ? 96 : 76);
        survivor.health = randomStat(62, 100);
        survivor.maxHealth = 100;
        survivor.infectionStage = RANDOM.nextInt(100) < 12 ? InfectionStage.INCUBATION : InfectionStage.NONE;
        survivor.alive = true;
        survivor.inDorm = true;
        survivor.statusMessage = "刚被收留，仍有些紧张";
        survivor.hungerDays = 0;
        survivor.thirstDays = 0;
        return survivor;
    }

    private static int randomStat(int min, int max) {
        return min + RANDOM.nextInt(max - min + 1);
    }

    public int getEffectiveStamina() {
        if (!alive) {
            return 0;
        }
        return switch (infectionStage) {
            case FEVER -> (int) (stamina * 0.7);
            case WORSENING, ZOMBIE -> (int) (stamina * 0.5);
            default -> stamina;
        };
    }

    public int getEffectiveCombat() {
        if (!alive) {
            return 0;
        }
        return switch (infectionStage) {
            case WORSENING -> (int) (combat * 0.6);
            case ZOMBIE -> 0;
            default -> combat;
        };
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public CharacterRole getRole() { return role; }
    public void setRole(CharacterRole role) { this.role = role; }
    public int getStamina() { return stamina; }
    public void setStamina(int stamina) { this.stamina = stamina; }
    public int getIntelligence() { return intelligence; }
    public void setIntelligence(int intelligence) { this.intelligence = intelligence; }
    public int getCombat() { return combat; }
    public void setCombat(int combat) { this.combat = combat; }
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    public int getMaxHealth() { return maxHealth; }
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }
    public InfectionStage getInfectionStage() { return infectionStage; }
    public void setInfectionStage(InfectionStage infectionStage) { this.infectionStage = infectionStage; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public boolean isInDorm() { return inDorm; }
    public void setInDorm(boolean inDorm) { this.inDorm = inDorm; }
    public String getStatusMessage() { return statusMessage; }
    public void setStatusMessage(String statusMessage) { this.statusMessage = statusMessage; }
    public int getHungerDays() { return hungerDays; }
    public void setHungerDays(int hungerDays) { this.hungerDays = hungerDays; }
    public int getThirstDays() { return thirstDays; }
    public void setThirstDays(int thirstDays) { this.thirstDays = thirstDays; }
}
