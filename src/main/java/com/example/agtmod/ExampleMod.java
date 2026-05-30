package com.example.agtmod;

import com.example.agtmod.agent.AgentAttacher;
import com.example.agtmod.attribute.ModAttributes;
import com.example.agtmod.block.AgtModBlocks;
import com.example.agtmod.block.entity.ModBlockEntities;
import com.example.agtmod.entity.ModEntities;
import com.example.agtmod.item.AgtModItems;
import com.example.agtmod.particle.ModParticles;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import com.example.agtmod.network.ModNetwork;
import com.example.agtmod.world.dimension.StarFlatDimensionEntry;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(ExampleMod.MODID)
public class ExampleMod {
    public static final String MODID = "agtmod";
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("agt_tab", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> AgtModItems.GEOMETRY_LOCKET.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(AgtModItems.ELEMENTARY_MATHEMATICS.get());
                output.accept(AgtModItems.MATHMETICAL.get());
                output.accept(AgtModItems.NINE_CHAPTERS.get());
                output.accept(AgtModItems.ELEMENTS_OF_GEOMETRY.get());
                output.accept(AgtModItems.SET_THEORY.get());
                output.accept(AgtModItems.NUMBER_THEORY.get());
                output.accept(AgtModItems.STATISTICS_CALCULUS.get());
                output.accept(AgtModItems.ANALYTIC_GEOMETRY.get());
                output.accept(AgtModItems.DISCRETE_MATHEMATICS.get());
                output.accept(AgtModItems.MATHEMATICAL_LOGIC.get());
                output.accept(AgtModItems.TOPOLOGY_FUNDAMENTALS.get());
                output.accept(AgtModItems.DIFFERENTIAL_GEOMETRY.get());
                output.accept(AgtModItems.FUNCTIONAL_ANALYSIS.get());
                output.accept(AgtModItems.RULER.get());
                output.accept(AgtModItems.PEN.get());
                output.accept(AgtModItems.InfinitySwordItem.get());
                output.accept(AgtModItems.MATHNOTE.get());
                output.accept(AgtModItems.GEOMETRY_LOCKET.get());
                output.accept(AgtModItems.MEMORY_TOAST.get());
                output.accept(AgtModItems.DRAFT_PAPER.get());
                output.accept(AgtModItems.THEOREM_PROVER.get());
                output.accept(AgtModItems.THEOREM_PEDESTAL_ITEM.get());
                output.accept(AgtModItems.IMAGINARY_CORE.get());
            })
            .build());

    public ExampleMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ExampleMod::onEntityAttributeModification);

        AgtModItems.MODITEMS.register(modEventBus);
        AgtModBlocks.MODBLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        ModAttributes.ATTRIBUTES.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private static void addPlayerAttrIfAbsent(EntityAttributeModificationEvent event, Attribute attribute, double value) {
        if (!event.has(EntityType.PLAYER, attribute)) {
            event.add(EntityType.PLAYER, attribute, value);
        }
    }

    /** 原版 {@link EntityType#PLAYER} 已在 {@link net.minecraft.world.entity.ai.attributes.DefaultAttributes} 注册，不可用 {@link net.minecraftforge.event.entity.EntityAttributeCreationEvent#put} 覆盖。 */
    private static void onEntityAttributeModification(final EntityAttributeModificationEvent event) {
        addPlayerAttrIfAbsent(event, ModAttributes.MATH_DAMAGE.get(), 0.0D);
        addPlayerAttrIfAbsent(event, ModAttributes.MATH_REAL_DAMAGE.get(), 0.0D);
        addPlayerAttrIfAbsent(event, ModAttributes.KNOWLEDGE_POINT.get(), 0.0D);
        addPlayerAttrIfAbsent(event, ModAttributes.KNOWLEDGE_COMPREHENSION.get(), 1.0D);
        addPlayerAttrIfAbsent(event,ModAttributes.CONSTRUCT_OF_GEOMETRY.get(), 1.0D);
        addPlayerAttrIfAbsent(event,ModAttributes.DEDUCTION_OF_DAMAGE.get(),0.0D);
    }
    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            StarFlatDimensionEntry.bootstrap();
            CuriosApi.registerCurio(AgtModItems.GEOMETRY_LOCKET.get(), (ICurioItem) AgtModItems.GEOMETRY_LOCKET.get());
            AgentAttacher.attach();
        });
    }
}
