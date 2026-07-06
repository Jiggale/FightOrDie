package com.fod.system.state;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Stack;

/**
 * 游戏状态机 (状态模式 + 栈结构)
 * <p>
 * 设计要点：
 * - 使用栈管理状态，支持"进入子状态-返回父状态"的模式
 * - 例如：探索中进入战斗 → 战斗结束后回到探索
 * - 每个状态切换触发 onExit/onEnter 生命周期
 * <p>
 * 技术亮点：状态回退（Stack）、无冲突状态切换
 */
public class GameStateMachine {

    private static final Logger log = LoggerFactory.getLogger(GameStateMachine.class);

    private final Stack<GameState> stateStack = new Stack<>();

    /**
     * 切换到新状态（替换当前栈顶）
     */
    public synchronized void changeState(GameState newState) {
        if (newState == null) {
            log.warn("尝试切换到 null 状态，忽略");
            return;
        }

        if (!stateStack.isEmpty()) {
            GameState current = stateStack.pop();
            log.debug("退出状态: {}", current.getStateName());
            current.onExit();
        }

        stateStack.push(newState);
        log.debug("进入状态: {}", newState.getStateName());
        newState.onEnter();
    }

    /**
     * 压入新状态（保留当前状态，进入子状态）
     */
    public synchronized void pushState(GameState newState) {
        if (newState == null) return;
        stateStack.push(newState);
        log.debug("压入子状态: {} (栈深度: {})", newState.getStateName(), stateStack.size());
        newState.onEnter();
    }

    /**
     * 弹出当前状态，回到上一个状态
     */
    public synchronized void popState() {
        if (stateStack.isEmpty()) {
            log.warn("状态栈为空，无法弹出");
            return;
        }

        GameState current = stateStack.pop();
        log.debug("弹出状态: {} (栈深度: {})", current.getStateName(), stateStack.size());
        current.onExit();

        if (!stateStack.isEmpty()) {
            GameState previous = stateStack.peek();
            log.debug("回到状态: {}", previous.getStateName());
        }
    }

    /**
     * 更新当前状态
     */
    public synchronized void update() {
        if (stateStack.isEmpty()) {
            log.warn("状态栈为空，无法更新");
            return;
        }

        GameState current = stateStack.peek();
        GameState next = current.update();

        if (next != null && next != current) {
            changeState(next);
        }
    }

    public GameState getCurrentState() {
        return stateStack.isEmpty() ? null : stateStack.peek();
    }

    public int getStackDepth() {
        return stateStack.size();
    }

    public boolean isEmpty() {
        return stateStack.isEmpty();
    }
}
