package com.example.agtmod.item.curio;

import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Curios 饰品；装备时由客户端在身旁世界坐标生成彩顶点小几何体（见 {@link com.example.agtmod.client.footcharm.FootCharmGeometryClient}）。
 */
public class GeometryLocketItem extends Item implements ICurioItem, IsolatedTooltipTarget {


    public GeometryLocketItem(Properties pProperties) {
        super(pProperties.rarity(Rarity.EPIC));
    }
}
