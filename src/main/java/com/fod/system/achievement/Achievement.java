package com.fod.system.achievement;

/**
 * 成就定义 - 不可变对象
 */
public class Achievement {

    public enum Category {
        COMBAT,     // 战斗
        EXPLORE,    // 探索
        COLLECTION, // 收集
        STORY,      // 剧情
        SECRET      // 隐藏
    }

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final String condition;     // 达成条件描述
    private final int rewardGold;       // 奖励金币
    private final String rewardItem;    // 奖励物品

    public Achievement(String id, String name, String description,
                       Category category, String condition,
                       int rewardGold, String rewardItem) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.condition = condition;
        this.rewardGold = rewardGold;
        this.rewardItem = rewardItem;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public String getCondition() { return condition; }
    public int getRewardGold() { return rewardGold; }
    public String getRewardItem() { return rewardItem; }

    @Override
    public String toString() {
        return "[" + category + "] " + name + " - " + description;
    }
}
