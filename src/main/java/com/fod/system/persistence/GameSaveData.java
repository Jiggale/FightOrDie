package com.fod.system.persistence;

import com.fod.entity.*;
import com.fod.entity.Item;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 游戏存档数据模型 - 用于JSON序列化
 */
public class GameSaveData {

    private String saveName;
    private LocalDateTime savedAt;
    private String gameVersion = "2.0.0";

    // 玩家数据
    private String playerName;
    private int health;
    private int maxHealth;
    private int attack;
    private int defense;
    private int level;
    private int experience;
    private int gold;
    private String currentSceneId;
    private List<String> inventoryItems;
    private List<String> quests;
    private Map<String, Integer> killCount;
    private int totalKills;
    private int playTimeSeconds;

    // 统计指标
    private int totalBattles;
    private int totalItemsCollected;
    private int totalGoldEarned;

    // 成就
    private Set<String> unlockedAchievements;

    // Getters & Setters
    public String getSaveName() { return saveName; }
    public void setSaveName(String saveName) { this.saveName = saveName; }
    public LocalDateTime getSavedAt() { return savedAt; }
    public void setSavedAt(LocalDateTime savedAt) { this.savedAt = savedAt; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    public int getMaxHealth() { return maxHealth; }
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }
    public int getAttack() { return attack; }
    public void setAttack(int attack) { this.attack = attack; }
    public int getDefense() { return defense; }
    public void setDefense(int defense) { this.defense = defense; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }
    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }
    public String getCurrentSceneId() { return currentSceneId; }
    public void setCurrentSceneId(String currentSceneId) { this.currentSceneId = currentSceneId; }
    public List<String> getInventoryItems() { return inventoryItems; }
    public void setInventoryItems(List<String> inventoryItems) { this.inventoryItems = inventoryItems; }
    public List<String> getQuests() { return quests; }
    public void setQuests(List<String> quests) { this.quests = quests; }
    public Map<String, Integer> getKillCount() { return killCount; }
    public void setKillCount(Map<String, Integer> killCount) { this.killCount = killCount; }
    public int getTotalKills() { return totalKills; }
    public void setTotalKills(int totalKills) { this.totalKills = totalKills; }
    public int getPlayTimeSeconds() { return playTimeSeconds; }
    public void setPlayTimeSeconds(int playTimeSeconds) { this.playTimeSeconds = playTimeSeconds; }
    public int getTotalBattles() { return totalBattles; }
    public void setTotalBattles(int totalBattles) { this.totalBattles = totalBattles; }
    public int getTotalItemsCollected() { return totalItemsCollected; }
    public void setTotalItemsCollected(int totalItemsCollected) { this.totalItemsCollected = totalItemsCollected; }
    public int getTotalGoldEarned() { return totalGoldEarned; }
    public void setTotalGoldEarned(int totalGoldEarned) { this.totalGoldEarned = totalGoldEarned; }
    public Set<String> getUnlockedAchievements() { return unlockedAchievements; }
    public void setUnlockedAchievements(Set<String> unlockedAchievements) { this.unlockedAchievements = unlockedAchievements; }
}
