package com.zombiedorm.model;

public enum CharacterRole {
    PROGRAMMER("程序员", "智力高，可修复设备，破解电子门锁"),
    ATHLETE("体育生", "体力高，战斗能力强"),
    SCHOLAR("学霸", "研究病毒，制作药品"),
    SOCIALITE("社牛", "招募幸存者成功率高，谈判能力强");

    private final String displayName;
    private final String trait;

    CharacterRole(String displayName, String trait) {
        this.displayName = displayName;
        this.trait = trait;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTrait() {
        return trait;
    }
}
