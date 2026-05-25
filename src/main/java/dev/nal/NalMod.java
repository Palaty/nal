package dev.nal;

import dev.nal.command.NalCommand;
import dev.nal.config.NalConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NalMod implements ClientModInitializer {

    public static final String MOD_ID = "nal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static NalConfig CONFIG;

    private static boolean startupMessageSent = false;

    @Override
    public void onInitializeClient() {
        CONFIG = NalConfig.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            NalCommand.register(dispatcher)
        );

        // Send startup message once the player is in a world
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (startupMessageSent) return;
            if (client.player == null) return;
            startupMessageSent = true;
            sendStartupMessage(client);
        });

        LOGGER.info("[NAL] Loaded. Enabled={}, Buffer={}B", CONFIG.enabled, CONFIG.bufferSize);
    }

    private static void sendStartupMessage(Minecraft client) {
        if (!CONFIG.showStartupMessage) return;

        if (!CONFIG.enabled) {
            client.player.displayClientMessage(
                Component.literal("§8[§bNAL§8] §cDisabled§7. Use /nal toggle to enable."),
                false
            );
            return;
        }

        double bufMs = CONFIG.calculateLatencyMs();
        double totalMs = CONFIG.estimateTotalLatencyMs();

        client.player.displayClientMessage(
            Component.literal(String.format(
                "§8[§bNo Audio Latency§8] §aLoaded successfully\n" +
                "§7Buffer: §b%d bytes §7(~%.1fms) · Total: §e~%.0fms\n" +
                "§8Details: §e/nal §8· Toggle: §e/nal toggle",
                CONFIG.bufferSize, bufMs, totalMs
            )),
            false
        );
    }

    public static void applyBufferSize() {
        LOGGER.info("[NAL] Buffer -> {}B (~{}ms). Reload with F3+T.",
            CONFIG.bufferSize, String.format("%.1f", CONFIG.calculateLatencyMs()));
    }
}
