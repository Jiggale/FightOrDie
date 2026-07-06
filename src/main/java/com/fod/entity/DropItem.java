package com.fod.entity;

/**
 * 怪物掉落物品条目 - 包含掉落概率
 * 使用Object基类，支持掉落任意类型（Item或Equipment）
 */
public class DropItem {

    private final Object item;       // 掉落物（Item或Equipment）
    private final double chance;     // 0.0 ~ 1.0
    private final String category;   // 物品分类：item / equipment

    public DropItem(Object item, double chance) {
        this.item = item;
        this.chance = Math.min(Math.max(chance, 0.0), 1.0);
        this.category = item instanceof Equipment ? "equipment" : "item";
    }

    /** 类型安全的获取 - 物品 */
    public Item asItem() {
        return item instanceof Item ? (Item) item : null;
    }

    /** 类型安全的获取 - 装备 */
    public Equipment asEquipment() {
        return item instanceof Equipment ? (Equipment) item : null;
    }

    public Object getRaw() { return item; }
    public String getCategory() { return category; }
    public double getChance() { return chance; }

    /** 物品名称（用于显示） */
    public String getDisplayName() {
        if (item instanceof Item) return ((Item) item).getName();
        if (item instanceof Equipment) return ((Equipment) item).getName();
        return "未知物品";
    }
}
