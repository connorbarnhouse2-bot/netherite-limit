package com.example.netheritelimit.mixin;

import com.example.netheritelimit.NetheriteLimit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {
    @Inject(method = "onTake", at = @At("HEAD"))
    private void netheriteLimit$record(Player player, ItemStack stack, CallbackInfo ci) {
        if (player instanceof ServerPlayer) {
            NetheriteLimit.markCrafted(stack);
        }
    }
}
