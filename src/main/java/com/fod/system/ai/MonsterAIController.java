package com.fod.system.ai;

/**
 * 怪物AI控制器 - 使用状态机管理AI行为
 */
public class MonsterAIController {

    public enum AIState {
        IDLE,       // 空闲巡逻
        ALERT,      // 警戒（检测到玩家）
        CHASE,      // 追击
        ATTACK,     // 攻击
        FLEE,       // 逃跑
        RETURN      // 返回巡逻点
    }

    private final int patrolRange;      // 巡逻半径
    private final int detectRange;      // 警戒范围
    private final int chaseRange;       // 追击范围
    private final int spawnX, spawnY;   // 出生点
    private int targetX, targetY;       // 目标位置
    private AIState currentState;
    private int stateTimer;

    public MonsterAIController(int spawnX, int spawnY,
                               int patrolRange, int detectRange, int chaseRange) {
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.patrolRange = patrolRange;
        this.detectRange = detectRange;
        this.chaseRange = chaseRange;
        this.currentState = AIState.IDLE;
    }

    /**
     * AI决策更新
     * @param playerX 玩家X
     * @param playerY 玩家Y
     * @param hasLOS 是否有视线
     */
    public AIState update(int playerX, int playerY, boolean hasLOS) {
        int distance = Math.abs(playerX - spawnX) + Math.abs(playerY - spawnY);

        return switch (currentState) {
            case IDLE -> {
                if (hasLOS && distance <= detectRange) {
                    currentState = AIState.ALERT;
                }
                yield currentState;
            }
            case ALERT -> {
                stateTimer++;
                if (stateTimer > 2) { // 警戒2回合后追击
                    currentState = AIState.CHASE;
                    stateTimer = 0;
                    targetX = playerX;
                    targetY = playerY;
                }
                yield currentState;
            }
            case CHASE -> {
                if (distance <= 1) {
                    currentState = AIState.ATTACK;
                } else if (distance > chaseRange) {
                    currentState = AIState.RETURN;
                } else {
                    targetX = playerX;
                    targetY = playerY;
                }
                yield currentState;
            }
            case ATTACK -> {
                if (distance > 1) {
                    currentState = AIState.CHASE;
                }
                yield currentState;
            }
            case FLEE -> {
                stateTimer++;
                if (stateTimer > 3) {
                    currentState = AIState.RETURN;
                    stateTimer = 0;
                }
                yield currentState;
            }
            case RETURN -> {
                if (distance <= patrolRange) {
                    currentState = AIState.IDLE;
                }
                yield currentState;
            }
        };
    }

    public AIState getCurrentState() { return currentState; }
    public int getTargetX() { return targetX; }
    public int getTargetY() { return targetY; }
}
