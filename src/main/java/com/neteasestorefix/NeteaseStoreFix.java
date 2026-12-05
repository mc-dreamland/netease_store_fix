package com.neteasestorefix;

import com.mojang.logging.LogUtils;
import com.netease.mc.mod.network.socket.NetworkHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

@Mod(value = NeteaseStoreFix.MOD_ID, dist = Dist.CLIENT)
public final class NeteaseStoreFix {
    public static final String MOD_ID = "netease_store_fix";

    private static final Logger LOGGER = LogUtils.getLogger();

    public NeteaseStoreFix(IEventBus modBus) {
        modBus.addListener(NeteaseStoreFix::registerPayloads);
        modBus.addListener(NeteaseStoreFix::clientSetup);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Optional: servers without storemod:buy (vanilla or NeoForge) must still accept the connection.
        // NeoForge requires a server-side handler for serverbound payloads; this mod is client-only, so it never runs.
        event.registrar("1.0")
            .optional()
            .playToServer(StoreBuyPayload.TYPE, StoreBuyPayload.STREAM_CODEC, (payload, context) -> {});
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // netease_official registers 263 in its constructor only on network servers (GameType == 2); keep that gate.
            // Replacing the entry (not adding a second one) means the notification is still sent once if NetEase restores it.
            if (!NetworkHandler.replyHashMap.containsKey(ReplyStoreBuy.SMID)) {
                return;
            }
            NetworkHandler.networkHandler.register(ReplyStoreBuy.SMID, new ReplyStoreBuy());
            LOGGER.info("Replaced store notification handler {}; purchases now send {}", ReplyStoreBuy.SMID, StoreBuyPayload.TYPE.id());
        });
    }
}
