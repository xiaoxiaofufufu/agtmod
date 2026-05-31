package com.example.agtmod.item.math;

import com.example.agtmod.ability.MathAbilityConfig;
import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import com.example.agtmod.config.AgtModItemsConfig;
import com.example.agtmod.enums.MobVariant;
import com.example.agtmod.item.AgtModItems;
import com.kurome.ageofmythology.config.CurioUtils;
import com.kurome.ageofmythology.item.AOMRelicItem;
import com.kurome.ageofmythology.item.AOMSkullProps;
import com.kurome.ageofmythology.model.Ability;
import com.kurome.ageofmythology.model.AbilitySupplier;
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

import java.util.List;
import java.util.function.Consumer;

public class MathNote extends AOMRelicItem implements IsolatedTooltipTarget  {


    public MathNote(Properties properties, AOMSkullProps props) {
        super(properties.rarity(Rarity.EPIC), props.clearAll()
                .add(AgtModItemsConfig.getKnowledgePointModifier(MobVariant.MATH_NOTE.getSkullType(), 66, AttributeModifier.Operation.ADDITION))
                .add(AgtModItemsConfig.getKnowledgeComprehensionModifier(MobVariant.MATH_NOTE.getSkullType(), 0.66, AttributeModifier.Operation.ADDITION))
                .add(AgtModItemsConfig.getConstructOfGeometryModifier(MobVariant.MATH_NOTE.getSkullType(),0.66,AttributeModifier.Operation.ADDITION)));
    }

    public static void appendAbility(List<Ability> list) {
        AbilitySupplier<Boolean, Player> supplier = (player) -> {
            return CurioUtils.isEquipSkullCurio(player, (Item) AgtModItems.MATHNOTE.get());
        };
        list.add(MathAbilityConfig.activeBrainSpell().setAbilitySupplier(supplier));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.mathonte.ability"));
        pTooltipComponents.add(Component.literal(""));
        if (Screen.hasShiftDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgepoint.mathmetical", new Object[]{Component.translatable("66点")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.knowledgecomprehension.mathmetical", new Object[]{Component.translatable("66%")}));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.constructofgeometry.ruler",new Object[]{Component.translatable("66%")}));
        } else if (Screen.hasControlDown()) {
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.mathnote"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.mathnote1"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.mathnote2"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.mathnote3"));
            pTooltipComponents.add(Component.translatable("agtmod.tooltip.math.desc.mathnote4"));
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
