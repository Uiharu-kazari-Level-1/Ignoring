package org.stellium.ignoring.mixin.network;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType.Bound;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.stellium.ignoring.config.IgnoringConfig;

import java.time.Instant;

@Mixin(ChatListener.class)
public abstract class ChatListenerMixin {
    // Keep signed-chat filtering in the display stage; never cancel the inbound packet.
    @Inject(method = "showMessageToPlayer", at = @At("HEAD"), cancellable = true)
    private void ignoring$filterPlayerChat(
            Bound boundChatType,
            PlayerChatMessage message,
            Component decoratedMessage,
            GameProfile sender,
            boolean onlyShowSecure,
            Instant received,
            CallbackInfoReturnable<Boolean> cir
    ) {
        IgnoringConfig config = IgnoringConfig.get();
        if (config.ignoreChat && config.isPlayerIgnored(sender.name())) {
            // Return false so ChatListener still marks the signed message as processed.
            cir.setReturnValue(false);
        }
    }
}
