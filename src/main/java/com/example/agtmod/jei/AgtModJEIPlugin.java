package com.example.agtmod.jei;

import com.example.agtmod.block.AgtModBlocks;
import com.example.agtmod.entity.MathematicianTier;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.jei.pedestal.PedestalRecipeCategory;
import com.example.agtmod.jei.pedestal.PedestalRecipeWrapper;
import com.example.agtmod.jei.trade.MathematicianTradeRecipe;
import com.example.agtmod.jei.trade.TradeRecipeCategory;
import com.example.agtmod.pedestal.PedestalRecipe;
import com.example.agtmod.pedestal.PedestalRecipes;
import com.example.agtmod.mathgame.trade.MathematicianDraftPaperTradeOffers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class AgtModJEIPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_UID = new ResourceLocation("agtmod", "jei_plugin");

    public static final List<TradeRecipeCategory> TRADE_CATEGORIES = new ArrayList<>();
    public static final List<PedestalRecipeCategory> PEDESTAL_CATEGORIES = new ArrayList<>();

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        TRADE_CATEGORIES.clear();
        for (MathematicianTier tier : TradeRecipeCategory.TIERS) {
            TRADE_CATEGORIES.add(new TradeRecipeCategory(guiHelper, tier));
        }
        registration.addRecipeCategories(TRADE_CATEGORIES.toArray(new TradeRecipeCategory[0]));

        PEDESTAL_CATEGORIES.clear();
        for (int count : List.of(3, 7, 9)) {
            PEDESTAL_CATEGORIES.add(new PedestalRecipeCategory(guiHelper, count));
        }
        registration.addRecipeCategories(PEDESTAL_CATEGORIES.toArray(new PedestalRecipeCategory[0]));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registerTradeRecipes(registration);
        registerPedestalRecipes(registration);
    }

    private void registerTradeRecipes(IRecipeRegistration registration) {
        for (TradeRecipeCategory category : TRADE_CATEGORIES) {
            List<MathematicianTradeRecipe> recipes = new ArrayList<>();
            for (MathematicianDraftPaperTradeOffers.TradeOffer offer :
                    MathematicianDraftPaperTradeOffers.immutableForTier(category.getTier())) {
                recipes.add(new MathematicianTradeRecipe(category.getTier(), offer.costPaper(), offer.result()));
            }
            registration.addRecipes(category.getRecipeType(), recipes);
        }
    }

    private void registerPedestalRecipes(IRecipeRegistration registration) {
        List<PedestalRecipe> allPedestalRecipes = PedestalRecipes.getRecipes();

        for (PedestalRecipeCategory category : PEDESTAL_CATEGORIES) {
            List<PedestalRecipeWrapper> wrappers = new ArrayList<>();
            for (PedestalRecipe pr : allPedestalRecipes) {
                if (pr.pedestalCount() == category.getPedestalCount()) {
                    wrappers.add(new PedestalRecipeWrapper(pr.inputs(), pr.output(), pr.pedestalCount()));
                }
            }
            registration.addRecipes(category.getRecipeType(), wrappers);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(AgtModItems.MATHMETICAL.get()),
                TRADE_CATEGORIES.stream().map(TradeRecipeCategory::getRecipeType).toArray(RecipeType[]::new)
        );
        registration.addRecipeCatalyst(
                new ItemStack(AgtModBlocks.THEOREM_PEDESTAL.get()),
                PEDESTAL_CATEGORIES.stream().map(PedestalRecipeCategory::getRecipeType).toArray(RecipeType[]::new)
        );
    }
}
