package com.medua.apostlesbridgenext.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class MinecraftClientCompat {
    private MinecraftClientCompat() { }

    public static Object getChat(Minecraft client) {
        return client.gui.hud.getChat();
    }

    public static int getGuiTicks(Minecraft client) {
        return client.gui.hud.getGuiTicks();
    }

    public static void setScreen(Minecraft client, Screen screen) {
        client.gui.setScreen(screen);
    }
}
