package com.mafuyu404.taczaddon.network;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Type-safe S2C mirror of the server-owned liberateAttachment gamerule.
 */
public final class LiberateAttachmentStatePacket {
    private final boolean enabled;

    public final boolean unlock;

    public LiberateAttachmentStatePacket(boolean enabled, boolean unlock) {
        this.enabled = enabled;
        this.unlock = unlock;
    }

    public static void encode(
            LiberateAttachmentStatePacket message,
            FriendlyByteBuf buffer
    ) {
        buffer.writeBoolean(message.enabled);
        buffer.writeBoolean(message.unlock);
    }

    public static LiberateAttachmentStatePacket decode(
            FriendlyByteBuf buffer
    ) {
        return new LiberateAttachmentStatePacket(
                buffer.readBoolean(), buffer.readBoolean()
        );
    }

    public boolean enabled() { return enabled; }
}
