package org.example.demo.services.gw2;

import java.util.Base64;
import java.util.OptionalLong;

/**
 * Decodes the item IDs embedded in Guild Wars 2 chat links such as
 * {@code [&amp;AgEdbwAA]} (item 28445).
 */
public final class ChatLinkDecoder {

    private ChatLinkDecoder() {
    }

    public static OptionalLong decodeItemId(String input) {
        if (input == null) {
            return OptionalLong.empty();
        }

        String text = input.trim();
        if (text.isEmpty()) {
            return OptionalLong.empty();
        }

        if (text.chars().allMatch(Character::isDigit)) {
            try {
                return OptionalLong.of(Long.parseLong(text));
            } catch (NumberFormatException exception) {
                return OptionalLong.empty();
            }
        }

        int ampersand = text.indexOf('&');
        if (ampersand >= 0) {
            text = text.substring(ampersand + 1);
        }
        text = text.replace("[", "")
                .replace("]", "")
                .replace("&", "")
                .replace(" ", "")
                .trim();

        try {
            byte[] data = Base64.getDecoder().decode(text);
            if (data.length >= 6 && data[0] == 0x02) {
                long id = (data[2] & 0xFFL)
                        | ((data[3] & 0xFFL) << 8)
                        | ((data[4] & 0xFFL) << 16)
                        | ((data[5] & 0xFFL) << 24);
                return OptionalLong.of(id);
            }
        } catch (IllegalArgumentException ignored) {
            // Not a chat link; the caller will fall back to name search.
        }

        return OptionalLong.empty();
    }
}
