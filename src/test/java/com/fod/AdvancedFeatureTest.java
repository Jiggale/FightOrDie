package com.fod;

import com.fod.entity.Item;
import com.fod.system.ai.AStarPathfinding;
import com.fod.system.event.EventBus;
import com.fod.system.event.GameEvent;
import com.fod.system.pool.ObjectPool;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 高级特性单元测试
 */
class AdvancedFeatureTest {

    @Test
    void testAStarPathfinding() {
        boolean[][] map = {
                {true, true, true, false, true},
                {true, false, true, false, true},
                {true, false, true, true, true},
                {true, true, true, false, true},
                {true, false, true, true, true}
        };

        AStarPathfinding astar = new AStarPathfinding(map);
        List<AStarPathfinding.Node> path = astar.findPath(0, 0, 4, 4);
        assertFalse(path.isEmpty());
        assertEquals(0, path.getFirst().x);
        assertEquals(0, path.getFirst().y);
        assertEquals(4, path.getLast().x);
        assertEquals(4, path.getLast().y);
    }

    @Test
    void testAStarNoPath() {
        boolean[][] map = {
                {true, true},
                {true, true}
        };
        AStarPathfinding astar = new AStarPathfinding(map);
        List<AStarPathfinding.Node> path = astar.findPath(0, 0, 5, 5); // Out of bounds
        assertTrue(path.isEmpty());
    }

    @Test
    void testObjectPool() {
        ObjectPool<StringBuilder> pool = new ObjectPool<>(
                StringBuilder::new,
                sb -> sb.setLength(0),
                5, 20
        );

        StringBuilder sb = pool.borrow();
        sb.append("test");
        pool.returnObject(sb);

        StringBuilder sb2 = pool.borrow();
        assertEquals(0, sb2.length()); // 验证重置
        pool.returnObject(sb2);
    }

    @Test
    void testEventBus() {
        EventBus eventBus = EventBus.getInstance();
        AtomicInteger counter = new AtomicInteger(0);

        eventBus.register(GameEvent.EventType.PLAYER_LEVEL_UP, event -> {
            counter.incrementAndGet();
        }, 10);

        eventBus.publish(new GameEvent(GameEvent.EventType.PLAYER_LEVEL_UP, "test") {});
        eventBus.publish(new GameEvent(GameEvent.EventType.PLAYER_LEVEL_UP, "test") {});
        eventBus.publish(new GameEvent(GameEvent.EventType.GAME_START, "test") {});

        // 等待异步处理
        try { Thread.sleep(100); } catch (InterruptedException e) {}
    }

    @Test
    void testItemEquality() {
        Item item1 = Item.createPotion("Health", 30, Item.Rarity.COMMON, 10);
        Item item2 = Item.createPotion("Health", 30, Item.Rarity.COMMON, 10);
        assertEquals(item1, item2); // 基于name+rarity+type的equals
        assertEquals(item1.hashCode(), item2.hashCode());
    }

    @Test
    void testItemImmutability() {
        Item item = Item.createPotion("Test", 50, Item.Rarity.RARE, 100);
        assertEquals("Test", item.getName());
        assertEquals(50, item.getHealAmount());
        assertEquals(Item.Rarity.RARE, item.getRarity());
    }
}
