package com.essde342.altmanager.mixin;

import com.essde342.altmanager.AltManagerScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Inject(method = "init", at = @At("TAIL"))
    private void triggerAltManager$addButton(CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        int x = screen.width - 112;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Alt Manager"), button ->
                MinecraftClient.getInstance().setScreen(new AltManagerScreen(screen)))
                .dimensions(x, 8, 104, 20)
                .build());
    }
}
