package com.example.agtmod.item.curio;

import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.ColdRainbowNamed;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class GeometryLocketItem extends Item implements ICurioItem, IsolatedTooltipTarget, ColdRainbowNamed {

    private static final UUID KNOWLEDGE_POINT_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000001");
    private static final UUID COMPREHENSION_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000002");
    private static final UUID CONSTRUCT_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000003");
    private static final UUID INFINITE_SERIES_HEALTH_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000004");
    private static final UUID FLIGHT_UUID =
            UUID.fromString("a1b2c3d4-0001-0001-0001-000000000005");

    private static final long TICKS_PER_MINUTE = 1200L;

    public GeometryLocketItem(Properties pProperties) {
        super(pProperties.rarity(Rarity.EPIC));
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        CompoundTag tag = stack.getOrCreateTag();

        long totalTicks = tag.getLong("InfiniteSeriesTicks") + 1;
        tag.putLong("InfiniteSeriesTicks", totalTicks);

        long currentMinutes = totalTicks / TICKS_PER_MINUTE;
        long lastAppliedMinutes = tag.getLong("InfiniteSeriesLastAppliedMinutes");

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

        if (currentMinutes > lastAppliedMinutes) {
            tag.putLong("InfiniteSeriesLastAppliedMinutes", currentMinutes);
            AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                double bonus = currentMinutes * 5.0;
                healthAttr.removeModifier(INFINITE_SERIES_HEALTH_UUID);
                healthAttr.addPermanentModifier(new AttributeModifier(
                        INFINITE_SERIES_HEALTH_UUID, "infinite_series_health", bonus,
                        AttributeModifier.Operation.ADDITION));
                double oldHp = player.getHealth();
                player.setHealth((float) Math.min(oldHp + 5.0, player.getMaxHealth()));
            }
        }

        player.getAbilities().mayfly = true;
        player.onUpdateAbilities();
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

        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) healthAttr.removeModifier(INFINITE_SERIES_HEALTH_UUID);

        if (!isPlayerWearingLocket(player)) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
    }

    public static boolean isPlayerWearingLocket(Player player) {
        return !top.theillusivec4.curios.api.CuriosApi.getCuriosHelper()
                .findCurios(player, s -> s.getItem() instanceof GeometryLocketItem)
                .isEmpty();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (Screen.hasShiftDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket0"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket1"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket2"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket3"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket4"));
            pTooltipComponents.add(Component.literal(""));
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
