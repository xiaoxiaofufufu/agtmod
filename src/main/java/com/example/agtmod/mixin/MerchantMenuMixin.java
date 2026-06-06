package com.example.agtmod.mixin;

import com.example.agtmod.mathgame.trade.DraftPaperMerchant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuMixin {

    @Shadow
    private Merchant trader;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void agtmod_stillValid(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (this.trader instanceof DraftPaperMerchant dm) {
            cir.setReturnValue(dm.isTradingStillValid(player));
        }
    }
}
