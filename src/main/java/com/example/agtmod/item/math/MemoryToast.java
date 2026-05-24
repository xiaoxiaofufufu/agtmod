package com.example.agtmod.item.math;

import com.example.agtmod.client.font.CustomDynamicFont;
import com.example.agtmod.client.tooltip.IsolatedTooltipTarget;
import net.minecraft.client.gui.Font;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class MemoryToast extends Item implements IsolatedTooltipTarget {

    private static final FoodProperties FOOD = new FoodProperties.Builder()
            .nutrition(5)
            .saturationMod(0.6F)
            .build();

    public MemoryToast(Properties properties) {
        super(properties.food(FOOD));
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