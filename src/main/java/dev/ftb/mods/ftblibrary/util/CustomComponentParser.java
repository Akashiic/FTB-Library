package dev.ftb.mods.ftblibrary.util;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;

import java.util.Map;

public interface CustomComponentParser {
    Component parse(String string, Map<String, String> properties);
}