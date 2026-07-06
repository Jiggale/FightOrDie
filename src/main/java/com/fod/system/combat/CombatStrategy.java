package com.fod.system.combat;

import com.fod.entity.Player;
import com.fod.entity.Monster;

/**
 * 战斗策略接口 - 策略模式
 * 不同的战斗指令对应不同的策略实现
 */
public interface CombatStrategy {

    /**
     * 执行该策略
     * @param player 玩家
     * @param monster 目标怪物
     * @return 策略执行结果
     */
    CombatResult execute(Player player, Monster monster);

    /**
     * 获取策略名称（用于展示）
     */
    String getName();
}
