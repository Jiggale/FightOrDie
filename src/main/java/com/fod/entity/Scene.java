package com.fod.entity;

import java.util.*;

/**
 * 场景/地点实体 - 支持NPC、隐藏区域、条件触发等高级功能
 */
public class Scene {

    public enum SceneType {
        FOREST, CAVE, CASTLE, TOWN, DUNGEON, BOSS_ROOM
    }

    private final String id;
    private final String name;
    private final String description;
    private final SceneType type;
    private final List<Item> items;
    private final List<Monster> monsters;
    private final List<String> questTriggers;
    private final Map<String, Scene> exits;          // 出口映射
    private final List<Scene> hiddenScenes;           // 隐藏场景
    private final Set<String> requiredItems;          // 进入所需物品
    private final int minLevel;                       // 最低进入等级

    private Scene(Builder builder) {
        this.id = UUID.randomUUID().toString();
        this.name = builder.name;
        this.description = builder.description;
        this.type = builder.type;
        this.items = new ArrayList<>(builder.items);
        this.monsters = new ArrayList<>(builder.monsters);
        this.questTriggers = new ArrayList<>(builder.questTriggers);
        this.exits = new HashMap<>(builder.exits);
        this.hiddenScenes = new ArrayList<>(builder.hiddenScenes);
        this.requiredItems = new HashSet<>(builder.requiredItems);
        this.minLevel = builder.minLevel;
    }

    public void addMonster(Monster monster) { monsters.add(monster); }
    public void addItem(Item item) { items.add(item); }
    public void addExit(String direction, Scene scene) { exits.put(direction, scene); }

    public boolean canEnter(Player player) {
        if (player.getLevel() < minLevel) return false;
        return requiredItems.isEmpty() || requiredItems.stream().allMatch(
                req -> player.getInventory().stream().anyMatch(item -> item.getName().equals(req)));
    }

    public static class Builder {
        private String name;
        private String description;
        private SceneType type = SceneType.FOREST;
        private List<Item> items = new ArrayList<>();
        private List<Monster> monsters = new ArrayList<>();
        private List<String> questTriggers = new ArrayList<>();
        private Map<String, Scene> exits = new HashMap<>();
        private List<Scene> hiddenScenes = new ArrayList<>();
        private Set<String> requiredItems = new HashSet<>();
        private int minLevel = 1;

        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String desc) { this.description = desc; return this; }
        public Builder type(SceneType type) { this.type = type; return this; }
        public Builder items(List<Item> items) { this.items = items; return this; }
        public Builder monsters(List<Monster> monsters) { this.monsters = monsters; return this; }
        public Builder questTriggers(List<String> triggers) { this.questTriggers = triggers; return this; }
        public Builder exits(Map<String, Scene> exits) { this.exits = exits; return this; }
        public Builder hiddenScenes(List<Scene> scenes) { this.hiddenScenes = scenes; return this; }
        public Builder requiredItems(Set<String> items) { this.requiredItems = items; return this; }
        public Builder minLevel(int level) { this.minLevel = level; return this; }

        public Scene build() {
            Objects.requireNonNull(name, "场景名不能为空");
            return new Scene(this);
        }
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public SceneType getType() { return type; }
    public List<Item> getItems() { return items; }
    public List<Monster> getMonsters() { return monsters; }
    public List<String> getQuestTriggers() { return questTriggers; }
    public Map<String, Scene> getExits() { return exits; }
    public List<Scene> getHiddenScenes() { return hiddenScenes; }
    public int getMinLevel() { return minLevel; }
}
