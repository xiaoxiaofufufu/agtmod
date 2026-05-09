package com.example.agtmod.particle;



import com.example.agtmod.ExampleMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class RegisterParticle {
    @SubscribeEvent
    public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
        // 注册粒子提供器，关联纹理集
        event.registerSpriteSet(ModParticles.HURT_PARTICLE.get(), (spriteSet) ->(particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            HurtParticle particle = new HurtParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(spriteSet); // 从纹理集中随机选择
            return particle;
        });
        event.registerSpriteSet(ModParticles.RAY_MATH_PARTICLE.get(), (spriteSet) -> (particleType, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            RayMathParticle particle = new RayMathParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(spriteSet);
            return particle;
        });
    }
}
