package com.fod.system.factory;

import com.fod.entity.*;

/**
 * 实体工厂 - 工厂模式
 * <p>
 * 统一管理所有游戏实体的创建，确保实体构建一致性
 * 支持通过配置文件动态调整属性
 */
public class EntityFactory {

    private EntityFactory() {}

    // ==================== 玩家 ====================

    public static Player createDefaultPlayer(String name) {
        return new Player.Builder()
                .name(name)
                .health(100)
                .attack(10)
                .defense(5)
                .level(1)
                .build();
    }

    // ==================== 怪物 ====================

    public static Monster createGoblin() {
        return new Monster.Builder()
                .name("哥布林")
                .health(30).attack(5).defense(2)
                .level(1).exp(20).gold(10)
                .aiType(Monster.AIType.AGGRESSIVE)
                .addDropItem(new DropItem(Item.createPotion("小型药水", 15, Item.Rarity.COMMON, 5), 0.3))
                .addTag("humanoid")
                .build();
    }

    public static Monster createCaveSpider() {
        return new Monster.Builder()
                .name("洞穴蜘蛛")
                .health(40).attack(8).defense(3)
                .level(2).exp(30).gold(20)
                .aiType(Monster.AIType.GUARD)
                .addDropItem(new DropItem(Item.createPotion("中型药水", 30, Item.Rarity.UNCOMMON, 10), 0.2))
                .addTag("beast")
                .build();
    }

    public static Monster createSkeleton() {
        return new Monster.Builder()
                .name("骷髅战士")
                .health(50).attack(10).defense(4)
                .level(3).exp(40).gold(30)
                .aiType(Monster.AIType.DEFENSIVE)
                .addDropItem(new DropItem(
                        new Equipment.Builder()
                                .name("铁骨剑").description("骷髅掉落的武器")
                                .slot(Equipment.Slot.WEAPON).rarity(Item.Rarity.UNCOMMON)
                                .attackBonus(5).value(30).build(), 0.15))
                .addTag("undead")
                .build();
    }

    public static Monster createBossDragon() {
        return new Monster.Builder()
                .name("远古巨龙")
                .health(200).attack(20).defense(10)
                .level(10).exp(500).gold(300)
                .aiType(Monster.AIType.BOSS)
                .addDropItem(new DropItem(
                        new Equipment.Builder()
                                .name("龙鳞甲").description("由远古巨龙鳞片制成的铠甲")
                                .slot(Equipment.Slot.ARMOR).rarity(Item.Rarity.LEGENDARY)
                                .defenseBonus(20).requiredLevel(8).value(500).build(), 0.5))
                .addTag("boss").addTag("dragon")
                .build();
    }

    // ==================== 物品 ====================

    public static Item createHealthPotion() {
        return Item.createPotion("生命药水", 30, Item.Rarity.COMMON, 10);
    }

    public static Item createLargeHealthPotion() {
        return Item.createPotion("大型生命药水", 60, Item.Rarity.UNCOMMON, 25);
    }

    public static Item createMegaHealthPotion() {
        return Item.createPotion("超级生命药水", 100, Item.Rarity.RARE, 50);
    }

    public static Item createAmuletOfLuck() {
        return new Item.Builder()
                .name("幸运护符").description("佩戴后增加暴击概率")
                .rarity(Item.Rarity.RARE).type(Item.ItemType.KEY_ITEM)
                .value(100)
                .build();
    }

    // ==================== 装备 ====================

    public static Equipment createIronSword() {
        return new Equipment.Builder()
                .name("铁剑").description("一把普通的铁剑")
                .slot(Equipment.Slot.WEAPON).rarity(Item.Rarity.COMMON)
                .attackBonus(3).value(15)
                .build();
    }

    public static Equipment createSteelSword() {
        return new Equipment.Builder()
                .name("钢剑").description("精钢打造的利剑")
                .slot(Equipment.Slot.WEAPON).rarity(Item.Rarity.UNCOMMON)
                .attackBonus(8).requiredLevel(3).value(50)
                .build();
    }

    public static Equipment createLeatherArmor() {
        return new Equipment.Builder()
                .name("皮甲").description("轻便的皮革护甲")
                .slot(Equipment.Slot.ARMOR).rarity(Item.Rarity.COMMON)
                .defenseBonus(5).value(20)
                .build();
    }

    public static Equipment createIronShield() {
        return new Equipment.Builder()
                .name("铁盾").description("坚固的铁制盾牌")
                .slot(Equipment.Slot.ARMOR).rarity(Item.Rarity.COMMON)
                .defenseBonus(8).value(30)
                .build();
    }

    // ==================== 场景 ====================

    public static Scene createForest() {
        Scene forest = new Scene.Builder()
                .name("森林").description("🌲 一片神秘的古老森林，树影婆娑，充满了未知的危险与机遇。")
                .type(Scene.SceneType.FOREST)
                .monsters(java.util.List.of(createGoblin()))
                .questTriggers(java.util.List.of("在森林深处，受伤的精灵请求你帮忙寻找被偷走的魔法水晶。"))
                .minLevel(1)
                .build();
        forest.addItem(createHealthPotion());
        return forest;
    }

    public static Scene createCave() {
        Scene cave = new Scene.Builder()
                .name("洞穴").description("🕳️ 阴暗潮湿的洞穴，水滴声回荡在黑暗之中，似乎有潜伏的生物在注视着你。")
                .type(Scene.SceneType.CAVE)
                .monsters(java.util.List.of(createCaveSpider()))
                .questTriggers(java.util.List.of("洞穴深处传来神秘的呼唤，似乎隐藏着上古宝藏的秘密。"))
                .minLevel(2)
                .build();
        cave.addItem(createLargeHealthPotion());
        return cave;
    }

    public static Scene createCastle() {
        Scene castle = new Scene.Builder()
                .name("城堡").description("🏰 巍峨的古老城堡笼罩在阴云之中，城墙上的旗帜已褪色，空气中弥漫着诅咒的气息。")
                .type(Scene.SceneType.CASTLE)
                .monsters(java.util.List.of(createSkeleton()))
                .questTriggers(java.util.List.of("城堡中沉睡着一个千年的诅咒，需要真正的勇者来解除。"))
                .minLevel(3)
                .build();
        castle.addItem(createMegaHealthPotion());
        return castle;
    }

    public static Scene createDragonLair() {
        return new Scene.Builder()
                .name("龙巢").description("🐉 炽热的岩浆在脚下流淌，巨龙的咆哮震耳欲聋，这片区域的霸主就在前方。")
                .type(Scene.SceneType.BOSS_ROOM)
                .monsters(java.util.List.of(createBossDragon()))
                .minLevel(8)
                .build();
    }
}
