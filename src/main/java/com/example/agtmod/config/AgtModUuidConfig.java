package com.example.agtmod.config;

import com.example.agtmod.enums.MobVariant;

import java.util.*;

public class AgtModUuidConfig {

    public static Map<String,String> UUID_MAP = new HashMap<String,String>();
    public static List<String> UUID_LIST = Arrays.asList("agtmod:mathmetical","agtmod:pen","agtmod:ruler");
    public static List<String> UUID_VALUE = Arrays.asList("550e8400-e29b-41d4-a716-446655440000","550e8400-e29b-41d4-a716-446655440001","550e8400-e29b-41d4-a716-446655440002");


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
