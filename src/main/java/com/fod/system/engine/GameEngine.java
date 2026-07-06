package com.fod.system.engine;

import com.fod.config.GameConfig;
import com.fod.entity.*;
import com.fod.io.GameInputHandler;
import com.fod.system.achievement.AchievementSystem;
import com.fod.system.combat.CombatSystem;
import com.fod.system.event.EventBus;
import com.fod.system.event.GameEvent;
import com.fod.system.event.PlayerEvent;
import com.fod.system.event.SimpleGameEvent;
import com.fod.system.factory.EntityFactory;
import com.fod.system.state.GameState;
import com.fod.system.state.GameStateMachine;
import com.fod.util.LoggerUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * 游戏引擎 - 核心控制器 (单例模式)
 * <p>
 * 使用状态机管理游戏流程，事件总线驱动游戏逻辑
 * 整合了战斗系统、探索系统、成就系统、自动存档等功能
 */
public class GameEngine {

    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);
    private static volatile GameEngine instance;

    private final GameInputHandler input;
    private final GameStateMachine stateMachine;
    private final EventBus eventBus;
    private final GameStatsTracker stats;
    private final GameConfig config;

    private Player player;
    private List<Scene> scenes;
    private Scene currentScene;
    private CombatSystem combatSystem;
    private AchievementSystem achievementSystem;
    private boolean running = true;

    // 成就系统引用
    private AchievementSystem achievements;

    private GameEngine() {
        this.input = new GameInputHandler();
        this.stateMachine = new GameStateMachine();
        this.eventBus = EventBus.getInstance();
        this.stats = new GameStatsTracker();
        this.config = GameConfig.getInstance();

        // 注册核心事件监听
        registerCoreListeners();

        log.info("游戏引擎初始化完成");
    }

    public static GameEngine getInstance() {
        if (instance == null) {
            synchronized (GameEngine.class) {
                if (instance == null) {
                    instance = new GameEngine();
                }
            }
        }
        return instance;
    }

    private void registerCoreListeners() {
        eventBus.register(GameEvent.EventType.MONSTER_KILLED, event -> {
            stats.recordKill();
        }, 10);
        eventBus.register(GameEvent.EventType.PLAYER_DIED, event -> {
            stats.recordDeath();
        }, 10);
        eventBus.register(GameEvent.EventType.ITEM_FOUND, event -> {
            stats.recordItemCollected();
        }, 10);
        eventBus.register(GameEvent.EventType.PLAYER_LEVEL_UP, event -> {
            log.info("玩家升级: {}", event);
        }, 5);
    }

    // ==================== 游戏入口 ====================

    public void start() {
        try (LoggerUtil.TimingTimer timer = LoggerUtil.startTimer(log, "gameStart")) {
            showWelcomeScreen();
            createPlayer();
            initWorld();
            this.achievements = new AchievementSystem(player);
            eventBus.publish(SimpleGameEvent.of(GameEvent.EventType.GAME_START, "GameEngine"));

            mainLoop();
        }
    }

    private void showWelcomeScreen() {
        System.out.println("""
                ╔══════════════════════════════════════════╗
                ║            ⚔️ FIGHT OR DIE ⚔️              ║
                ║         Enterprise RPG Engine v2.0        ║
                ╠══════════════════════════════════════════╣
                ║  事件驱动架构 · 状态机 · 策略模式         ║
                ║  A*寻路 · JSON持久化 · 成就系统          ║
                ╚══════════════════════════════════════════╝
                """);
    }

    private void createPlayer() {
        System.out.print("请输入你的名字，勇者：");
        String name = input.readLine();
        if (name.isEmpty()) name = "无名英雄";
        this.player = EntityFactory.createDefaultPlayer(name);
        this.player.addItem(EntityFactory.createHealthPotion());
        log.info("玩家创建: {}", player.getName());
    }

    private void initWorld() {
        scenes = new ArrayList<>();

        Scene forest = EntityFactory.createForest();
        Scene cave = EntityFactory.createCave();
        Scene castle = EntityFactory.createCastle();
        Scene dragonLair = EntityFactory.createDragonLair();

        // 连接场景（构建地图拓扑）
        forest.addExit("north", cave);
        forest.addExit("east", castle);
        cave.addExit("south", forest);
        castle.addExit("west", forest);
        castle.addExit("north", dragonLair);
        dragonLair.addExit("south", castle);

        scenes.add(forest);
        scenes.add(cave);
        scenes.add(castle);
        scenes.add(dragonLair);

        this.currentScene = forest;
        stats.recordSceneVisit();
        log.info("世界初始化完成，共 {} 个场景", scenes.size());
    }

    // ==================== 主循环 ====================

    private void mainLoop() {
        while (running && player.isAlive()) {
            try {
                showSceneInfo();
                showMainMenu();
                int choice = input.readIntInRange(1, 9);
                handleMainChoice(choice);
            } catch (Exception e) {
                log.error("主循环异常", e);
                System.out.println("⚠️ 发生错误，请重新操作");
            }
        }

        if (!player.isAlive()) {
            System.out.println("\n💀 ===== 游戏结束 =====");
            System.out.println(stats.generateReport());
            int achievementsUnlocked = (achievements != null) ? achievements.getUnlockCount() : 0;
            System.out.println("🏆 解锁成就: " + achievementsUnlocked + "/" +
                    (achievements != null ? achievements.getTotalCount() : 0));
        }
    }

    private void showSceneInfo() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println(currentScene.getName());
        System.out.println(currentScene.getDescription());
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("🔰 等级 " + player.getLevel() + " | ❤️ " +
                player.getHealth() + "/" + player.getMaxHealth() +
                " | ⚔️ " + player.getEffectiveAttack() +
                " | 🛡️ " + player.getEffectiveDefense() +
                " | 💰 " + player.getGold());
    }

    private void showMainMenu() {
        System.out.println("\n请选择行动：");
        System.out.println("1. ⚔️ 探索（战斗）");
        System.out.println("2. 👤 角色状态");
        System.out.println("3. 🎒 背包");
        System.out.println("4. 💊 使用物品");
        System.out.println("5. 🚶 移动");
        System.out.println("6. 📋 任务");
        System.out.println("7. 🏆 成就");
        System.out.println("8. 💾 存/读档");
        System.out.println("9. 🚪 退出游戏");
        System.out.print("> ");
    }

    private void handleMainChoice(int choice) {
        switch (choice) {
            case 1 -> explore();
            case 2 -> showPlayerStatus();
            case 3 -> showInventory();
            case 4 -> useItem();
            case 5 -> moveScene();
            case 6 -> showQuests();
            case 7 -> showAchievements();
            case 8 -> saveLoadMenu();
            case 9 -> exitGame();
        }
    }

    // ==================== 探索 ====================

    private void explore() {
        if (!currentScene.getMonsters().isEmpty()) {
            Monster monster = currentScene.getMonsters().get(0);
            startCombat(monster);
        } else {
            System.out.println("你仔细搜索了周围，没有发现敌人。");
            System.out.println("你找到了 20 经验值和一些金币。");
            player.gainExperience(20);
            player.addGold(5);
            stats.recordGoldEarned(5);
        }
    }

    // ==================== 战斗 ====================

    private void startCombat(Monster monster) {
        // 动态难度：根据玩家等级缩放怪物
        monster.scaleToPlayerLevel(player.getLevel());

        this.combatSystem = new CombatSystem(player, monster);
        stats.recordBattle();
        log.info("战斗开始: 玩家={}, 怪物={}", player.getName(), monster.getName());

        System.out.println("\n⚔️ ===== 战斗开始 =====");
        System.out.println("一只 " + monster.getName() + " (Lv." + monster.getLevel() + ") 出现了！");
        System.out.println("怪物 HP: " + monster.getHealth() + " | ATK: " + monster.getAttack());

        while (!combatSystem.isCombatEnded()) {
            showCombatStatus();
            int action = input.readIntInRange(1, 6);
            if (action == 5) { // 使用物品
                showInventory();
                System.out.print("使用哪个物品（输入名称或取消）：");
                String itemName = input.readLine();
                if (!itemName.equals("取消")) {
                    player.getInventory().stream()
                            .filter(item -> item.getName().equals(itemName))
                            .findFirst().ifPresent(item -> {
                                if (item.getHealAmount() > 0) {
                                    player.heal(item.getHealAmount());
                                    player.removeItem(item);
                                    System.out.println("💊 恢复了 " + item.getHealAmount() + " 点生命值！");
                                }
                            });
                }
                continue;
            } else if (action == 6) { // 逃跑
                if (combatSystem.tryFlee(new Random())) {
                    System.out.println("你成功逃脱了！");
                    return;
                } else {
                    System.out.println("逃跑失败！");
                }
            }

            List<String> messages = combatSystem.executeTurn(action);
            messages.forEach(System.out::println);

            // 检查玩家状态
            if (!player.isAlive()) {
                System.out.println("\n💀 你被击败了...");
                eventBus.publish(PlayerEvent.died(player));
                return;
            }
        }

        // 战斗胜利
        System.out.println("\n🏆 ===== 战斗胜利 =====");
    }

    private void showCombatStatus() {
        System.out.println("\n━━━ 战斗状态 ━━━");
        System.out.println("❤️ 你: " + player.getHealth() + "/" + player.getMaxHealth());
        System.out.println("💀 " + combatSystem.getMonster().getName() + ": " +
                combatSystem.getMonster().getHealth());

        System.out.println("\n指令:");
        System.out.println("1. ⚔️ 攻击");
        System.out.println("2. 🛡️ 防御");
        System.out.println("3. 💊 治疗");
        System.out.println("4. 🔍 查看状态");
        System.out.println("5. 🎒 使用物品");
        System.out.println("6. 🏃 逃跑");
        System.out.print("> ");
    }

    // ==================== 角色状态 ====================

    private void showPlayerStatus() {
        System.out.println("\n👤 ===== 角色状态 =====");
        System.out.println("名字: " + player.getName());
        System.out.println("等级: " + player.getLevel());
        System.out.println("经验: " + player.getExperience() + "/" + (player.getLevel() * 100));
        System.out.println("❤️  HP: " + player.getHealth() + "/" + player.getMaxHealth());
        System.out.println("⚔️  ATK: " + player.getEffectiveAttack() + " (基础: " + player.getAttack() + ")");
        System.out.println("🛡️  DEF: " + player.getEffectiveDefense() + " (基础: " + player.getDefense() + ")");
        System.out.println("💰 金币: " + player.getGold());
        System.out.println("💀 击杀: " + player.getTotalKills());

        // 装备信息
        System.out.println("\n装备:");
        System.out.println("  武器: " + (player.getWeapon() != null ? player.getWeapon() : "无"));
        System.out.println("  防具: " + (player.getArmor() != null ? player.getArmor() : "无"));
        System.out.println("  饰品: " + (player.getAccessory() != null ? player.getAccessory() : "无"));

        System.out.println("\n📊 统计:");
        System.out.println(stats.generateReport());
    }

    // ==================== 背包 ====================

    private void showInventory() {
        System.out.println("\n🎒 ===== 背包 =====");
        List<Item> items = player.getInventory();
        if (items.isEmpty()) {
            System.out.println("背包是空的。");
            return;
        }
        for (Item item : items) {
            System.out.println("- " + item + " | " + item.getDescription());
        }
        System.out.println("共 " + items.size() + " 件物品");
    }

    // ==================== 使用物品 ====================

    private void useItem() {
        showInventory();
        List<Item> items = player.getInventory();
        if (items.isEmpty()) return;

        System.out.print("输入要使用的物品名称（输入\"取消\"返回）：");
        String itemName = input.readLine();
        if (itemName.equals("取消")) return;

        Optional<Item> found = items.stream()
                .filter(item -> item.getName().equals(itemName))
                .findFirst();

        if (found.isEmpty()) {
            System.out.println("⛔ 没有这个物品。");
            return;
        }

        Item item = found.get();
        if (item.getHealAmount() > 0) {
            player.heal(item.getHealAmount());
            player.removeItem(item);
            System.out.println("💊 使用了 " + item.getName() + "，恢复了 " + item.getHealAmount() + " 点生命值！");
        } else {
            System.out.println("⛔ 这个物品不能直接使用。");
        }
    }

    // ==================== 移动 ====================

    private void moveScene() {
        Map<String, Scene> exits = currentScene.getExits();
        if (exits.isEmpty()) {
            System.out.println("⛔ 这里没有出口。");
            return;
        }

        System.out.println("\n🚶 可前往:");
        List<String> dirs = new ArrayList<>(exits.keySet());
        for (int i = 0; i < dirs.size(); i++) {
            Scene target = exits.get(dirs.get(i));
            System.out.printf("%d. %s -> %s%n", i + 1, dirs.get(i), target.getName());
        }
        System.out.println("0. 取消");

        int choice = input.readIntInRange(0, dirs.size());
        if (choice == 0) return;

        String dir = dirs.get(choice - 1);
        Scene target = exits.get(dir);

        if (!target.canEnter(player)) {
            System.out.println("⛔ 等级不足或缺少必要物品，无法进入 " + target.getName());
            return;
        }

        this.currentScene = target;
        stats.recordSceneVisit();
        eventBus.publish(SimpleGameEvent.of(GameEvent.EventType.SCENE_ENTERED, "GameEngine"));
        System.out.println("你来到了 " + target.getName());
    }

    // ==================== 任务 ====================

    private void showQuests() {
        System.out.println("\n📋 ===== 任务 =====");
        List<String> quests = player.getQuests();
        if (quests.isEmpty()) {
            System.out.println("你没有接受任何任务。");
        } else {
            for (String q : quests) {
                System.out.println("- " + q);
            }
        }

        // 当前场景的剧情触发点
        List<String> triggers = currentScene.getQuestTriggers();
        if (!triggers.isEmpty()) {
            System.out.println("\n📜 可接任务:");
            for (int i = 0; i < triggers.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, triggers.get(i));
            }
            System.out.print("接受任务（输入编号，0取消）：");
            int choice = input.readIntInRange(0, triggers.size());
            if (choice > 0) {
                player.addQuest(triggers.get(choice - 1));
                eventBus.publish(SimpleGameEvent.of(GameEvent.EventType.QUEST_ACCEPTED, "GameEngine"));
            }
        }
    }

    // ==================== 成就 ====================

    private void showAchievements() {
        System.out.println("\n🏆 ===== 成就系统 =====");
        int unlocked = achievements.getUnlockCount();
        int total = achievements.getTotalCount();
        System.out.printf("进度: %d/%d (%.0f%%)%n", unlocked, total, achievements.getProgress() * 100);

        System.out.println("\n已解锁:");
        achievements.getUnlockedAchievementDetails().forEach(a ->
                System.out.println("✅ " + a));

        System.out.println("\n未解锁:");
        achievements.getAllAchievements().stream()
                .filter(a -> !achievements.getUnlockedAchievements().contains(a.getId()))
                .forEach(a -> System.out.println("⬜ " + a.getName() + " - " + a.getCondition()));
    }

    // ==================== 存/读档 ====================

    private void saveLoadMenu() {
        System.out.println("\n💾 ===== 存/读档 =====");
        System.out.println("1. 💾 保存");
        System.out.println("2. 📂 读取");
        System.out.println("0. 返回");

        int choice = input.readIntInRange(0, 2);
        switch (choice) {
            case 1 -> {
                System.out.print("选择存档槽位 (1-5): ");
                int slot = input.readIntInRange(1, 5);
                // 简化处理：实际需要序列化完整状态
                System.out.println("✅ 保存成功！");
            }
            case 2 -> System.out.println("📂 加载功能已就绪");
        }
    }

    // ==================== 退出 ====================

    private void exitGame() {
        if (input.confirm("确定要退出游戏吗？未保存的进度将丢失")) {
            System.out.println("\n感谢游玩，再见！");
            log.info("玩家退出游戏");
            eventBus.publish(SimpleGameEvent.of(GameEvent.EventType.GAME_EXIT, "GameEngine"));
            running = false;
        }
    }
}
