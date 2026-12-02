package com.mafuyu404.taczaddon.mixin.tacz.v1_1_8;

import com.mafuyu404.taczaddon.refit.AttachmentUnlocks;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.inventory.GunSmithTableMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.RegistryAccess;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GunSmithTableMenu.class, remap = false)
public abstract class GunSmithUnlockMixin {
    @Inject(method = "lambda$doCraft$4", at = @At("HEAD"), cancellable = true)
    private void validate(Player player, GunSmithTableRecipe recipe, IItemHandler inventory, CallbackInfo ci) {
        if (player instanceof ServerPlayer server) {
            ItemStack output = recipe.getResultItem(player.level().registryAccess());
            if (AttachmentUnlocks.applies(server, output) && !AttachmentUnlocks.validate(server, output)) ci.cancel();
        }
    }

    @Redirect(method = "lambda$doCraft$4", at = @At(value = "INVOKE",
            target = "Lcom/tacz/guns/crafting/GunSmithTableRecipe;getResultItem(Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack grant(GunSmithTableRecipe recipe, RegistryAccess registry, Player player,
                            GunSmithTableRecipe selected, IItemHandler inventory) {
        ItemStack output = recipe.getResultItem(registry);
        if (player instanceof ServerPlayer server && AttachmentUnlocks.applies(server, output)) {
            AttachmentUnlocks.grant(server, output);
            return ItemStack.EMPTY;
        }
        return output;
    }
}
