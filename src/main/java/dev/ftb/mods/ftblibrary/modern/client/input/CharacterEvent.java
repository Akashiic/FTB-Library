package dev.ftb.mods.ftblibrary.modern.client.input;

import net.minecraft.util.ChatAllowedCharacters;

/** The modern {@code CharacterEvent} (MC 26.1): a typed character, from 1.7.10's keyboard event character. */
public record CharacterEvent(int codepoint, int modifiers) {

    public String codepointAsString() {
        return new String(Character.toChars(codepoint));
    }

    public boolean isAllowedChatCharacter() {
        return codepoint < 0x10000 && ChatAllowedCharacters.isAllowedCharacter((char) codepoint);
    }
}
