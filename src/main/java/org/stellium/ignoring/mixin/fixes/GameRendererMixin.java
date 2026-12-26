package org.stellium.ignoring.mixin.fixes;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.stellium.ignoring.entity.EntityCaptures;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"), method = "render()V")
    private void ignoring$disableEntityCaptureForGui(GuiRenderer instance, Operation<Void> original) {
        EntityCaptures.MAIN.setEnabled(false);
        try { original.call(instance); }
        finally { EntityCaptures.MAIN.setEnabled(true); }
    }
}
