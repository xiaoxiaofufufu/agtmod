package com.example.agtmod.item.math;

import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import com.example.agtmod.config.AgtModItemsConfig;
import com.example.agtmod.enums.MobVariant;
import com.kurome.ageofmythology.item.AOMRelicItem;
import com.kurome.ageofmythology.item.AOMSkullProps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class AnalyticGeometry extends AOMRelicItem implements IsolatedTooltipTarget {
    public AnalyticGeometry(Properties properties, AOMSkullProps props) {
        super(properties.rarity(Rarity.EPIC), props.clearAll()
                .add(AgtModItemsConfig.getKnowledgePointModifier(MobVariant.ANALYTIC_GEOMETRY.getSkullType(), 40, AttributeModifier.Operation.ADDITION))
                .add(AgtModItemsConfig.getKnowledgeComprehensionModifier(MobVariant.ANALYTIC_GEOMETRY.getSkullType(), 0.1, AttributeModifier.Operation.ADDITION))
                .add(AgtModItemsConfig.getConstructOfGeometryModifier(MobVariant.ANALYTIC_GEOMETRY.getSkullType(),0.8,AttributeModifier.Operation.ADDITION)));

    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("agtmod.item.effect.immune",new Object[]{Component.translatable("effect.minecraft.blindness")}));
        pTooltipComponents.add(Component.translatable("agtmod.item.effect.immune",new Object[]{Component.translatable("effect.minecraft.darkness")}));
        pTooltipComponents.add(Component.translatable("agtmod.tooltip.enter"));
        if (Screen.hasShiftDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgepoint.mathmetical", new Object[]{Component.translatable("40点")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgecomprehension.mathmetical", new Object[]{Component.translatable("10%")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.constructofgeometry.ruler",new Object[]{Component.translatable("80%")}));
        } else if (Screen.hasControlDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.analytic_geometry"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.analytic_geometry1"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.analytic_geometry2"));
        } else {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.common"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.common1"));
        }
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            public @Nullable Font getFont(ItemStack stack, IClientItemExtensions.FontContext context) {
                return CustomDynamicFont.customDynamicFont;
            }
        });
        super.initializeClient(consumer);
    }
}