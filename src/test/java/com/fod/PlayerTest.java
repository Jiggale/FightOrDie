package com.fod;

import com.fod.entity.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Player实体单元测试
 */
class PlayerTest {

    @Test
    void testCreatePlayer() {
        Player player = new Player.Builder().name("TestHero").build();
        assertEquals("TestHero", player.getName());
        assertEquals(1, player.getLevel());
        assertEquals(100, player.getHealth());
        assertTrue(player.isAlive());
    }

    @Test
    void testTakeDamage() {
        Player player = new Player.Builder().name("Test").build();
        player.takeDamage(30);
        assertEquals(75, player.getHealth()); // 100 - (30 - 5)
    }

    @Test
    void testHeal() {
        Player player = new Player.Builder().name("Test").build();
        player.takeDamage(100);
        player.heal(50);
        assertEquals(55, player.getHealth());
    }

    @Test
    void testLevelUp() {
        Player player = new Player.Builder().name("Test").health(100).build();
        player.gainExperience(100);
        assertEquals(2, player.getLevel());
        assertTrue(player.getMaxHealth() > 100);
    }

    @Test
    void testEquipment() {
        Player player = new Player.Builder().name("Test").attack(10).build();
        Equipment sword = new Equipment.Builder()
                .name("Test Sword").slot(Equipment.Slot.WEAPON)
                .attackBonus(5).build();
        player.equip(sword);
        assertEquals(15, player.getEffectiveAttack());
    }

    @Test
    void testBuilderValidation() {
        assertThrows(NullPointerException.class, () ->
                new Player.Builder().build());
    }
}
