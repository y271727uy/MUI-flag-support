package com.y271727uy.muifs.mixin.modernui;

import com.y271727uy.muifs.compat.modernui.ModernUIFlagEmojiCompat;
import icyllis.modernui.ModernUI;
import icyllis.modernui.mc.text.GlyphManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;
import java.io.InputStream;

@Pseudo
@Mixin(value = GlyphManager.class, remap = false)
public abstract class GlyphManagerMixin {
    @Redirect(
            method = "cacheEmoji",
            at = @At(
                    value = "INVOKE",
                    target = "Licyllis/modernui/ModernUI;getResourceStream(Ljava/lang/String;Ljava/lang/String;)Ljava/io/InputStream;"
            ),
            remap = false
    )
    private InputStream muifs$openFlagEmoji(ModernUI modernUI, String namespace, String path) throws IOException {
        if ("modernui".equals(namespace)) {
            InputStream stream = ModernUIFlagEmojiCompat.openFlagEmoji(path);
            if (stream != null) {
                return stream;
            }
        }
        return modernUI.getResourceStream(namespace, path);
    }
}
