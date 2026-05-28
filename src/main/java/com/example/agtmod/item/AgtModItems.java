package com.example.agtmod.item;

import com.example.agtmod.item.curio.GeometryFootCharmItem;
import com.example.agtmod.item.dimension.ImaginaryCoreItem;
import com.example.agtmod.item.math.TestItem;
import com.example.agtmod.item.weapon.Pen;
import com.example.agtmod.block.AgtModBlocks;
import com.kurome.ageofmythology.item.AOMSkullProps;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.example.agtmod.ExampleMod.MODID;

public class AgtModItems {

    public static DeferredRegister<Item> MODITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static RegistryObject<Item> MATHMETICAL;
    public static RegistryObject<Item> TESTITEM;
    public static RegistryObject<Item> PEN;
    public static RegistryObject<Item> InfinitySwordItem;
    public static RegistryObject<Item> RULER;
    public static RegistryObject<Item> MATHNOTE;
    public static RegistryObject<Item> GEOMETRY_FOOT_CHARM;
    public static RegistryObject<Item> DRAFT_PAPER;
    public static RegistryObject<Item> IMAGINARY_CORE;

    // 新遗物
    public static RegistryObject<Item> ELEMENTS_OF_GEOMETRY;
    public static RegistryObject<Item> NINE_CHAPTERS;
    public static RegistryObject<Item> ELEMENTARY_MATHEMATICS;
    public static RegistryObject<Item> SET_THEORY;
    public static RegistryObject<Item> STATISTICS_CALCULUS;
    public static RegistryObject<Item> NUMBER_THEORY;
    public static RegistryObject<Item> DIFFERENTIAL_GEOMETRY;
    public static RegistryObject<Item> MATHEMATICAL_LOGIC;
    public static RegistryObject<Item> DISCRETE_MATHEMATICS;
    public static RegistryObject<Item> ANALYTIC_GEOMETRY;
    public static RegistryObject<Item> TOPOLOGY_FUNDAMENTALS;
    public static RegistryObject<Item> FUNCTIONAL_ANALYSIS;
    // 食物
    public static RegistryObject<Item> MEMORY_TOAST;
    // 创造物品
    public static RegistryObject<Item> AKASHIC_RECORD;
    public static RegistryObject<Item> THEOREM_PROVER;
    public static RegistryObject<BlockItem> THEOREM_PEDESTAL_ITEM;

    static{
        MATHMETICAL = MODITEMS.register("math_metical",() -> new com.example.agtmod.item.math.Mathmetical(new Item.Properties(),new AOMSkullProps()));
        TESTITEM = MODITEMS.register("test_item",() -> new TestItem(new Item.Properties()));
        PEN = MODITEMS.register("pen",() -> new Pen(new Tier() {
            public int getUses() {
                return 100001;
            }

            public float getSpeed() {
                return 64.0F;
            }

            public float getAttackDamageBonus() {
                return 20.0F;
            }

            public int getLevel() {
                return 8;
            }

            public int getEnchantmentValue() {
                return 50;
            }

            public Ingredient getRepairIngredient() {
                return Ingredient.of(new ItemLike[]{Items.AIR});
            }
        }, new Item.Properties()));
        InfinitySwordItem = MODITEMS.register("infinity_sword", com.example.agtmod.item.math.InfinitySwordItem::new);
        RULER = MODITEMS.register("ruler",() -> new com.example.agtmod.item.math.Ruler(new Item.Properties(),new AOMSkullProps()));
        MATHNOTE = MODITEMS.register("math_note",() -> new com.example.agtmod.item.math.MathNote(new Item.Properties(),new AOMSkullProps()));
        GEOMETRY_FOOT_CHARM = MODITEMS.register("geometry_foot_charm", () -> new GeometryFootCharmItem(new Item.Properties()));
        DRAFT_PAPER = MODITEMS.register("draft_paper", () -> new Item(new Item.Properties()));
        IMAGINARY_CORE = MODITEMS.register(
                "imaginary_core",
                () -> new ImaginaryCoreItem(new Item.Properties().stacksTo(1)));

        // 新遗物
        ELEMENTS_OF_GEOMETRY = MODITEMS.register("elements_of_geometry", () -> new com.example.agtmod.item.math.ElementsOfGeometry(new Item.Properties(), new AOMSkullProps()));
        NINE_CHAPTERS = MODITEMS.register("nine_chapters", () -> new com.example.agtmod.item.math.NineChapters(new Item.Properties(), new AOMSkullProps()));
        ELEMENTARY_MATHEMATICS = MODITEMS.register("elementary_mathematics", () -> new com.example.agtmod.item.math.ElementaryMathematics(new Item.Properties(), new AOMSkullProps()));
        SET_THEORY = MODITEMS.register("set_theory", () -> new com.example.agtmod.item.math.SetTheory(new Item.Properties(), new AOMSkullProps()));
        STATISTICS_CALCULUS = MODITEMS.register("statistics_calculus", () -> new com.example.agtmod.item.math.StatisticsCalculus(new Item.Properties(), new AOMSkullProps()));
        NUMBER_THEORY = MODITEMS.register("number_theory", () -> new com.example.agtmod.item.math.NumberTheory(new Item.Properties(), new AOMSkullProps()));
        DIFFERENTIAL_GEOMETRY = MODITEMS.register("differential_geometry", () -> new com.example.agtmod.item.math.DifferentialGeometry(new Item.Properties(), new AOMSkullProps()));
        MATHEMATICAL_LOGIC = MODITEMS.register("mathematical_logic", () -> new com.example.agtmod.item.math.MathematicalLogic(new Item.Properties(), new AOMSkullProps()));
        DISCRETE_MATHEMATICS = MODITEMS.register("discrete_mathematics", () -> new com.example.agtmod.item.math.DiscreteMathematics(new Item.Properties(), new AOMSkullProps()));
        ANALYTIC_GEOMETRY = MODITEMS.register("analytic_geometry", () -> new com.example.agtmod.item.math.AnalyticGeometry(new Item.Properties(), new AOMSkullProps()));
        TOPOLOGY_FUNDAMENTALS = MODITEMS.register("topology_fundamentals", () -> new com.example.agtmod.item.math.TopologyFundamentals(new Item.Properties(), new AOMSkullProps()));
        FUNCTIONAL_ANALYSIS = MODITEMS.register("functional_analysis", () -> new com.example.agtmod.item.math.FunctionalAnalysis(new Item.Properties(), new AOMSkullProps()));
        // 食物
        MEMORY_TOAST = MODITEMS.register("memory_toast", () -> new com.example.agtmod.item.math.MemoryToast(new Item.Properties()));
        // 创造物品
        AKASHIC_RECORD = MODITEMS.register("akashic_record", () -> new com.example.agtmod.item.math.AkashicRecord(new Item.Properties()));
        THEOREM_PROVER = MODITEMS.register("theorem_prover",
                () -> new Item(new Item.Properties().stacksTo(1)));
        THEOREM_PEDESTAL_ITEM = MODITEMS.register("theorem_pedestal",
                () -> new BlockItem(AgtModBlocks.THEOREM_PEDESTAL.get(), new Item.Properties()));
    }

}
