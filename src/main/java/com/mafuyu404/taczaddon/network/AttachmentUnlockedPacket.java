package com.mafuyu404.taczaddon.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public record AttachmentUnlockedPacket(ItemStack icon) {
    public static void encode(AttachmentUnlockedPacket message, FriendlyByteBuf buffer) {
        buffer.writeItem(message.icon());
    }

    public static AttachmentUnlockedPacket decode(FriendlyByteBuf buffer) {
        return new AttachmentUnlockedPacket(buffer.readItem());
    }
}
