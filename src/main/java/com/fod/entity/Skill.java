package com.fod.entity;

/**
 * 技能实体 - 策略模式的战术单元
 * 每个技能是一个独立的战斗策略
 */
public class Skill {

    public enum SkillType {
        ACTIVE,     // 主动技能
        PASSIVE,    // 被动技能
        ULTIMATE    // 终极技能
    }

    public enum TargetType {
        SELF,       // 对自己
        SINGLE,     // 单体
        ALLY,       // 友方
        ENEMY       // 敌方
    }

    private final String id;
    private final String name;
    private final String description;
    private final SkillType type;
    private final TargetType targetType;
    private final int manaCost;
    private final int cooldown;         // 冷却回合
    private final int currentCooldown;
    private final double damageMultiplier;
    private final int fixedDamage;
    private final int healAmount;
    private final StatusEffect appliedEffect;
    private final int requiredLevel;

    private Skill(Builder builder) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = builder.name;
        this.description = builder.description;
        this.type = builder.type;
        this.targetType = builder.targetType;
        this.manaCost = builder.manaCost;
        this.cooldown = builder.cooldown;
        this.currentCooldown = 0;
        this.damageMultiplier = builder.damageMultiplier;
        this.fixedDamage = builder.fixedDamage;
        this.healAmount = builder.healAmount;
        this.appliedEffect = builder.appliedEffect;
        this.requiredLevel = builder.requiredLevel;
    }

    public boolean isReady() { return currentCooldown <= 0; }
    public boolean canUse(Player player) { return player.getLevel() >= requiredLevel && isReady(); }

    public void resetCooldown() { /* 外部管理冷却 */ }

    public static class Builder {
        private String name;
        private String description;
        private SkillType type = SkillType.ACTIVE;
        private TargetType targetType = TargetType.ENEMY;
        private int manaCost;
        private int cooldown;
        private double damageMultiplier = 1.0;
        private int fixedDamage;
        private int healAmount;
        private StatusEffect appliedEffect;
        private int requiredLevel = 1;

        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String desc) { this.description = desc; return this; }
        public Builder type(SkillType type) { this.type = type; return this; }
        public Builder targetType(TargetType tt) { this.targetType = tt; return this; }
        public Builder manaCost(int cost) { this.manaCost = cost; return this; }
        public Builder cooldown(int cd) { this.cooldown = cd; return this; }
        public Builder damageMultiplier(double mult) { this.damageMultiplier = mult; return this; }
        public Builder fixedDamage(int dmg) { this.fixedDamage = dmg; return this; }
        public Builder healAmount(int heal) { this.healAmount = heal; return this; }
        public Builder appliedEffect(StatusEffect effect) { this.appliedEffect = effect; return this; }
        public Builder requiredLevel(int lvl) { this.requiredLevel = lvl; return this; }

        public Skill build() {
            java.util.Objects.requireNonNull(name, "技能名不能为空");
            return new Skill(this);
        }
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public SkillType getType() { return type; }
    public TargetType getTargetType() { return targetType; }
    public int getManaCost() { return manaCost; }
    public int getCooldown() { return cooldown; }
    public int getCurrentCooldown() { return currentCooldown; }
    public double getDamageMultiplier() { return damageMultiplier; }
    public int getFixedDamage() { return fixedDamage; }
    public int getHealAmount() { return healAmount; }
    public StatusEffect getAppliedEffect() { return appliedEffect; }
    public int getRequiredLevel() { return requiredLevel; }
}
