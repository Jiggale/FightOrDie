Fight Or Die/
├── src/main/java/com/fod/
│   ├── entity/       ← 已有的业务逻辑
│   ├── system/       ← 已有的引擎
│   └── ui/           ← 新增JavaFX界面
│       ├── MainWindow.fxml
│       ├── GameController.java
│       └── CombatScene.fxml
package com.fod.config;

import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 游戏全局配置（单例模式）
 * 使用 properties 文件外部化配置，支持热加载
 */
public class GameConfig {

    private static final Logger log = LoggerFactory.getLogger(GameConfig.class);
    private static volatile GameConfig instance;
    private final Properties props = new Properties();

    private static final String CONFIG_FILE = "/game.properties";

    // 配置键常量
    public static final String KEY_PLAYER_INIT_HEALTH = "player.init.health";
    public static final String KEY_PLAYER_INIT_ATTACK = "player.init.attack";
    public static final String KEY_PLAYER_INIT_DEFENSE = "player.init.defense";
    public static final String KEY_EXP_PER_LEVEL = "exp.per.level";
    public static final String KEY_ENCOUNTER_RATE = "encounter.rate";
    public static final String KEY_MAX_INVENTORY_SIZE = "inventory.max.size";
    public static final String KEY_SAVE_FILE_PATH = "save.file.path";
    public static final String KEY_COMBAT_CRIT_CHANCE = "combat.crit.chance";
    public static final String KEY_COMBAT_CRIT_MULTIPLIER = "combat.crit.multiplier";
    public static final String KEY_COMBAT_DODGE_CHANCE = "combat.dodge.chance";
    public static final String KEY_EVENT_BUS_THREAD_POOL = "eventbus.threadpool.size";

    private GameConfig() {
        load();
    }

    public static GameConfig getInstance() {
        if (instance == null) {
            synchronized (GameConfig.class) {
                if (instance == null) {
                    instance = new GameConfig();
                }
            }
        }
        return instance;
    }

    private void load() {
        try (InputStream is = getClass().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
                log.info("游戏配置加载成功: {}", CONFIG_FILE);
            } else {
                log.warn("未找到配置文件 {}，使用默认配置", CONFIG_FILE);
            }
        } catch (Exception e) {
            log.error("加载配置文件失败", e);
        }
    }

    public int getInt(String key, int defaultValue) {
        String val = props.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            log.warn("配置键 {} 的值 {} 不是有效整数，使用默认值 {}", key, val, defaultValue);
            return defaultValue;
        }
    }

    public double getDouble(String key, double defaultValue) {
        String val = props.getProperty(key);
        if (val == null) return defaultValue;
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            log.warn("配置键 {} 的值 {} 不是有效浮点数，使用默认值 {}", key, val, defaultValue);
            return defaultValue;
        }
    }

    public String getString(String key, String defaultValue) {
        String val = props.getProperty(key);
        return val != null ? val.trim() : defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String val = props.getProperty(key);
        return val != null ? Boolean.parseBoolean(val.trim()) : defaultValue;
    }

    /** 热加载配置 */
    public void reload() {
        props.clear();
        load();
        log.info("游戏配置已热加载");
    }
}
