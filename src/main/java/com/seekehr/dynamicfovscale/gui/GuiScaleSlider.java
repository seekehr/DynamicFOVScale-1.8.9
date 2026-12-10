package com.seekehr.dynamicfovscale.gui;

import com.seekehr.dynamicfovscale.config.FovConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

/** Slider for a scale between {@link FovConfig#MIN_SCALE} and {@link FovConfig#MAX_SCALE}, shown as a percentage in 5% steps. */
public class GuiScaleSlider extends GuiButton {
    public interface Getter { float get(); }
    public interface Setter { void set(float v); }

    private final String label;
    private final Getter getter;
    private final Setter setter;
    private boolean dragging;

    public GuiScaleSlider(int id, int x, int y, int width, String label, Getter getter, Setter setter) {
        super(id, x, y, width, 20, "");
        this.label = label;
        this.getter = getter;
        this.setter = setter;
        updateText();
    }

    private void updateText() {
        displayString = label + ": " + Math.round(getter.get() * 100) + "%";
    }

    private void setFromMouse(int mouseX) {
        float frac = (float) (mouseX - (xPosition + 4)) / (float) (width - 8);
        frac = Math.max(0.0F, Math.min(1.0F, frac));
        float value = FovConfig.MIN_SCALE + frac * (FovConfig.MAX_SCALE - FovConfig.MIN_SCALE);
        value = Math.round(value * 20.0F) / 20.0F; // 5% steps
        setter.set(FovConfig.clamp(value));
        updateText();
    }

    @Override
    protected int getHoverState(boolean mouseOver) {
        return 0;
    }

    @Override
    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) return;
        if (dragging) setFromMouse(mouseX);
        float frac = (getter.get() - FovConfig.MIN_SCALE) / (FovConfig.MAX_SCALE - FovConfig.MIN_SCALE);
        mc.getTextureManager().bindTexture(buttonTextures);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int knobX = xPosition + (int) (frac * (width - 8));
        drawTexturedModalRect(knobX, yPosition, 0, 66, 4, 20);
        drawTexturedModalRect(knobX + 4, yPosition, 196, 66, 4, 20);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            setFromMouse(mouseX);
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY) {
        dragging = false;
    }

    public void refresh() {
        updateText();
    }
}
