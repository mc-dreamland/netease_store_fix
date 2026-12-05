package com.neteasestorefix;

import com.mojang.logging.LogUtils;
import com.netease.mc.mod.network.message.reply.Reply;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.slf4j.Logger;

/**
 * Launcher message 263 (store purchase succeeded). Replaces netease_official's ReplyStoreNotify, whose
 * 1.21.11 handler only logs "Store notification send skipped".
 *
 * <p>{@link Reply} dispatches to the public no-arg {@code handler()} by reflection on the client tick thread.
 */
public class ReplyStoreBuy extends Reply {
    public static final int SMID = 263;

    private static final Logger LOGGER = LogUtils.getLogger();

    public void handler() {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            LOGGER.warn("Store purchase notification received without a server connection; {} not sent", StoreBuyPayload.TYPE.id());
            return;
        }
        // NeoForge refuses to send to a server that has not advertised the channel (minecraft:register or
        // negotiation), and a NeoForge server receiving an unknown channel disconnects the player.
        if (!connection.hasChannel(StoreBuyPayload.TYPE)) {
            LOGGER.warn("Server has not registered {}; store purchase notification not sent", StoreBuyPayload.TYPE.id());
            return;
        }
        ClientPacketDistributor.sendToServer(StoreBuyPayload.INSTANCE);
        LOGGER.info("Sent {} for store purchase", StoreBuyPayload.TYPE.id());
    }
}
