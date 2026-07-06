package com.fod.system.engine;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 游戏统计追踪器 - 量化性能指标和游戏数据
 */
public class GameStatsTracker {

    private final AtomicInteger totalBattles = new AtomicInteger(0);
    private final AtomicInteger totalKills = new AtomicInteger(0);
    private final AtomicInteger totalDeaths = new AtomicInteger(0);
    private final AtomicInteger totalItemsCollected = new AtomicInteger(0);
    private final AtomicLong totalGoldEarned = new AtomicLong(0);
    private final AtomicInteger totalCrits = new AtomicInteger(0);
    private final AtomicInteger totalDodges = new AtomicInteger(0);
    private final AtomicInteger scenesVisited = new AtomicInteger(0);
    private final AtomicLong startTime = new AtomicLong(System.currentTimeMillis());

    public void recordBattle() { totalBattles.incrementAndGet(); }
    public void recordKill() { totalKills.incrementAndGet(); }
    public void recordDeath() { totalDeaths.incrementAndGet(); }
    public void recordItemCollected() { totalItemsCollected.incrementAndGet(); }
    public void recordGoldEarned(int amount) { totalGoldEarned.addAndGet(amount); }
    public void recordCrit() { totalCrits.incrementAndGet(); }
    public void recordDodge() { totalDodges.incrementAndGet(); }
    public void recordSceneVisit() { scenesVisited.incrementAndGet(); }

    public int getTotalBattles() { return totalBattles.get(); }
    public int getTotalKills() { return totalKills.get(); }
    public int getTotalDeaths() { return totalDeaths.get(); }
    public int getTotalItemsCollected() { return totalItemsCollected.get(); }
    public long getTotalGoldEarned() { return totalGoldEarned.get(); }
    public int getTotalCrits() { return totalCrits.get(); }
    public int getTotalDodges() { return totalDodges.get(); }
    public int getScenesVisited() { return scenesVisited.get(); }

    /** 获取游戏运行时长（秒） */
    public long getPlayTimeSeconds() {
        return (System.currentTimeMillis() - startTime.get()) / 1000;
    }

    /** 生成统计报告 */
    public String generateReport() {
        long minutes = getPlayTimeSeconds() / 60;
        long seconds = getPlayTimeSeconds() % 60;
        double killDeathRatio = totalDeaths.get() > 0
                ? (double) totalKills.get() / totalDeaths.get()
                : totalKills.get();

        return """
                ╔══════════════════════════════════╗
                ║      📊 游戏统计报告              ║
                ╠══════════════════════════════════╣
                ║  ⏱️ 游戏时长: %02d分%02d秒
                ║  ⚔️ 总战斗次数: %d次
                ║  💀 击杀数: %d  |  死亡数: %d
                ║  📈 K/D比率: %.2f
                ║  🎯 暴击次数: %d
                ║  💨 闪避次数: %d
                ║  🗺️ 探索场景数: %d
                ║  💰 获得金币: %d
                ║  📦 获得物品: %d
                ╚══════════════════════════════════╝
                """.formatted(minutes, seconds, totalBattles.get(),
                totalKills.get(), totalDeaths.get(),
                killDeathRatio, totalCrits.get(), totalDodges.get(),
                scenesVisited.get(), totalGoldEarned.get(), totalItemsCollected.get());
    }
}
