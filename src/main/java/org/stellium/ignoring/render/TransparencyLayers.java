package org.stellium.ignoring.render;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.Identifier;
import org.stellium.ignoring.config.IgnoringConfig;
import org.stellium.ignoring.entity.EntityCaptures;
import org.stellium.ignoring.mixin.accessor.RenderTypeAccessor;
import org.stellium.ignoring.mixin.accessor.RenderSetupAccessor;
import org.stellium.ignoring.mixin.accessor.TextureBindingAccessor;
import java.util.Map;
import java.util.function.Supplier;

public class TransparencyLayers {
    static { IgnoringConfig.init(); }

    public static RenderType getArmorLayer(boolean cull, Identifier texture, Supplier<RenderType> original) {
        if (canReplaceRenderLayer()) {
            return cull ? RenderTypes.entityTranslucentCull(texture) : RenderTypes.entityTranslucent(texture);
        }
        return original.get();
    }

    public static RenderType getLayer(Identifier texture, Supplier<RenderType> original) {
        if (canReplaceRenderLayer()) return RenderTypes.entityTranslucentCull(texture);
        return original.get();
    }

    public static RenderType getItemLayer(RenderType original) {
        if (!canReplaceRenderLayer()) return original;
        Identifier texture = getTextureLocation(original);
        if (TextureAtlas.LOCATION_BLOCKS.equals(texture)) return Sheets.translucentBlockItemSheet();
        return Sheets.translucentItemSheet();
    }

    public static RenderType getItemLayer(Supplier<RenderType> original) {
        return getItemLayer(original.get());
    }

    private static Identifier getTextureLocation(RenderType layer) {
        try {
            Map<String, Object> textures = ((RenderSetupAccessor) (Object) ((RenderTypeAccessor) (Object) layer).ignoring$getState()).ignoring$getTextures();
            if (textures == null || textures.isEmpty()) return null;
            Object textureSpec = textures.values().iterator().next();
            return ((TextureBindingAccessor) textureSpec).ignoring$getLocation();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean canReplaceRenderLayer() {
        IgnoringConfig config;
        try { config = IgnoringConfig.get(); } catch (Exception e) { return false; }
        if (config == null || !config.ignoreRender) return false;
        Entity entity = EntityCaptures.MAIN.getEntity();
        return entity != null && config.shouldIgnorePlayer(entity);
    }
}
