package com.mafuyu404.taczaddon.mixin.tacz.v1_1_8;

import com.mafuyu404.taczaddon.client.config.ClientSyncedConfig;
import com.mafuyu404.taczaddon.refit.AttachmentUnlocks;
import com.mafuyu404.taczaddon.storage.VirtualInventory;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.client.gui.components.refit.InventoryAttachmentSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryAttachmentSlot.class)
public abstract class AttachmentLockOverlayMixin {
    @Inject(method = "renderWidget", at = @At("TAIL"))
    private void dimLockedIcon(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ClientSyncedConfig.unlockAttachments) return;
        var slot = (InventoryAttachmentSlot)(Object)this;
        Inventory inventory = ((InventoryAttachmentSlotAccess)slot).taczaddon$getInventory();
        if (!(inventory instanceof VirtualInventory) || slot.getSlotIndex() < 0) return;
        var stack = slot.getItemStack();
        var attachment = IAttachment.getIAttachmentOrNull(stack);
        if (attachment == null || AttachmentUnlocks.contains(inventory.player.getMainHandItem(),
                attachment.getAttachmentId(stack))) return;
        int x = slot.getX() + 1;
        int y = slot.getY() + 1;
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.fill(x, y, x + 16, y + 16, 0xb0303030);
        graphics.pose().popPose();
    }
}
