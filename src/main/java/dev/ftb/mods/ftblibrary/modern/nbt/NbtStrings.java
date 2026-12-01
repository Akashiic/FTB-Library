package dev.ftb.mods.ftblibrary.modern.nbt;

/** Modern {@code StringTag.quoteAndEscape}: an SNBT string literal. */
public final class NbtStrings {

    private NbtStrings() {}

    public static String quoteAndEscape(String input) {
        StringBuilder sb = new StringBuilder(" ");
        char quote = 0;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '\\') {
                sb.append('\\');
            } else if (c == '"' || c == '\'') {
                if (quote == 0) {
                    quote = c == '"' ? '\'' : '"';
                }
                if (quote == c) {
                    sb.append('\\');
                }
            }
            sb.append(c);
        }
        if (quote == 0) {
            quote = '"';
        }
        sb.setCharAt(0, quote);
        sb.append(quote);
        return sb.toString();
    }
}
