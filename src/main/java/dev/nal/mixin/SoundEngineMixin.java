package dev.nal.mixin;

import dev.nal.NalMod;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;

/**
 * Patches the audio buffer size constants inside SoundEngine.
 *
 * Minecraft default: 4096 bytes → ~23ms buffer latency
 * NAL default:       1024 bytes → ~6ms  buffer latency
 *
 * The patch reads the value from NalConfig at runtime,
 * so changes via /nal buffer take effect after F3+T.
 */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

    @ModifyConstant(
        method = "*",
        constant = @Constant(intValue = 4096)
    )
    private int patchBuffer4096(int original) {
        if (!NalMod.CONFIG.enabled) return original;
        NalMod.LOGGER.debug("[NAL] Patching buffer constant 4096 -> {}", NalMod.CONFIG.bufferSize);
        return NalMod.CONFIG.bufferSize;
    }

    @ModifyConstant(
        method = "*",
        constant = @Constant(intValue = 8192)
    )
    private int patchBuffer8192(int original) {
        if (!NalMod.CONFIG.enabled) return original;
        return NalMod.CONFIG.bufferSize * 2;
    }
}
