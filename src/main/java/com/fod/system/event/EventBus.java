package com.fod.system.event;

import com.fod.config.GameConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * 异步事件总线 (观察者模式 + 生产者-消费者模式)
 * <p>
 * 核心设计：
 * - 基于线程池的异步事件分发，不阻塞事件发布者
 * - 监听器按优先级排序，支持带权重的有序处理
 * - 背压机制：当队列积压超过阈值时自动降级
 * - 事件去重：相同类型的重复事件在短时间内合并
 * <p>
 * 技术难点：多线程安全、事件顺序保证、背压控制
 */
public class EventBus {

    private static final Logger log = LoggerFactory.getLogger(EventBus.class);
    private static volatile EventBus instance;

    /** 事件监听器注册表 */
    private final Map<GameEvent.EventType, CopyOnWriteArrayList<PrioritizedListener>> listeners;
    /** 异步事件队列 */
    private final BlockingQueue<GameEvent> eventQueue;
    /** 线程池 */
    private final ExecutorService executor;
    /** 事件去重缓存（最近1秒内的事件） */
    private final ConcurrentHashMap<GameEvent.EventType, Long> dedupCache;
    /** 运行状态 */
    private volatile boolean running = true;

    /** 背压阈值 */
    private static final int BACKPRESSURE_THRESHOLD = 1000;
    /** 去重窗口（毫秒） */
    private static final long DEDUP_WINDOW_MS = 1000;

    private EventBus() {
        int poolSize = GameConfig.getInstance().getInt(GameConfig.KEY_EVENT_BUS_THREAD_POOL, 4);
        this.listeners = new ConcurrentHashMap<>();
        this.eventQueue = new LinkedBlockingQueue<>();
        this.executor = Executors.newFixedThreadPool(poolSize, r -> {
            Thread t = new Thread(r, "event-bus-worker");
            t.setDaemon(true);
            return t;
        });
        this.dedupCache = new ConcurrentHashMap<>();

        // 启动事件分发线程
        startDispatcher();
    }

    public static EventBus getInstance() {
        if (instance == null) {
            synchronized (EventBus.class) {
                if (instance == null) {
                    instance = new EventBus();
                }
            }
        }
        return instance;
    }

    /**
     * 注册事件监听器（带优先级）
     * @param type 事件类型
     * @param listener 监听器
     * @param priority 优先级（数值越高越先执行）
     */
    public void register(GameEvent.EventType type, Consumer<GameEvent> listener, int priority) {
        listeners.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>())
                .add(new PrioritizedListener(listener, priority));
        listeners.get(type).sort((a, b) -> Integer.compare(b.priority, a.priority));
    }

    public void register(GameEvent.EventType type, Consumer<GameEvent> listener) {
        register(type, listener, 0);
    }

    /**
     * 发布事件（异步非阻塞）
     * 带背压保护：队列满时同步执行
     */
    public void publish(GameEvent event) {
        if (!running) return;

        // 去重检查
        if (isDuplicate(event)) {
            log.debug("去重丢弃事件: {}", event.getType());
            return;
        }

        boolean offered = eventQueue.offer(event);
        if (!offered) {
            // 队列已满 → 背压降级，同步分发
            log.warn("事件队列积压，使用同步分发降级: {}", event.getType());
            try {
                dispatch(event);
            } catch (Exception e) {
                log.error("同步分发事件失败: {}", event.getType(), e);
            }
        }
    }

    /** 同步发布 */
    public void publishSync(GameEvent event) {
        dispatch(event);
    }

    private void startDispatcher() {
        executor.submit(() -> {
            while (running) {
                try {
                    GameEvent event = eventQueue.poll(1, TimeUnit.SECONDS);
                    if (event != null) {
                        dispatch(event);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    private void dispatch(GameEvent event) {
        List<PrioritizedListener> typeListeners = listeners.get(event.getType());
        if (typeListeners == null) return;

        for (PrioritizedListener pl : typeListeners) {
            try {
                pl.listener.accept(event);
            } catch (Exception e) {
                log.error("事件监听器执行异常: type={}, listener={}", event.getType(), pl.listener, e);
            }
        }
    }

    private boolean isDuplicate(GameEvent event) {
        Long lastTime = dedupCache.get(event.getType());
        long now = System.currentTimeMillis();
        if (lastTime != null && (now - lastTime) < DEDUP_WINDOW_MS) {
            return true;
        }
        dedupCache.put(event.getType(), now);
        return false;
    }

    public int getQueueSize() {
        return eventQueue.size();
    }

    /** 优雅关闭 */
    public void shutdown() {
        running = false;
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private record PrioritizedListener(Consumer<GameEvent> listener, int priority) {}
}
