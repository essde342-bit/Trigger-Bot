package com.essde342.altmanager;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class AltManagerScreen extends Screen {
    private static final int ROW_HEIGHT = 25;
    private static final int MAX_ROWS = 7;

    private final Screen parent;
    private TextFieldWidget nameField;
    private String status = "";
    private int scrollOffset;

    public AltManagerScreen(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int panelWidth = Math.min(340, width - 24);
        int left = center - panelWidth / 2;

        nameField = addDrawableChild(new TextFieldWidget(
                textRenderer, left, 48, panelWidth - 86, 20, Text.literal("Offline name")));
        nameField.setMaxLength(16);
        nameField.setPlaceholder(Text.literal("3–16 letters, numbers or _"));

        addDrawableChild(ButtonWidget.builder(Text.literal("Add"), button -> addProfile())
                .dimensions(left + panelWidth - 80, 48, 80, 20).build());

        rebuildProfileButtons(left, panelWidth);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 50, height - 30, 100, 20).build());
    }

    private void rebuildProfileButtons(int left, int panelWidth) {
        List<String> profiles = AltProfiles.all();
        int maxOffset = Math.max(0, profiles.size() - MAX_ROWS);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxOffset));

        int startY = 91;
        int end = Math.min(profiles.size(), scrollOffset + MAX_ROWS);
        for (int i = scrollOffset; i < end; i++) {
            String profile = profiles.get(i);
            int rowY = startY + (i - scrollOffset) * ROW_HEIGHT;
            boolean selected = profile.equalsIgnoreCase(AltProfiles.currentName());

            addDrawableChild(ButtonWidget.builder(
                    Text.literal((selected ? "» " : "") + profile),
                    button -> selectProfile(profile))
                    .dimensions(left, rowY, panelWidth - 76, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> {
                AltProfiles.remove(profile);
                status = "Removed " + profile;
                clearAndInit();
            }).dimensions(left + panelWidth - 70, rowY, 70, 20).build());
        }
    }

    private void addProfile() {
        String name = nameField.getText().trim();
        if (AltProfiles.add(name)) {
            status = "Added " + name;
            nameField.setText("");
            clearAndInit();
        } else {
            status = "Invalid name or profile already exists";
        }
    }

    private void selectProfile(String name) {
        if (AltProfiles.select(name)) {
            status = "Selected " + name + " (local profile)";
            clearAndInit();
        } else {
            status = "Could not select profile";
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxOffset = Math.max(0, AltProfiles.all().size() - MAX_ROWS);
        if (mouseY >= 86 && mouseY < height - 42 && maxOffset > 0) {
            scrollOffset = (int) Math.max(0, Math.min(maxOffset,
                    scrollOffset + (verticalAmount < 0 ? 1 : -1)));
            clearAndInit();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int center = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, title, center, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Local offline profiles: " + AltProfiles.all().size()),
                center, 32, 0xA0A0A0);
        if (!status.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(status),
                    center, height - 48, 0x80D080);
        }
        super.render(context, mouseX, mouseY, delta);
    }
}
