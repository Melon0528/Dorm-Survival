package com.zombiedorm.model;

public enum CampusLocation {
    DORM("宿舍楼", "安全，资源少", 1, 0, 0, 0),
    CANTEEN("食堂", "食物丰富，丧尸较多", 3, 3, 1, 1),
    SUPERMARKET("超市", "综合资源丰富，高风险", 4, 4, 2, 3),
    INFIRMARY("医务室", "药品资源", 2, 1, 3, 2),
    LIBRARY("图书馆", "研究资料", 2, 0, 2, 2),
    GYM("体育馆", "幸存者聚集地", 3, 2, 1, 2),
    LAB("实验楼", "病毒研究线索", 4, 1, 2, 3),
    ADMIN("行政楼", "主线剧情地点", 3, 2, 3, 3);

    private final String displayName;
    private final String trait;
    private final int danger;
    private final int foodLoot;
    private final int waterLoot;
    private final int searchDays;

    CampusLocation(String displayName, String trait, int danger, int foodLoot, int waterLoot, int searchDays) {
        this.displayName = displayName;
        this.trait = trait;
        this.danger = danger;
        this.foodLoot = foodLoot;
        this.waterLoot = waterLoot;
        this.searchDays = searchDays;
    }

    public String getDisplayName() { return displayName; }
    public String getTrait() { return trait; }
    public int getDanger() { return danger; }
    public int getFoodLoot() { return foodLoot; }
    public int getWaterLoot() { return waterLoot; }
    public int getSearchDays() { return searchDays; }
}
