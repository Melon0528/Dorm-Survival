package com.zombiedorm.model;

public enum InfectionStage {
    NONE("健康", "无感染症状"),
    INCUBATION("潜伏期", "无明显症状，尚未察觉"),
    FEVER("发烧", "行动力下降"),
    WORSENING("恶化", "战斗能力下降"),
    ZOMBIE("尸变", "已成为丧尸，会攻击宿舍成员");

    private final String displayName;
    private final String description;

    InfectionStage(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public InfectionStage next() {
        return switch (this) {
            case NONE -> INCUBATION;
            case INCUBATION -> FEVER;
            case FEVER -> WORSENING;
            case WORSENING -> ZOMBIE;
            case ZOMBIE -> ZOMBIE;
        };
    }
}
