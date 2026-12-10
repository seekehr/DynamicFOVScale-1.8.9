package com.seekehr.dynamicfovscale;

import com.seekehr.dynamicfovscale.command.DynamicFOVScaleCommand;
import com.seekehr.dynamicfovscale.config.FovConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = DynamicFOVScale.MODID, name = DynamicFOVScale.NAME, clientSideOnly = true, useMetadata = true)
public class DynamicFOVScale {
    public static final String MODID = "dynamicfovscale";
    public static final String NAME = "DynamicFOVScale";

    /** GUI to open on the next client tick (opening it directly from a command gets overwritten when chat closes). */
    private static GuiScreen pendingGui;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        FovConfig.load(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new FovHandler());
        MinecraftForge.EVENT_BUS.register(this);
        ClientCommandHandler.instance.registerCommand(new DynamicFOVScaleCommand());
    }

    public static void openGuiNextTick(GuiScreen gui) {
        pendingGui = gui;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && pendingGui != null) {
            Minecraft.getMinecraft().displayGuiScreen(pendingGui);
            pendingGui = null;
        }
    }
}
