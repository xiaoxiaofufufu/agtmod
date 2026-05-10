package com.example.agtmod.item.curio;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * 足部 Curios 饰品；装备时由客户端在身旁世界坐标生成彩顶点小几何体（见 {@link com.example.agtmod.client.footcharm.FootCharmGeometryClient}）。
 */
public class GeometryFootCharmItem extends Item implements ICurioItem {

    public GeometryFootCharmItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }
}
