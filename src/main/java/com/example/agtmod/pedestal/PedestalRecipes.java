package com.example.agtmod.pedestal;

import com.example.agtmod.item.AgtModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class PedestalRecipes {

    private static List<PedestalRecipe> recipes = null;

    private PedestalRecipes() {}

    private static ItemStack modStack(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return new ItemStack(item != null ? item : Items.AIR);
    }

    private static List<PedestalRecipe> buildRecipes() {
        List<PedestalRecipe> list = new ArrayList<>();

        list.add(new PedestalRecipe(
                List.of(new ItemStack(Items.DIAMOND), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_INGOT)),
                new ItemStack(Items.EMERALD, 1),
                3
        ));
        list.add(new PedestalRecipe(
                List.of(new ItemStack(Items.REDSTONE), new ItemStack(Items.GLOWSTONE_DUST), new ItemStack(Items.LAPIS_LAZULI)),
                new ItemStack(Items.DIAMOND, 1),
                3
        ));
        list.add(new PedestalRecipe(
                List.of(new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.BLAZE_POWDER), new ItemStack(Items.GHAST_TEAR)),
                new ItemStack(Items.NETHER_STAR, 1),
                3
        ));
        list.add(new PedestalRecipe(
                List.of(new ItemStack(Items.OAK_LOG), new ItemStack(Items.STONE), new ItemStack(Items.COAL)),
                new ItemStack(Items.IRON_INGOT, 2),
                3
        ));

        // 几何原本：锋利V武器阵
        addElementsOfGeometryRecipe(list);
        // 解析几何原理：维度Boss遗物阵
        addAnalyticGeometryRecipe(list);
        // 拓扑学基础：六星阵
        addTopologyFundamentalsRecipe(list);
        // 数论概论：书库阵
        addNumberTheoryRecipe(list);
        // 泛函分析通论：九宫阵
        addFunctionalAnalysisRecipe(list);

        return list;
    }

    private static void addElementsOfGeometryRecipe(List<PedestalRecipe> list) {
        ItemStack sharpNetheriteSword = new ItemStack(Items.NETHERITE_SWORD);
        sharpNetheriteSword.enchant(Enchantments.SHARPNESS, 5);

        ItemStack sharpGlassSword = modStack("twilightforest:glass_sword");
        sharpGlassSword.enchant(Enchantments.SHARPNESS, 5);

        ItemStack ruinedBook = modStack("iron_spellbooks:ruined_book");

        ItemStack sharpBook = new ItemStack(Items.ENCHANTED_BOOK);
        sharpBook.enchant(Enchantments.SHARPNESS, 5);

        ItemStack netherStar = new ItemStack(Items.NETHER_STAR);

        ItemStack sharpNetheriteAxe = new ItemStack(Items.NETHERITE_AXE);
        sharpNetheriteAxe.enchant(Enchantments.SHARPNESS, 5);

        ItemStack sharpNetheriteKnife = modStack("farmersdelight:netherite_knife");
        sharpNetheriteKnife.enchant(Enchantments.SHARPNESS, 5);

        list.add(new PedestalRecipe(
                List.of(sharpNetheriteSword, sharpGlassSword, ruinedBook, sharpBook, netherStar, sharpNetheriteAxe, sharpNetheriteKnife),
                new ItemStack(AgtModItems.ELEMENTS_OF_GEOMETRY.get()),
                7
        ));
    }

    private static void addAnalyticGeometryRecipe(List<PedestalRecipe> list) {
        list.add(new PedestalRecipe(
                List.of(
                        modStack("goety_revelation:broken_halo"),
                        modStack("goety:corruption_focus"),
                        modStack("iron_spellbooks:netherite_spell_book"),
                        modStack("iron_spellbooks:dragonskin_spell_book"),
                        modStack("ageofmythology:minecraft_ender_dragon_item"),
                        modStack("ageofmythology:cataclysm_the_leviathan_item"),
                        modStack("ageofmythology:bosses_of_mass_destruction_gauntlet_item")
                ),
                new ItemStack(AgtModItems.ANALYTIC_GEOMETRY.get()),
                7
        ));
    }

    private static void addTopologyFundamentalsRecipe(List<PedestalRecipe> list) {
        list.add(new PedestalRecipe(
                List.of(
                        new ItemStack(Items.LEAD),
                        modStack("ageofmythology:winter_star"),
                        modStack("ageofmythology:sanctum_star"),
                        modStack("ageofmythology:flesh_star"),
                        modStack("ageofmythology:blaze_star"),
                        modStack("ageofmythology:arcane_star"),
                        modStack("ageofmythology:chaos_star")
                ),
                new ItemStack(AgtModItems.TOPOLOGY_FUNDAMENTALS.get()),
                7
        ));
    }

    private static void addNumberTheoryRecipe(List<PedestalRecipe> list) {
        list.add(new PedestalRecipe(
                List.of(
                        new ItemStack(Items.BOOK),
                        new ItemStack(AgtModItems.NINE_CHAPTERS.get()),
                        new ItemStack(Items.BOOK),
                        new ItemStack(Items.HEART_OF_THE_SEA),
                        new ItemStack(AgtModItems.ELEMENTARY_MATHEMATICS.get()),
                        new ItemStack(Items.BOOK),
                        new ItemStack(Items.BOOK),
                        new ItemStack(Items.DIAMOND),
                        new ItemStack(Items.BOOK)
                ),
                new ItemStack(AgtModItems.NUMBER_THEORY.get()),
                9
        ));
    }

    private static void addFunctionalAnalysisRecipe(List<PedestalRecipe> list) {
        list.add(new PedestalRecipe(
                List.of(
                        modStack("cataclysm:enderite_block"),
                        new ItemStack(Items.OBSIDIAN),
                        new ItemStack(Items.GLOWSTONE),
                        new ItemStack(Items.ENDER_EYE),
                        new ItemStack(Items.DIAMOND),
                        modStack("deepdarker:heart_of_the_deep"),
                        new ItemStack(AgtModItems.TOPOLOGY_FUNDAMENTALS.get()),
                        modStack("ageofmythology:nature_shard"),
                        modStack("ageofmythology:dead_shard")
                ),
                new ItemStack(AgtModItems.FUNCTIONAL_ANALYSIS.get()),
                9
        ));
    }

    public static ItemStack getResult(List<ItemStack> inputs, int pedestalCount) {
        if (recipes == null) {
            recipes = buildRecipes();
        }
        for (PedestalRecipe recipe : recipes) {
            if (recipe.pedestalCount() == pedestalCount && recipe.matches(inputs)) {
                return recipe.output().copy();
            }
        }
        return ItemStack.EMPTY;
    }

    public static void addRecipe(PedestalRecipe recipe) {
        if (recipes == null) {
            recipes = buildRecipes();
        }
        recipes.add(recipe);
    }

    public static List<PedestalRecipe> getRecipes() {
        if (recipes == null) {
            recipes = buildRecipes();
        }
        return List.copyOf(recipes);
    }
}
