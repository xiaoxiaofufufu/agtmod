package com.example.agtmod.config;

import com.example.agtmod.enums.MobVariant;

import java.util.*;

public class AgtModUuidConfig {

    public static Map<String,String> UUID_MAP = new HashMap<String,String>();
    public static List<String> UUID_LIST = Arrays.asList(
            "agtmod:mathmetical","agtmod:pen","agtmod:ruler",
            "agtmod:elements_of_geometry","agtmod:nine_chapters","agtmod:elementary_mathematics",
            "agtmod:set_theory","agtmod:statistics_calculus","agtmod:number_theory",
            "agtmod:differential_geometry","agtmod:mathematical_logic","agtmod:discrete_mathematics",
            "agtmod:analytic_geometry","agtmod:topology_fundamentals","agtmod:functional_analysis",
            "agtmod:memory_toast","agtmod:akashic_record","agtmod:math_note");
    public static List<String> UUID_VALUE = Arrays.asList(
            "550e8400-e29b-41d4-a716-446655440000","550e8400-e29b-41d4-a716-446655440001","550e8400-e29b-41d4-a716-446655440002",
            "550e8400-e29b-41d4-a716-446655440003","550e8400-e29b-41d4-a716-446655440004","550e8400-e29b-41d4-a716-446655440005",
            "550e8400-e29b-41d4-a716-446655440006","550e8400-e29b-41d4-a716-446655440007","550e8400-e29b-41d4-a716-446655440008",
            "550e8400-e29b-41d4-a716-446655440009","550e8400-e29b-41d4-a716-44665544000a","550e8400-e29b-41d4-a716-44665544000b",
            "550e8400-e29b-41d4-a716-44665544000c","550e8400-e29b-41d4-a716-44665544000d","550e8400-e29b-41d4-a716-44665544000e",
            "550e8400-e29b-41d4-a716-44665544000f","550e8400-e29b-41d4-a716-446655440010","550e8400-e29b-41d4-a716-446655440011");


    static{
        for(int i = 0;i < UUID_LIST.size();i++){
            UUID_MAP.put(UUID_LIST.get(i),i < UUID_VALUE.size()?UUID_VALUE.get(i):"60a1283d-d60a-4e13-afd3-3d0c1978e482");
        }
    }
    public static UUID getUUID(MobVariant mob){
        return getUUID(mob.getSkullType());
    }

    public static UUID getUUID(String skullType){
        return UUID.fromString(UUID_MAP.getOrDefault(skullType,"60a1283d-d60a-4e13-afd3-3d0c1978e482"));
    }


}
