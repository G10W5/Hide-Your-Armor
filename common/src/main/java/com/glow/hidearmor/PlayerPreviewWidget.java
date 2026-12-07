package com.glow.hidearmor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class PlayerPreviewWidget extends AbstractWidget {

    public PlayerPreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
    }

    private int slideYOffset = 0;

    public void setSlideYOffset(int slideYOffset) {
        this.slideYOffset = slideYOffset;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;

        // Note: context.fill() respects the active ctx.pose() translation applied by HideArmorScreen,
        // so the box and border must be drawn at this.getY(). GuiEntityRenderState ignores ctx.pose()
        // and uses raw screen bounds, so extractEntityInInventoryFollowsMouse adds slideYOffset.
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();

        // Draw background
        context.fill(x, y, x + w, y + h, 0xFF000000);

        // Draw border manually
        int borderColor = 0xFFC0C0C0;
        context.fill(x, y, x + w, y + 1, borderColor);
        context.fill(x, y + h - 1, x + w, y + h, borderColor);
        context.fill(x, y, x + 1, y + h, borderColor);
        context.fill(x + w - 1, y, x + w, y + h, borderColor);

        // Draw entity in screen coordinates
        int entityY = y + slideYOffset;
        int size = Math.min(w, h) / 2;
        InventoryScreen.extractEntityInInventoryFollowsMouse(
                context, x, entityY, x + w, entityY + h,
                (int) (size * 0.8), 0.0625f, (float) mouseX, (float) (mouseY + slideYOffset),
                client.player);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput builder) {
    }
}
