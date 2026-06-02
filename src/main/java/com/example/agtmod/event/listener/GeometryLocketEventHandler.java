package com.example.agtmod.event.listener;

import com.example.agtmod.ExampleMod;
import com.example.agtmod.damage.TrueDamageService;
import com.example.agtmod.item.curio.GeometryLocketItem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class GeometryLocketEventHandler {

    private static final Random RANDOM = new Random();

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
            if (!GeometryLocketItem.isPlayerWearingLocket(player)) return;

            DamageSource source = event.getSource();
            LivingEntity attacker = null;
            if (source.getEntity() instanceof LivingEntity living) {
                attacker = living;
            }

            float originalDamage = event.getAmount();
            if (originalDamage <= 0) return;

            boolean quantumTriggered = false;

            if (player.getPersistentData().getBoolean("agtmod_quantum_toggle") && attacker != null) {
                if (RANDOM.nextFloat() < 0.8f) {
                    quantumTriggered = true;
                    Vec3 attackerLook = attacker.getLookAngle();
                    Vec3 behind = attacker.position().add(
                            -attackerLook.x * 2.0, 0.0, -attackerLook.z * 2.0
                    );
                    player.teleportTo(behind.x, behind.y, behind.z);
                    player.fallDistance = 0;
                }
            }

            if (RANDOM.nextFloat() < 0.8f) {
                event.setAmount(0);
                player.heal(originalDamage);
                if (attacker != null) {
                    TrueDamageService.applyDirectFromAttacker(attacker, originalDamage, player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END || event.player.level().isClientSide()) return;
        Player player = event.player;

        if (GeometryLocketItem.isPlayerWearingLocket(player)) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }
    }
}
