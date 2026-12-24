package com.gravityfruit.client;

import com.gravityfruit.GravityFruitMod;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyBinding KEY_Z;
    public static KeyBinding KEY_X;
    public static KeyBinding KEY_C;
    public static KeyBinding KEY_V;
    public static KeyBinding KEY_F;

    public static void register() {
        String category = "category." + GravityFruitMod.MOD_ID + ".abilities";
        KEY_Z = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + GravityFruitMod.MOD_ID + ".z", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, category));
        KEY_X = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + GravityFruitMod.MOD_ID + ".x", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, category));
        KEY_C = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + GravityFruitMod.MOD_ID + ".c", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        KEY_V = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + GravityFruitMod.MOD_ID + ".v", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));
        KEY_F = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + GravityFruitMod.MOD_ID + ".f", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, category));
    }
}
