package com.example.netheritelimit.mixin;

import com.example.netheritelimit.NetheriteLimit;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void netheriteLimit$block(Player player, boolean hasItem, CallbackInfoReturnable<Boolean> cir) {
        ItemCombinerMenu menu = (ItemCombinerMenu) (Object) this;
        if (!(menu instanceof SmithingMenu)) return;

        ItemStack result = menu.getSlot(menu.getResultSlot()).getItem();
        if (NetheriteLimit.isBlocked(result)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.literal(
                    "This netherite item has already been crafted on this server. Only one set is allowed."));
            }
            cir.setReturnValue(false);
        }
    }
}
