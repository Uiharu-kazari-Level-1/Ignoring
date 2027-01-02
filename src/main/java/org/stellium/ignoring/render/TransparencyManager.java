package org.stellium.ignoring.render;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.stellium.ignoring.config.IgnoringConfig;
import org.stellium.ignoring.util.ArgbUtils;

public class TransparencyManager {
    public static int getTranslucentArgb(Entity entity, int original) {
        if (!IgnoringConfig.get().ignoreRender) return original;
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        ClientLevel world = client.level;
        Vec3 cameraPos = client.gameRenderer.mainCamera().position();
        Vec3 entityPos = entity.position();
        if (player == null || world == null) return original;
        if (player.equals(entity)) return getColorForYourself(original);
        if (entity.isInvisibleTo(player)) return original;
        return ArgbUtils.swapAlpha(original, getAlpha(cameraPos, entityPos));
    }

    private static int getAlpha(Vec3 cameraPos, Vec3 entityPos) {
        float hidingActivationDistance = 4.0F;
        float fullHidingDistance = 2.8F;
        float minHidingValue = 0.2F;
        float distance = calculateDistance(cameraPos, entityPos);
        if (hidingActivationDistance <= 0F) return 255;
        float a = hidingActivationDistance - fullHidingDistance;
        float b = distance - fullHidingDistance;
        if (a <= 0F || b <= 0F) return (int) (minHidingValue * 255F);
        if (b >= a) return 255;
        float alpha = minHidingValue + ((1F - minHidingValue) * (b / a));
        return (int) (Math.max(0F, Math.min(1F, alpha)) * 255F);
    }

    private static int getColorForYourself(int original) {
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) return ArgbUtils.swapAlpha(original, (int) (255F * 0.2F));
        return original;
    }

    public static float calculateDistance(Vec3 cameraPos, Vec3 entityPos) {
        float f = (float)(cameraPos.x() - entityPos.x());
        float g = (float)(cameraPos.y() - entityPos.y());
        float h = (float)(cameraPos.z() - entityPos.z());
        return Mth.sqrt(f * f + g * g + h * h);
    }

    public static boolean canRenderTransparencyShadow(Entity entity) {
        IgnoringConfig config = IgnoringConfig.get();
        return config.ignoreRender && config.shouldIgnorePlayer(entity);
    }
}
