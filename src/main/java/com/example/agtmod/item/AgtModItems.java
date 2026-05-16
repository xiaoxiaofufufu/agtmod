package com.example.agtmod.item;

import com.example.agtmod.item.curio.GeometryFootCharmItem;
import com.example.agtmod.item.dimension.ImaginaryCoreItem;
import com.example.agtmod.item.math.TestItem;
import com.example.agtmod.item.weapon.Pen;
import com.kurome.ageofmythology.item.AOMSkullProps;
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
    /** 数学家答题奖励与商店货币 */
    public static RegistryObject<Item> DRAFT_PAPER;
    /** 长按进入星空平原维度 */
    public static RegistryObject<Item> IMAGINARY_CORE;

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
    }

}
