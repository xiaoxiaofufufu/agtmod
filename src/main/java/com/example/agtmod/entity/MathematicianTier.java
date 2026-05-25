package com.example.agtmod.entity;

/**
 * 数学家五个档位（0～4，由低到高）；血量均为 20，强度体现在技能与「非真实伤害」限伤窗口。
 */
public enum MathematicianTier {
    HOBBYIST(0),
    STUDENT(1),
    SCHOLAR(2),
    LAUREATE(3),
    /** 第五档：最高 */
    PARAGON(4);

    private final byte index;

    MathematicianTier(int index) {
        this.index = (byte) index;
    }

    public byte getIndex() {
        return index;
    }

    public static MathematicianTier fromIndex(byte b) {
        for (MathematicianTier t : values()) {
            if (t.index == b) {
                return t;
            }
        }
        return HOBBYIST;
    }

    /** 「微定理」脉冲：真实伤害基准 */
    public double basePulseTrueDamage() {
        return switch (this) {
            case HOBBYIST -> 0.7;
            case STUDENT -> 1.0;
            case SCHOLAR -> 1.35;
            case LAUREATE -> 1.75;
            case PARAGON -> 2.05;
        };
    }

    public int pulseIntervalTicks() {
        return switch (this) {
            case HOBBYIST -> 28;
            case STUDENT -> 24;
            case SCHOLAR -> 19;
            case LAUREATE -> 14;
            case PARAGON -> 12;
        };
    }

    public int sphereEchoIntervalTicks() {
        return switch (this) {
            case HOBBYIST, STUDENT -> 0;
            case SCHOLAR -> 20 * 120;
            case LAUREATE -> 20 * 90;
            case PARAGON -> 20 * 60;
        };
    }

    public double sphereEchoRadius() {
        return switch (this) {
            case SCHOLAR -> 7.0;
            case LAUREATE -> 10.0;
            case PARAGON -> 12.0;
            default -> 0.0;
        };
    }

    public double sphereStartTime(){
        return switch (this) {
            case HOBBYIST, STUDENT -> 0;
            case SCHOLAR, LAUREATE, PARAGON -> 20 * 10;
        };
    }

    public int cyberPressureIntervalTicks() {
        return switch (this) {
            case LAUREATE -> 130;
            case PARAGON -> 95;
            default -> 0;
        };
    }

    /**
     * 非 {@link com.example.agtmod.damage.MathDamageSources#MATH_REAL_DAMAGE} 的每秒（tick 窗）最大可承受伤害总量。
     * 0 档：每 20tick 最多 2；1～4 档：每窗最多 1，窗长见 {@link #incomingDamageCapWindowTicks()}。
     */
    public float incomingDamageCapPerWindow() {
        return this == HOBBYIST ? 2.0F : 1.0F;
    }

    /**
     * 限伤统计窗口长度（tick）：0/1 档 1s；2 档 2s；3 档 3s；4 档 4s。
     */
    public int incomingDamageCapWindowTicks() {
        return switch (this) {
            case HOBBYIST, STUDENT -> 20;
            case SCHOLAR -> 40;
            case LAUREATE -> 60;
            case PARAGON -> 80;
        };
    }
}
