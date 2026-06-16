package com.zombiedorm.model;

public enum BookPage {
    SETTLEMENT(1, "昨日结算", "回顾上一日的资源消耗与生存状况"),
    RATION(2, "口粮分配", "查看成员状态，决定给谁食物和水"),
    EXPLORATION(3, "外出搜刮", "选择携带特殊道具的队员探索校园建筑"),
    EVENT(4, "宿舍事件", "处理今日宿舍内的突发状况");

    private final int pageNumber;
    private final String displayName;
    private final String description;

    BookPage(int pageNumber, String displayName, String description) {
        this.pageNumber = pageNumber;
        this.displayName = displayName;
        this.description = description;
    }

    public int getPageNumber() { return pageNumber; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    public BookPage next() {
        return switch (this) {
            case SETTLEMENT -> RATION;
            case RATION -> EXPLORATION;
            case EXPLORATION -> EVENT;
            case EVENT -> SETTLEMENT;
        };
    }

    public BookPage previous() {
        return switch (this) {
            case SETTLEMENT -> EVENT;
            case RATION -> SETTLEMENT;
            case EXPLORATION -> RATION;
            case EVENT -> EXPLORATION;
        };
    }
}
