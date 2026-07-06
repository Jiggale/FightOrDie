package com.fod;

import com.fod.entity.*;
import com.fod.system.combat.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 战斗系统单元测试
 */
class CombatTest {

    @Test
    void testNormalAttack() {
        Player player = new Player.Builder().name("Test").attack(20).defense(10).build();
        Monster monster = new Monster.Builder()
                .name("Test Monster").health(50).attack(5).defense(2)
                .build();

        CombatSystem combat = new CombatSystem(player, monster);
        assertFalse(combat.isCombatEnded());
    }

    @Test
    void testMonsterBuilder() {
        Monster monster = new Monster.Builder()
                .name("Dragon").health(200).attack(25).defense(15)
                .level(10).exp(500).gold(300)
                .aiType(Monster.AIType.BOSS)
                .addTag("boss").addTag("dragon")
                .build();

        assertEquals("Dragon", monster.getName());
        assertEquals(Monster.AIType.BOSS, monster.getAiType());
        assertTrue(monster.hasTag("dragon"));
    }

    @Test
    void testMonsterScaling() {
        Monster monster = new Monster.Builder()
                .name("Test").health(30).attack(5).defense(2).level(1).build();
        monster.scaleToPlayerLevel(5);
        assertTrue(monster.getHealth() > 30);
    }

    @Test
    void testDefenseStrategy() {
        Player player = new Player.Builder().name("Test").health(100).defense(10).build();
        Monster monster = new Monster.Builder()
                .name("Test").health(10).attack(15).defense(0).build();

        DefenseStrategy defense = new DefenseStrategy();
        CombatResult result = defense.execute(player, monster);
        assertTrue(result.getDamageToPlayer() >= 0);
    }

    @Test
    void testAIAction() {
        Player player = new Player.Builder().name("Test").health(100).defense(5).build();
        Monster aggressive = new Monster.Builder()
                .name("Aggro").health(10).attack(10).defense(0)
                .aiType(Monster.AIType.AGGRESSIVE).build();

        CombatResult result = AIActionStrategy.executeAI(aggressive, player);
        assertTrue(result.getDamageToPlayer() > 0);
    }

    @Test
    void testDropItem() {
        Item potion = Item.createPotion("Test Potion", 30, Item.Rarity.COMMON, 10);
        DropItem drop = new DropItem(potion, 0.5);
        assertEquals(potion, drop.asItem());
        assertEquals("item", drop.getCategory());
        assertEquals(0.5, drop.getChance());
    }
}
