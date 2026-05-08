package com.example.agtmod.enums;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum MobVariant implements StringRepresentable {

    MATHMETICAL("agtmod:mathmetical"),
    PEN("agtmod:pen"),
    RULER("agtmod:ruler");


    private String skullType;
    private MobVariant(String skullType){
        this.skullType = skullType;
    }

    public String getSkullType() {
        return this.skullType;
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
