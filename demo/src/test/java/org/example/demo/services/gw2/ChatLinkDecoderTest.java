package org.example.demo.services.gw2;

import org.junit.jupiter.api.Test;

import java.util.OptionalLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatLinkDecoderTest {

    @Test
    void decodesAnItemChatLink() {
        assertEquals(OptionalLong.of(28_445), ChatLinkDecoder.decodeItemId("[&AgEdbwAA]"));
    }

    @Test
    void acceptsAPlainNumericId() {
        assertEquals(OptionalLong.of(28_445), ChatLinkDecoder.decodeItemId("28445"));
    }

    @Test
    void ignoresInvalidInput() {
        assertTrue(ChatLinkDecoder.decodeItemId(null).isEmpty());
        assertTrue(ChatLinkDecoder.decodeItemId("").isEmpty());
        assertTrue(ChatLinkDecoder.decodeItemId("not a link").isEmpty());
        assertTrue(ChatLinkDecoder.decodeItemId("99999999999999999999999").isEmpty());
    }

    @Test
    void ignoresChatLinksThatAreNotItems() {
        assertTrue(ChatLinkDecoder.decodeItemId("[&AQAAAAAA]").isEmpty());
    }
}
