package com.example.agtmod.particle;



import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HurtParticle extends TextureSheetParticle {



        protected HurtParticle(ClientLevel level, double x, double y, double z,
                                 double xSpeed, double ySpeed, double zSpeed) {
            super(level, x, y, z, xSpeed, ySpeed, zSpeed);

            this.gravity = 0.9F;
            this.friction = 0.9F;
            this.quadSize = 0.15F + (random.nextFloat() * 0.1F);
            this.lifetime = 15 + random.nextInt(10);
        }

        @Override
        public ParticleRenderType getRenderType() {
            // 使用半透明渲染类型
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }





}


