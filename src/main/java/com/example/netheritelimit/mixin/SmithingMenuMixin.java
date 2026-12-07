package com.example.netheritelimit.mixin;

import com.example.netheritelimit.NetheriteLimit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin {

	private static final int RESULT_SLOT_INDEX = 3;

	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void netheriteLimit$block(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
		ItemStack result = ((AbstractContainerMenu) (Object) this).getSlot(RESULT_SLOT_INDEX).getItem();
		if (NetheriteLimit.isBlocked(result)) {
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.sendSystemMessage(Component.literal(
						"This netherite item has already been crafted on this server. Only one set is allowed."));
			}
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "onTake", at = @At("HEAD"))
	private void netheriteLimit$record(Player player, ItemStack stack, CallbackInfo ci) {
		if (player instanceof ServerPlayer) {
			NetheriteLimit.markCrafted(stack);
		}
	}
}
