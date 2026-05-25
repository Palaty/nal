package dev.nal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import dev.nal.NalMod;
import dev.nal.config.NalConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.util.Set;

/**
 * Client-side command /nal
 *
 *   /nal                  – show current status and latency
 *   /nal toggle           – enable / disable the mod
 *   /nal buffer <n>       – set buffer size (256 / 512 / 1024 / 2048 / 4096)
 *   /nal msg              – toggle startup message on/off
 */
public class NalCommand {

    private static final Set<Integer> VALID_SIZES = Set.of(256, 512, 1024, 2048, 4096);

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(
            ClientCommandManager.literal("nal")

                // /nal → show status
                .executes(ctx -> {
                    showStatus(ctx.getSource());
                    return 1;
                })

                // /nal toggle
                .then(ClientCommandManager.literal("toggle")
                    .executes(ctx -> {
                        NalConfig cfg = NalMod.CONFIG;
                        cfg.enabled = !cfg.enabled;
                        cfg.save();

                        if (cfg.enabled) {
                            ctx.getSource().sendFeedback(Component.literal(String.format(
                                "§8[§bNAL§8] §aEnabled §7– Buffer: %d bytes (~%.1fms). §8Reload with F3+T.",
                                cfg.bufferSize, cfg.calculateLatencyMs()
                            )));
                        } else {
                            ctx.getSource().sendFeedback(Component.literal(
                                "§8[§bNAL§8] §cDisabled §7– Minecraft default (~100ms) is active."
                            ));
                        }
                        return 1;
                    }))

                // /nal buffer <size>
                .then(ClientCommandManager.literal("buffer")
                    .then(ClientCommandManager.argument("size", IntegerArgumentType.integer(256, 4096))
                        .executes(ctx -> {
                            int size = IntegerArgumentType.getInteger(ctx, "size");

                            if (!VALID_SIZES.contains(size)) {
                                ctx.getSource().sendFeedback(Component.literal(
                                    "§8[§bNAL§8] §cInvalid size. Allowed: §e256§c, §e512§c, §e1024§c, §e2048§c, §e4096"
                                ));
                                return 0;
                            }

                            NalConfig cfg = NalMod.CONFIG;
                            int old = cfg.bufferSize;
                            cfg.bufferSize = size;
                            cfg.save();

                            double oldMs = (old / 176400.0) * 1000.0;
                            double newMs = cfg.calculateLatencyMs();
                            double totalMs = cfg.estimateTotalLatencyMs();

                            ctx.getSource().sendFeedback(Component.literal(String.format(
                                "§8[§bNAL§8] §aBuffer updated: §7%d → §b%d bytes §7(%.1f → §b%.1f§7ms, total ~§e%.0f§7ms)\n" +
                                "§8Press §eF3+T §8to apply immediately.",
                                old, size, oldMs, newMs, totalMs
                            )));

                            if (size == 256) {
                                ctx.getSource().sendFeedback(Component.literal(
                                    "§c⚠ 256 bytes is very small – may cause audio crackling."
                                ));
                            }
                            return 1;
                        })))

                // /nal msg
                .then(ClientCommandManager.literal("msg")
                    .executes(ctx -> {
                        NalConfig cfg = NalMod.CONFIG;
                        cfg.showStartupMessage = !cfg.showStartupMessage;
                        cfg.save();
                        ctx.getSource().sendFeedback(Component.literal(
                            "§8[§bNAL§8] Startup message: " +
                            (cfg.showStartupMessage ? "§aon" : "§7off")
                        ));
                        return 1;
                    }))
        );
    }

    private static void showStatus(FabricClientCommandSource source) {
        NalConfig cfg = NalMod.CONFIG;

        if (!cfg.enabled) {
            source.sendFeedback(Component.literal(
                "§8[§bNo Audio Latency§8]\n" +
                "§cDisabled §7– Minecraft default (~100ms) is active.\n" +
                "§8Use §e/nal toggle §8to enable."
            ));
            return;
        }

        double bufMs = cfg.calculateLatencyMs();
        double totalMs = cfg.estimateTotalLatencyMs();
        int saved = Math.max(0, 100 - (int) totalMs);
        String label = switch (cfg.bufferSize) {
            case 256  -> "§a(minimal)";
            case 512  -> "§a(low)";
            case 1024 -> "§e(recommended)";
            case 2048 -> "§6(safe)";
            default   -> "§c(default / no effect)";
        };

        source.sendFeedback(Component.literal(String.format(
            "§8[§bNo Audio Latency§8] §aActive\n" +
            "§7Buffer:  §b%d bytes §7%.1fms %s\n" +
            "§7Total:   §e~%.0fms §7(§a-%dms§7 vs. default)\n" +
            "§8/nal buffer <256|512|1024|2048|4096>  ·  /nal toggle",
            cfg.bufferSize, bufMs, label, totalMs, saved
        )));
    }
}
