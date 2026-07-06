package com.fod.system.state;

import com.fod.system.event.GameEvent;

/**
 * 游戏状态接口 - 状态模式
 * 每个游戏阶段对应一个独立的状态实现
 */
public interface GameState {

    /** 进入该状态时调用 */
    void onEnter();

    /** 每帧更新，返回下一个状态（null表示留在当前状态） */
    GameState update();

    /** 退出该状态时调用 */
    void onExit();

    /** 处理事件 */
    void handleEvent(GameEvent event);

    /** 获取状态名称 */
    String getStateName();
}
