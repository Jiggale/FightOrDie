package com.fod;

import com.fod.system.engine.GameEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fight Or Die - Enterprise RPG Game Engine
 * <p>
 * 入口类：启动游戏引擎
 * <p>
 * 版本: 2.0.0
 * 架构: 事件驱动 + 状态机 + 策略模式
 */
public class FOD {

    private static final Logger log = LoggerFactory.getLogger(FOD.class);

    public static void main(String[] args) {
        log.info("Fight Or Die v2.0 启动...");
        log.info("系统属性: Java {}, OS {}", 
                System.getProperty("java.version"),
                System.getProperty("os.name"));

        try {
            GameEngine engine = GameEngine.getInstance();
            engine.start();
            log.info("游戏正常结束");
        } catch (Exception e) {
            log.error("游戏运行时发生未预期异常", e);
            System.err.println("⚠️ 游戏发生错误，请查看日志: logs/fod.log");
            System.exit(1);
        }
    }
}
