package com.example.agtmod.item.curio;

import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.tools.obfuscation.ObfuscationEnvironment;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Curios 饰品；装备时由客户端在身旁世界坐标生成彩顶点小几何体（见 {@link com.example.agtmod.client.footcharm.FootCharmGeometryClient}）。
 */
public class GeometryLocketItem extends Item implements ICurioItem, IsolatedTooltipTarget {

    private static final UUID KNOWLEDGE_POINT_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000001");
    private static final UUID COMPREHENSION_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000002");
    private static final UUID CONSTRUCT_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000003");

    public GeometryLocketItem(Properties pProperties) {
        super(pProperties.rarity(Rarity.EPIC));
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        var knowledge = player.getAttribute(ModAttributes.KNOWLEDGE_POINT.get());
        if (knowledge != null && knowledge.getModifier(KNOWLEDGE_POINT_UUID) == null) {
            knowledge.addTransientModifier(new AttributeModifier(
                    KNOWLEDGE_POINT_UUID, "geometry_locket_knowledge", 314,
                    AttributeModifier.Operation.ADDITION));
        }

        var comprehension = player.getAttribute(ModAttributes.KNOWLEDGE_COMPREHENSION.get());
        if (comprehension != null && comprehension.getModifier(COMPREHENSION_UUID) == null) {
            comprehension.addTransientModifier(new AttributeModifier(
                    COMPREHENSION_UUID, "geometry_locket_comprehension", 3.14,
                    AttributeModifier.Operation.ADDITION));
        }

        var construct = player.getAttribute(ModAttributes.CONSTRUCT_OF_GEOMETRY.get());
        if (construct != null && construct.getModifier(CONSTRUCT_UUID) == null) {
            construct.addTransientModifier(new AttributeModifier(
                    CONSTRUCT_UUID, "geometry_locket_construct", 3.14,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        var knowledge = player.getAttribute(ModAttributes.KNOWLEDGE_POINT.get());
        if (knowledge != null) knowledge.removeModifier(KNOWLEDGE_POINT_UUID);

        var comprehension = player.getAttribute(ModAttributes.KNOWLEDGE_COMPREHENSION.get());
        if (comprehension != null) comprehension.removeModifier(COMPREHENSION_UUID);

        var construct = player.getAttribute(ModAttributes.CONSTRUCT_OF_GEOMETRY.get());
        if (construct != null) construct.removeModifier(CONSTRUCT_UUID);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (Screen.hasShiftDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket0"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgepoint.mathmetical", new Object[]{Component.translatable("314点")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgecomprehension.mathmetical", new Object[]{Component.translatable("314%")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.constructofgeometry.ruler",new Object[]{Component.translatable("314%")}));
        } else if (Screen.hasControlDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.geometry_locket"));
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
