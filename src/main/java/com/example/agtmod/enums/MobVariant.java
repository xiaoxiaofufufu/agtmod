package com.example.agtmod.enums;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum MobVariant implements StringRepresentable {

    MATHMETICAL("agtmod:mathmetical"),
    PEN("agtmod:pen"),
    RULER("agtmod:ruler"),
    ELEMENTS_OF_GEOMETRY("agtmod:elements_of_geometry"),
    NINE_CHAPTERS("agtmod:nine_chapters"),
    ELEMENTARY_MATHEMATICS("agtmod:elementary_mathematics"),
    SET_THEORY("agtmod:set_theory"),
    STATISTICS_CALCULUS("agtmod:statistics_calculus"),
    NUMBER_THEORY("agtmod:number_theory"),
    DIFFERENTIAL_GEOMETRY("agtmod:differential_geometry"),
    MATHEMATICAL_LOGIC("agtmod:mathematical_logic"),
    DISCRETE_MATHEMATICS("agtmod:discrete_mathematics"),
    ANALYTIC_GEOMETRY("agtmod:analytic_geometry"),
    TOPOLOGY_FUNDAMENTALS("agtmod:topology_fundamentals"),
    FUNCTIONAL_ANALYSIS("agtmod:functional_analysis"),
    MEMORY_TOAST("agtmod:memory_toast"),
    AKASHIC_RECORD("agtmod:akashic_record"),
    MATH_NOTE("agtmod:math_note");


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
