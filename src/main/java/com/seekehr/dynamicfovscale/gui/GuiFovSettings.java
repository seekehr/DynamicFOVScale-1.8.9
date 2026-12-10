package com.seekehr.dynamicfovscale.gui;

import com.seekehr.dynamicfovscale.config.FovConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiFovSettings extends GuiScreen {
    private static final int ID_TOGGLE = 0;
    private static final int ID_SPRINT = 1;
    private static final int ID_FLY = 2;
    private static final int ID_SPEED = 3;
    private static final int ID_RESET = 4;
    private static final int ID_DONE = 5;

    private GuiButton toggleButton;

    @Override
    public void initGui() {
        buttonList.clear();
        int x = width / 2 - 100;
        int y = height / 4 + 8;

        toggleButton = new GuiButton(ID_TOGGLE, x, y, 200, 20, "");
        buttonList.add(toggleButton);
        buttonList.add(new GuiScaleSlider(ID_SPRINT, x, y + 26, 200, "Sprinting FOV",
                () -> FovConfig.sprintScale, v -> FovConfig.sprintScale = v));
        buttonList.add(new GuiScaleSlider(ID_FLY, x, y + 50, 200, "Flying FOV",
                () -> FovConfig.flyScale, v -> FovConfig.flyScale = v));
        buttonList.add(new GuiScaleSlider(ID_SPEED, x, y + 74, 200, "Speed Effect FOV",
                () -> FovConfig.speedScale, v -> FovConfig.speedScale = v));
        buttonList.add(new GuiButton(ID_RESET, x, y + 104, 98, 20, "Reset"));
        buttonList.add(new GuiButton(ID_DONE, x + 102, y + 104, 98, 20, "Done"));
        updateToggle();
    }

    private void updateToggle() {
        toggleButton.displayString = "Custom Dynamic FOV: " + (FovConfig.enabled ? "§aON" : "§cOFF");
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case ID_TOGGLE:
                FovConfig.enabled = !FovConfig.enabled;
                updateToggle();
                break;
            case ID_RESET:
                FovConfig.reset();
                updateToggle();
                for (GuiButton b : buttonList) {
                    if (b instanceof GuiScaleSlider) ((GuiScaleSlider) b).refresh();
                }
                break;
            case ID_DONE:
                mc.displayGuiScreen(null);
                break;
        }
    }

    @Override
    public void onGuiClosed() {
        FovConfig.save();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "DynamicFOVScale", width / 2, height / 4 - 30, 0xFFFFFF);
        float fov = mc.gameSettings.fovSetting;
        String info = String.format("Base FOV: %.0f  (options.txt fov:%.2f)", fov, (fov - 70.0F) / 40.0F);
        drawCenteredString(fontRendererObj, info, width / 2, height / 4 - 16, 0xA0A0A0);
        drawCenteredString(fontRendererObj, "100% = vanilla, 0% = no FOV change", width / 2, height / 4 + 134 + 8, 0x808080);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
