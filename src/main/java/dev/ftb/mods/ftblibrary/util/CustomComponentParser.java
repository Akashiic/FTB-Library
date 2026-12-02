package dev.ftb.mods.ftblibrary.util;

import java.util.Map;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;

public interface CustomComponentParser {

    Component parse(String string, Map<String, String> properties);
}
