package com.fod.system.event;

/**
 * 简单的游戏事件实现 - 没有任何额外字段的事件
 * 用于只需要事件类型即可的场景
 */
public class SimpleGameEvent extends GameEvent {

    public SimpleGameEvent(EventType type, String source) {
        super(type, source);
    }

    /** 静态工厂方法 */
    public static SimpleGameEvent of(EventType type, String source) {
        return new SimpleGameEvent(type, source);
    }
}
