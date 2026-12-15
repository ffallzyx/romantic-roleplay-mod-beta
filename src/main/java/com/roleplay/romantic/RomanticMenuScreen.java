package com.roleplay.romantic;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RomanticMenuScreen extends Screen {
    private final OpenRomanticMenuPayload data;

    public RomanticMenuScreen(OpenRomanticMenuPayload data) {
        super(Component.literal("Interaksi dengan " + data.targetName()));
        this.data = data;
    }

    @Override
    protected void init() {
        int btnW = 140;
        int btnH = 22;
        int gapX = 10;
        int gapY = 6;
        int leftX = this.width / 2 - btnW - gapX / 2;
        int rightX = this.width / 2 + gapX / 2;
        int y = this.height / 2 - 70;

        if (data.hasPendingRequest()) {
            this.addRenderableWidget(Button.builder(Component.literal("Terima Gandengan"), btn -> sendAction("ACCEPT"))
                    .bounds(leftX, y, btnW, btnH).build());
            this.addRenderableWidget(Button.builder(Component.literal("Tolak"), btn -> sendAction("DECLINE"))
                    .bounds(rightX, y, btnW, btnH).build());
            y += btnH + gapY + 4;
        }

        if (data.isHoldingHands()) {
            this.addRenderableWidget(Button.builder(Component.literal("Lepas Gandengan"), btn -> sendAction("RELEASE"))
                    .bounds(leftX, y, btnW, btnH).build());
        } else {
            this.addRenderableWidget(Button.builder(Component.literal("Gandeng Tangan"), btn -> sendAction("HOLD_HAND"))
                    .bounds(leftX, y, btnW, btnH).build());
        }

        this.addRenderableWidget(Button.builder(Component.literal("Peluk"), btn -> sendAction("HUG"))
                .bounds(rightX, y, btnW, btnH).build());
        y += btnH + gapY;

        this.addRenderableWidget(Button.builder(Component.literal("Peluk dari Belakang"), btn -> sendAction("BACK_HUG"))
                .bounds(leftX, y, btnW, btnH).build());
        this.addRenderableWidget(Button.builder(Component.literal("Piggyback (Gendong)"), btn -> sendAction("PIGGYBACK"))
                .bounds(rightX, y, btnW, btnH).build());
        y += btnH + gapY;

        this.addRenderableWidget(Button.builder(Component.literal("Cium (Kiss)"), btn -> sendAction("KISS"))
                .bounds(leftX, y, btnW, btnH).build());
        this.addRenderableWidget(Button.builder(Component.literal("Elus Kepala"), btn -> sendAction("HEADPAT"))
                .bounds(rightX, y, btnW, btnH).build());
        y += btnH + gapY;

        if (data.targetSleeping()) {
            this.addRenderableWidget(Button.builder(Component.literal("Tidur Bersama"), btn -> sendAction("CO_SLEEP"))
                    .bounds(leftX, y, btnW * 2 + gapX, btnH).build());
            y += btnH + gapY;
        }

        this.addRenderableWidget(Button.builder(Component.literal("Tutup"), btn -> this.onClose())
                .bounds(this.width / 2 - 50, y + 6, 100, btnH).build());
    }

    private void sendAction(String action) {
        ClientPlayNetworking.send(new RomanticActionPayload(data.targetEntityId(), action));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 96, 0xFFFFB6C1);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
