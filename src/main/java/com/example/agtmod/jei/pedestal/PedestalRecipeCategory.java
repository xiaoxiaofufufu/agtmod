package com.example.agtmod.jei.pedestal;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.block.AgtModBlocks;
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

public class PedestalRecipeCategory implements IRecipeCategory<PedestalRecipeWrapper> {

    private final int pedestalCount;
    private final RecipeType<PedestalRecipeWrapper> recipeType;
    private final IDrawable background;
    private final IDrawable icon;

    public PedestalRecipeCategory(IGuiHelper guiHelper, int pedestalCount) {
        this.pedestalCount = pedestalCount;
        this.recipeType = RecipeType.create(ExampleMod.MODID, "pedestal_" + pedestalCount, PedestalRecipeWrapper.class);
        this.background = guiHelper.createBlankDrawable(116, 80);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(AgtModBlocks.THEOREM_PEDESTAL.get()));
    }

    public int getPedestalCount() {
        return pedestalCount;
    }

    @Override
    public RecipeType<PedestalRecipeWrapper> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.agtmod.pedestal." + pedestalCount);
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
    public void setRecipe(IRecipeLayoutBuilder builder, PedestalRecipeWrapper recipe, IFocusGroup focuses) {
        int centerX = 42;
        int centerY = 40;
        int radius = 26;
        int count = recipe.pedestalCount();
        List<ItemStack> inputs = recipe.inputs();

        for (int i = 0; i < count && i < inputs.size(); i++) {
            double angle = 2 * Math.PI * i / count - Math.PI / 2;
            int x = centerX + (int) (radius * Math.cos(angle));
            int y = centerY + (int) (radius * Math.sin(angle));
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .addItemStack(inputs.get(i));
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 90, 32)
                .addItemStack(recipe.output());
    }
}
