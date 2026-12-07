package com.settings1.mixin;

import com.settings1.MultiBinds;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin {
    @Inject(method = "onKeyPressed", at = @At("HEAD"))
    private static void settings1$onKeyPressed(InputUtil.Key key, CallbackInfo ci) {
        MultiBinds.onKeyPressed(key);
    }

    @Inject(method = "setKeyPressed", at = @At("HEAD"))
    private static void settings1$setKeyPressed(InputUtil.Key key, boolean pressed, CallbackInfo ci) {
        MultiBinds.onKeyStateChanged(key, pressed);
    }
}
