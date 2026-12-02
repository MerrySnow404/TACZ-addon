package com.mafuyu404.taczaddon.client;

import com.mafuyu404.taczaddon.network.AttachmentUnlockedPacket;
import com.mafuyu404.taczaddon.client.ui.ItemIconToast;
import net.minecraft.network.chat.Component;
import com.mafuyu404.taczaddon.client.gunsmith.ClientGunSmithPacketHandler;
import com.mafuyu404.taczaddon.client.refit.ClientLiberateAttachmentHandler;
import com.mafuyu404.taczaddon.client.refit.ClientRefitPacketHandler;
import com.mafuyu404.taczaddon.network.ClientPacketReceiver;
import com.mafuyu404.taczaddon.network.GunSmithCraftResultPacket;
import com.mafuyu404.taczaddon.network.GunSmithSourceSnapshotPacket;
import com.mafuyu404.taczaddon.network.LiberateAttachmentStatePacket;
import com.mafuyu404.taczaddon.network.RefitSourceSnapshotPacket;
import com.mafuyu404.taczaddon.network.ServerFeatureConfigSyncPacket;

public final class ClientPacketHandlers implements ClientPacketReceiver {
    @Override
    public void receive(GunSmithCraftResultPacket message) { ClientGunSmithPacketHandler.handleCraftResult(message); }
    @Override
    public void receive(GunSmithSourceSnapshotPacket message) { ClientGunSmithPacketHandler.handleSourceSnapshot(message); }
    @Override
    public void receive(RefitSourceSnapshotPacket message) { ClientRefitPacketHandler.handleSourceSnapshot(message); }
    @Override
    public void receive(ServerFeatureConfigSyncPacket message) { ClientGunSmithPacketHandler.handleConfigSync(message); }
    @Override
    public void receive(AttachmentUnlockedPacket message) {
        ItemIconToast.show(Component.translatable("taczaddon.unlock.success"),
                message.icon().getHoverName(), message.icon());
    }

    @Override
    public void receive(LiberateAttachmentStatePacket message) { ClientLiberateAttachmentHandler.handle(message.enabled(), message.unlock); }
}
