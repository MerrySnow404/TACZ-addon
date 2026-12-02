package com.mafuyu404.taczaddon.refit;

import com.mafuyu404.taczaddon.network.AttachmentUnlockedPacket;
import com.mafuyu404.taczaddon.network.NetworkHandler;
import com.mafuyu404.taczaddon.rule.RuleRegistry;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class AttachmentUnlocks {
    private static final String KEY = "taczaddon:unlocked_attachments";

    public static boolean enabled(ServerPlayer player) {
        var rules = player.level().getGameRules();
        return rules.getBoolean(RuleRegistry.UNLOCK_GUN_ATTACHMENTS)
                && !rules.getBoolean(RuleRegistry.LIBERATE_ATTACHMENT);
    }

    public static boolean contains(ItemStack gun, ResourceLocation id) {
        var entries = gun.getTagElement(KEY);
        return entries != null && entries.getBoolean(id.toString());
    }

    public static boolean applies(ServerPlayer player, ItemStack output) {
        return enabled(player) && IAttachment.getIAttachmentOrNull(output) != null;
    }

    public static boolean validate(ServerPlayer player, ItemStack output) {
        ItemStack held = player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(held);
        if (gun == null || !gun.allowAttachment(held, output)) {
            player.displayClientMessage(Component.translatable("taczaddon.unlock.hold_gun"), true);
            return false;
        }
        if (contains(held, IAttachment.getIAttachmentOrNull(output).getAttachmentId(output))) {
            player.displayClientMessage(Component.translatable("taczaddon.unlock.duplicate"), true);
            return false;
        }
        return true;
    }

    public static void grant(ServerPlayer player, ItemStack output) {
        var id = IAttachment.getIAttachmentOrNull(output).getAttachmentId(output);
        player.getMainHandItem().getOrCreateTagElement(KEY).putBoolean(id.toString(), true);
        player.getInventory().setChanged();
        NetworkHandler.sendToClient(player, new AttachmentUnlockedPacket(output.copyWithCount(1)));
    }
}
