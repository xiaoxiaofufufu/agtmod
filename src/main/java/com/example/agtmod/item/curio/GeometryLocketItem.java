package com.example.agtmod.item.curio;

import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.ColdRainbowNamed;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.capability.CurioItemCapability;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class GeometryLocketItem extends Item implements IsolatedTooltipTarget, ColdRainbowNamed {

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
    private static final Logger LOGGER = LogUtils.getLogger();

    public GeometryLocketItem(Properties pProperties) {
        super(pProperties.rarity(Rarity.EPIC));
    }

    @Nullable
    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return CurioItemCapability.createProvider(new ICurio() {
            @Override
            public ItemStack getStack() {
                return stack;
            }

            @Override
            public void curioTick(SlotContext slotContext) {
                performTick(slotContext, stack);
            }

            @Override
            public void onUnequip(SlotContext slotContext, ItemStack newStack) {
                performUnequip(slotContext, newStack, stack);
            }

            @Override
            public DropRule getDropRule(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit) {
                return DropRule.ALWAYS_KEEP;
            }
        });
    }

    private void performTick(SlotContext slotContext, ItemStack stack) {

        if (!(slotContext.entity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }


        CompoundTag tag = stack.getOrCreateTag();

        long totalTicks = tag.getLong("InfiniteSeriesTicks") + 1;
        tag.putLong("InfiniteSeriesTicks", totalTicks);

        long currentMinutes = totalTicks / TICKS_PER_MINUTE;
        long lastAppliedMinutes = tag.getLong("InfiniteSeriesLastAppliedMinutes");

        var knowledgeAttr = player.getAttribute(ModAttributes.KNOWLEDGE_POINT.get());
        if (knowledgeAttr == null) {
            LOGGER.error("[GeometryLocket] KNOWLEDGE_POINT attribute is NULL on player {}", player.getName().getString());
        } else {
            var existing = knowledgeAttr.getModifier(KNOWLEDGE_POINT_UUID);
            if (existing == null) {
                knowledgeAttr.addTransientModifier(new AttributeModifier(
                        KNOWLEDGE_POINT_UUID, "geometry_locket_knowledge", 314,
                        AttributeModifier.Operation.ADDITION));
            }
        }

        var comprehensionAttr = player.getAttribute(ModAttributes.KNOWLEDGE_COMPREHENSION.get());
        if (comprehensionAttr == null) {
            LOGGER.error("[GeometryLocket] KNOWLEDGE_COMPREHENSION attribute is NULL on player {}", player.getName().getString());
        } else {
            var existing = comprehensionAttr.getModifier(COMPREHENSION_UUID);
            if (existing == null) {
                comprehensionAttr.addTransientModifier(new AttributeModifier(
                        COMPREHENSION_UUID, "geometry_locket_comprehension", 3.14,
                        AttributeModifier.Operation.ADDITION));
            }
        }

        var constructAttr = player.getAttribute(ModAttributes.CONSTRUCT_OF_GEOMETRY.get());
        if (constructAttr == null) {
            LOGGER.error("[GeometryLocket] CONSTRUCT_OF_GEOMETRY attribute is NULL on player {}", player.getName().getString());
        } else {
            var existing = constructAttr.getModifier(CONSTRUCT_UUID);
            if (existing == null) {
                constructAttr.addTransientModifier(new AttributeModifier(
                        CONSTRUCT_UUID, "geometry_locket_construct", 3.14,
                        AttributeModifier.Operation.ADDITION));
            }
        }

        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            double bonus = currentMinutes * 5.0;
            healthAttr.removeModifier(INFINITE_SERIES_HEALTH_UUID);
            healthAttr.addPermanentModifier(new AttributeModifier(
                    INFINITE_SERIES_HEALTH_UUID, "infinite_series_health", bonus,
                    AttributeModifier.Operation.ADDITION));
        } else {
            LOGGER.error("[GeometryLocket] MAX_HEALTH attribute is NULL on player {}", player.getName().getString());
        }

        if (currentMinutes > lastAppliedMinutes) {
            tag.putLong("InfiniteSeriesLastAppliedMinutes", currentMinutes);
        }

        player.getAbilities().mayfly = true;
        player.onUpdateAbilities();
    }

    private void performUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {

        // BUG FIX: curioTick writes NBT each tick → Curios detects stack change → fires onUnequip for same item.
        // Only do cleanup when the item is ACTUALLY being removed from the slot.
        if (!newStack.isEmpty() && newStack.getItem() == stack.getItem()) {
            return;
        }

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
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgepoint.mathmetical", new Object[]{Component.translatable("314点")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.constructofgeometry.ruler",new Object[]{Component.translatable("314%")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgecomprehension.mathmetical", new Object[]{Component.translatable("314%")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.enter"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket0"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket1"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket2"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket3"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket4"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.geometry_locket5"));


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
