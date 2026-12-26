package org.stellium.ignoring.mixin.player;

import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.stellium.ignoring.config.IgnoringConfig;
import org.stellium.ignoring.entity.EntityCaptures;
import static org.stellium.ignoring.util.ArgbUtils.swapAlpha;

/**
 * Minecraft 26.3 builds name-tag text in SubmitNodeCollection rather than
 * the removed NameTagFeatureRenderer.Storage implementation.
 */
@Mixin(SubmitNodeCollection.class)
public class NameTagStorageMixin {
    @ModifyArg(
        method = "nameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V"
        ),
        index = 4
    )
    private static int ignoring$adjustLabelColor(int color) {
        if (EntityCaptures.MAIN.getEntity() == null) return color;
        return swapAlpha(color, IgnoringConfig.get().transparency);
    }

    @ModifyArg(
        method = "nameTag",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer$Content$Text;<init>(FFLnet/minecraft/util/FormattedCharSequence;ZIII)V"
        ),
        index = 5
    )
    private static int ignoring$adjustLabelBackgroundColor(int backgroundColor) {
        if (EntityCaptures.MAIN.getEntity() == null) return backgroundColor;
        return swapAlpha(backgroundColor, IgnoringConfig.get().transparency);
    }
}
