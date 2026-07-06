package com.fod.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 日志工具类 - 统一日志管理
 * 提供代理性能监控的日志辅助方法
 */
public final class LoggerUtil {

    private LoggerUtil() {
        throw new UnsupportedOperationException("工具类不可实例化");
    }

    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    /**
     * 性能监控 - 记录方法执行耗时
     * 返回一个 AutoCloseable，可用于 try-with-resources
     */
    public static TimingTimer startTimer(Logger log, String methodName) {
        return new TimingTimer(log, methodName);
    }

    public static class TimingTimer implements AutoCloseable {
        private final Logger log;
        private final String methodName;
        private final long startNanos;
        private final long startMillis;

        TimingTimer(Logger log, String methodName) {
            this.log = log;
            this.methodName = methodName;
            this.startNanos = System.nanoTime();
            this.startMillis = System.currentTimeMillis();
        }

        /**
         * @return 耗时（毫秒）
         */
        public long elapsedMillis() {
            return System.currentTimeMillis() - startMillis;
        }

        /**
         * @return 耗时（纳秒）
         */
        public long elapsedNanos() {
            return System.nanoTime() - startNanos;
        }

        @Override
        public void close() {
            long ms = elapsedMillis();
            if (ms > 100) {
                log.warn("[性能] {} 执行耗时: {} ms (阈值: 100ms)", methodName, ms);
            } else if (log.isDebugEnabled()) {
                log.debug("[性能] {} 执行耗时: {} ms", methodName, ms);
            }
        }
    }
}
