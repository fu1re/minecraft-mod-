package com.settings1;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SecretSettingsScreen extends Screen {
    private static final int PER_PAGE = 8;

    private final Screen parent;
    private int page = 0;
    private KeyBinding listening = null;

    public SecretSettingsScreen(Screen parent) {
        super(Text.literal("settings 1"));
        this.parent = parent;
    }

    private KeyBinding[] all() {
        return this.client.options.allKeys;
    }

    private Text label(KeyBinding b) {
        if (b == listening) return Text.literal("> press a key <");
        StringBuilder sb = new StringBuilder(Text.translatable(b.getTranslationKey()).getString());
        var extras = MultiBinds.getExtras(b);
        if (extras.isEmpty()) {
            sb.append("   + add key");
        } else {
            sb.append("   [");
            for (int i = 0; i < extras.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(InputUtil.Type.KEYSYM.createFromCode(extras.get(i))
                        .getLocalizedText().getString());
            }
            sb.append("]");
        }
        return Text.literal(sb.toString());
    }

    @Override
    protected void init() {
        KeyBinding[] all = all();
        int pages = Math.max(1, (all.length + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);

        int w = 300;
        int x = (this.width - w) / 2;
        int y = 40;
        int start = page * PER_PAGE;
        int end = Math.min(all.length, start + PER_PAGE);
        for (int i = start; i < end; i++) {
            KeyBinding b = all[i];
            this.addDrawableChild(ButtonWidget.builder(label(b), btn -> {
                listening = b;
                this.clearAndInit();
            }).dimensions(x, y, w, 20).build());
            y += 24;
        }

        int by = this.height - 28;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("< Prev"), btn -> {
            if (page > 0) { page--; this.clearAndInit(); }
        }).dimensions(x, by, 90, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> this.close())
                .dimensions(x + 105, by, 90, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Next >"), btn -> {
            if (page < pages - 1) { page++; this.clearAndInit(); }
        }).dimensions(x + 210, by, 90, 20).build());
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listening != null) {
            if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
                MultiBinds.clear(listening);      // Esc while listening = clear extras
            } else {
                MultiBinds.add(listening, input.key());
            }
            listening = null;
            this.clearAndInit();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Click an action, then press a key. Esc while listening clears extras."),
                this.width / 2, this.height - 44, 0xFFAAAAAA);
    }
}
