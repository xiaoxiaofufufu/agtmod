package com.example.agtmod.jei.trade;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class TradeRecipeCategory implements IRecipeCategory<MathematicianTradeRecipe> {

    private final MathematicianTier tier;
    private final RecipeType<MathematicianTradeRecipe> recipeType;
    private final IDrawable background;
    private final IDrawable icon;

    public static final List<MathematicianTier> TIERS = List.of(
            MathematicianTier.HOBBYIST, MathematicianTier.STUDENT,
            MathematicianTier.SCHOLAR, MathematicianTier.LAUREATE,
            MathematicianTier.PARAGON
    );

    public TradeRecipeCategory(IGuiHelper guiHelper, MathematicianTier tier) {
        this.tier = tier;
        this.recipeType = RecipeType.create(ExampleMod.MODID, "trader_" + tier.name().toLowerCase(), MathematicianTradeRecipe.class);
        this.background = guiHelper.createBlankDrawable(80, 40);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(AgtModItems.DRAFT_PAPER.get()));
    }

    public MathematicianTier getTier() {
        return tier;
    }

    @Override
    public RecipeType<MathematicianTradeRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.agtmod.trader." + tier.name().toLowerCase());
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MathematicianTradeRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 5, 11)
                .addItemStack(new ItemStack(AgtModItems.DRAFT_PAPER.get(), recipe.draftPaperCost()));

        builder.addSlot(RecipeIngredientRole.OUTPUT, 60, 11)
                .addItemStack(recipe.result());
    }
}
