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

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mixin(ChatListener.class)
public abstract class ChatListenerMixin {
    private static final Set<MessageKey> ignoring$hiddenMessages = ConcurrentHashMap.newKeySet();

    public static void markIgnored(UUID sender, int index) {
        ignoring$hiddenMessages.add(new MessageKey(sender, index));
    }

    private static boolean consumeIgnored(PlayerChatMessage message) {
        return ignoring$hiddenMessages.remove(new MessageKey(message.sender(), message.link().index()));
    }

    private record MessageKey(UUID sender, int index) {}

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
        // The ignore decision was made in ClientPacketListener immediately before
        // handing this validated packet to ChatListener. Consume it here so delayed
        // chat queues are also handled without re-evaluating mutable config.
        if (consumeIgnored(message)) {
            // Return false so vanilla still acknowledges the signed message as hidden.
            cir.setReturnValue(false);
        }
    }
}
