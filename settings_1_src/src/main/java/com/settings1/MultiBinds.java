package com.settings1;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.settings1.mixin.KeyBindingAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MultiBinds {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir().resolve("settings_1_binds.json");

    /** translation key of a binding -> extra GLFW key codes */
    private static final Map<String, List<Integer>> EXTRA = new HashMap<>();

    private MultiBinds() {}

    public static List<Integer> getExtras(KeyBinding b) {
        return EXTRA.getOrDefault(b.getTranslationKey(), List.of());
    }

    public static void add(KeyBinding b, int code) {
        List<Integer> list = EXTRA.computeIfAbsent(b.getTranslationKey(), k -> new ArrayList<>());
        if (!list.contains(code)) list.add(code);
        save();
    }

    public static void clear(KeyBinding b) {
        EXTRA.remove(b.getTranslationKey());
        save();
    }

    // ---- instant dispatch (called straight from the key event) ----

    public static void onKeyPressed(InputUtil.Key key) {
        if (EXTRA.isEmpty()) return;
        for (KeyBinding b : matching(key)) {
            KeyBindingAccessor acc = (KeyBindingAccessor) b;
            acc.settings1$setTimesPressed(acc.settings1$getTimesPressed() + 1);
        }
    }

    public static void onKeyStateChanged(InputUtil.Key key, boolean pressed) {
        if (EXTRA.isEmpty()) return;
        for (KeyBinding b : matching(key)) {
            b.setPressed(pressed);
        }
    }

    private static List<KeyBinding> matching(InputUtil.Key key) {
        List<KeyBinding> out = new ArrayList<>(2);
        if (key.getCategory() != InputUtil.Type.KEYSYM) return out;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return out;

        int code = key.getCode();
        for (KeyBinding b : mc.options.allKeys) {
            List<Integer> extras = EXTRA.get(b.getTranslationKey());
            if (extras == null || !extras.contains(code)) continue;
            // don't double fire if the normal bind is already this key
            InputUtil.Key bound = ((KeyBindingAccessor) b).settings1$getBoundKey();
            if (bound.getCategory() == InputUtil.Type.KEYSYM && bound.getCode() == code) continue;
            out.add(b);
        }
        return out;
    }

    // ---- persistence ----

    public static void load() {
        EXTRA.clear();
        try {
            if (!Files.exists(FILE)) return;
            try (BufferedReader r = Files.newBufferedReader(FILE)) {
                Map<String, List<Integer>> loaded = GSON.fromJson(
                        r, new TypeToken<Map<String, List<Integer>>>() {}.getType());
                if (loaded != null) EXTRA.putAll(loaded);
            }
        } catch (Exception e) {
            System.err.println("[settings_1] failed to load binds: " + e);
        }
    }

    public static void save() {
        try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(EXTRA, w);
        } catch (Exception e) {
            System.err.println("[settings_1] failed to save binds: " + e);
        }
    }
}
