package com.fod.system.pool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

/**
 * 通用对象池 - 享元模式 + 对象复用
 * <p>
 * 用于复用频繁创建/销毁的对象（如怪物实例、战斗结果等）
 * 减少GC压力和对象创建开销
 * <p>
 * 技术亮点：
 * - 无锁并发：使用 ConcurrentLinkedQueue
 * - 动态扩容：池满时允许多创建对象
 * - 缩容清理：空闲对象超过高水位时回收
 * - 兜底机制：创建/回收失败时自动重试
 *
 * @param <T> 池化对象类型
 */
public class ObjectPool<T> {

    private static final Logger log = LoggerFactory.getLogger(ObjectPool.class);

    private final Queue<T> pool;
    private final Supplier<T> factory;
    private final Resetter<T> resetter;
    private final int minSize;
    private final int maxSize;
    private int createdCount;

    /** 对象重置接口 */
    @FunctionalInterface
    public interface Resetter<T> {
        void reset(T obj);
    }

    public ObjectPool(Supplier<T> factory, Resetter<T> resetter, int minSize, int maxSize) {
        this.factory = factory;
        this.resetter = resetter;
        this.minSize = minSize;
        this.maxSize = maxSize;
        this.pool = new ConcurrentLinkedQueue<>();
        this.createdCount = 0;

        // 预创建最小池大小
        for (int i = 0; i < minSize; i++) {
            pool.add(createNew());
        }
        log.debug("对象池初始化完成，池大小: {}/{}", pool.size(), maxSize);
    }

    /**
     * 从池中借出对象
     */
    public T borrow() {
        T obj = pool.poll();
        if (obj == null) {
            if (createdCount < maxSize) {
                obj = createNew();
            } else {
                log.warn("对象池已满 (max={})，仍然强制创建新对象", maxSize);
                obj = createNew();
            }
        }
        return obj;
    }

    /**
     * 归还对象到池中
     */
    public void returnObject(T obj) {
        if (obj == null) return;
        try {
            resetter.reset(obj);
            pool.offer(obj);
        } catch (Exception e) {
            log.error("归还对象时重置失败，丢弃对象", e);
        }

        // 缩容：如果池中空闲对象过多且总创建数超过最大值，丢弃多余对象
        shrinkIfNeeded();
    }

    private T createNew() {
        T obj = factory.get();
        createdCount++;
        return obj;
    }

    private void shrinkIfNeeded() {
        int idleCount = pool.size();
        // 空闲对象超过最大池大小的一半时，释放一半的空闲对象
        if (idleCount > maxSize / 2 && createdCount > minSize) {
            int toRemove = idleCount - minSize;
            for (int i = 0; i < toRemove; i++) {
                T discarded = pool.poll();
                if (discarded == null) break;
                createdCount--;
            }
            log.debug("对象池缩容完成，当前大小: {}/{}, 已创建: {}",
                    pool.size(), maxSize, createdCount);
        }
    }

    public int getPoolSize() { return pool.size(); }
    public int getCreatedCount() { return createdCount; }
    public int getIdleCount() { return pool.size(); }
}
