package com.fod.system.achievement;

import com.fod.entity.Player;
import com.fod.system.event.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 成就系统 - 观察者模式 + 事件驱动
 * <p>
 * 通过监听事件总线上的游戏事件来检测成就达成条件
 * 支持条件组合（AND逻辑）、进度追踪、一键领取奖励
 */
public class AchievementSystem {

    private static final Logger log = LoggerFactory.getLogger(AchievementSystem.class);
    private static final EventBus eventBus = EventBus.getInstance();

    private final Map<String, Achievement> achievementDefs = new LinkedHashMap<>();
    private final Set<String> unlockedAchievements = ConcurrentHashMap.newKeySet();
    private final Player player;

    public AchievementSystem(Player player) {
        this.player = player;
        registerAchievements();
        registerEventListeners();
        log.info("成就系统初始化完成，共 {} 个成就", achievementDefs.size());
    }

    private void registerAchievements() {
        // 战斗类成就
        register(new Achievement("first_kill", "初次猎杀", "击败第一个敌人",
                Achievement.Category.COMBAT, "击败任意1个怪物", 10, null));
        register(new Achievement("slayer_10", "初级猎手", "击败10个敌人",
                Achievement.Category.COMBAT, "击败10个怪物", 50, null));
        register(new Achievement("slayer_50", "屠戮者", "击败50个敌人",
                Achievement.Category.COMBAT, "击败50个怪物", 200, null));
        register(new Achievement("slayer_100", "万人斩", "击败100个敌人",
                Achievement.Category.COMBAT, "击败100个怪物", 500, "Legendary Sword"));

        // 探索类成就
        register(new Achievement("explorer", "探索者", "访问过所有场景",
                Achievement.Category.EXPLORE, "解锁全部地图区域", 100, null));
        register(new Achievement("treasure_hunter", "寻宝者", "收集10种不同物品",
                Achievement.Category.COLLECTION, "收集10种不同物品", 50, "Treasure Map"));

        // 等级类成就
        register(new Achievement("level_5", "冒险新手", "达到5级",
                Achievement.Category.STORY, "角色升到5级", 30, null));
        register(new Achievement("level_10", "资深冒险家", "达到10级",
                Achievement.Category.STORY, "角色升到10级", 100, "Amulet of Power"));
        register(new Achievement("level_20", "传奇英雄", "达到20级",
                Achievement.Category.STORY, "角色升到20级", 500, "Hero's Crown"));

        // 金资类成就
        register(new Achievement("wealthy", "小有积蓄", "拥有500金币",
                Achievement.Category.COLLECTION, "累积500金币", 20, null));
        register(new Achievement("rich", "富甲一方", "拥有5000金币",
                Achievement.Category.COLLECTION, "累积5000金币", 200, "Golden Armor"));

        // 隐藏/特殊成就
        register(new Achievement("lucky", "幸运儿", "触发10次暴击",
                Achievement.Category.SECRET, "累计10次暴击", 100, "Lucky Charm"));
        register(new Achievement("survivor", "命不该绝", "战斗中生命值降到1点并存活",
                Achievement.Category.SECRET, "生命值降至1存活", 200, null));
    }

    private void register(Achievement achievement) {
        achievementDefs.put(achievement.getId(), achievement);
    }

    private void registerEventListeners() {
        // 监听击杀事件
        eventBus.register(GameEvent.EventType.MONSTER_KILLED, event -> {
            int totalKills = player.getTotalKills();
            checkAndUnlock("first_kill", totalKills >= 1);
            checkAndUnlock("slayer_10", totalKills >= 10);
            checkAndUnlock("slayer_50", totalKills >= 50);
            checkAndUnlock("slayer_100", totalKills >= 100);
        });

        // 监听升级事件
        eventBus.register(GameEvent.EventType.PLAYER_LEVEL_UP, event -> {
            int level = player.getLevel();
            checkAndUnlock("level_5", level >= 5);
            checkAndUnlock("level_10", level >= 10);
            checkAndUnlock("level_20", level >= 20);
        });

        // 监听暴击事件
        eventBus.register(GameEvent.EventType.CRITICAL_HIT, event -> {
            // 简化：暴击次数通过event计数器跟踪
            // 实际需要额外计数器，这里展示设计思路
        });

        // 监听采集事件
        eventBus.register(GameEvent.EventType.ITEM_FOUND, event -> {
            int uniqueItems = (int) player.getInventory().stream()
                    .map(item -> item.getName()).distinct().count();
            checkAndUnlock("treasure_hunter", uniqueItems >= 10);
        });
    }

    private void checkAndUnlock(String achievementId, boolean conditionMet) {
        if (conditionMet && !unlockedAchievements.contains(achievementId)) {
            Achievement achievement = achievementDefs.get(achievementId);
            if (achievement != null) {
                unlockAchievement(achievement);
            }
        }
    }

    private void unlockAchievement(Achievement achievement) {
        unlockedAchievements.add(achievement.getId());

        // 发奖
        player.addGold(achievement.getRewardGold());

        eventBus.publish(new GameEvent(GameEvent.EventType.ACHIEVEMENT_UNLOCKED,
                "AchievementSystem") {
            @Override
            public String toString() {
                return super.toString() + ":" + achievement.getName();
            }
        });

        log.info("🏆 成就解锁: {} - {}", achievement.getName(), achievement.getDescription());
    }

    public Set<String> getUnlockedAchievements() { return unlockedAchievements; }

    public List<Achievement> getAllAchievements() {
        return new ArrayList<>(achievementDefs.values());
    }

    public Collection<Achievement> getUnlockedAchievementDetails() {
        List<Achievement> result = new ArrayList<>();
        for (String id : unlockedAchievements) {
            Achievement a = achievementDefs.get(id);
            if (a != null) result.add(a);
        }
        return result;
    }

    public int getUnlockCount() { return unlockedAchievements.size(); }
    public int getTotalCount() { return achievementDefs.size(); }
    public double getProgress() {
        return (double) unlockedAchievements.size() / achievementDefs.size();
    }
}
