package org.stellium.ignoring.mixin.network;

import org.stellium.ignoring.network.ChatIgnoreTracker;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.ChatType.Bound;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
        // The ignore decision was made at the packet-handler boundary. Consume it
        // here so vanilla still processes and acknowledges the signed message.
        if (ChatIgnoreTracker.consumeIgnored(message)) {
            cir.setReturnValue(false);
        }
    }
}
