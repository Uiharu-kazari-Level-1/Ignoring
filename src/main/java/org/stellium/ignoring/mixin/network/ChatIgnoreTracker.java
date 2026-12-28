package org.stellium.ignoring.mixin.network;

import net.minecraft.network.chat.PlayerChatMessage;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Shared state for hiding ignored signed-chat messages without cancelling packets. */
public final class ChatIgnoreTracker {
    private static final Set<MessageKey> HIDDEN_MESSAGES = ConcurrentHashMap.newKeySet();

    private ChatIgnoreTracker() {
    }

    public static void markIgnored(UUID sender, int index) {
        HIDDEN_MESSAGES.add(new MessageKey(sender, index));
    }

    public static boolean consumeIgnored(PlayerChatMessage message) {
        return HIDDEN_MESSAGES.remove(new MessageKey(message.sender(), message.link().index()));
    }

    private record MessageKey(UUID sender, int index) {
    }
}
