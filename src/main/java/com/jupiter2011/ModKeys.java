package com.jupiter2011;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/** Клавиша M физически совпадает с «Ь» в русской раскладке. */
public class ModKeys {
    public static final KeyMapping MAP = new KeyMapping("key.jupiter2011.map",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, "key.categories.jupiter2011");
}
