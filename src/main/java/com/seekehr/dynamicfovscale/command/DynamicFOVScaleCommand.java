package com.seekehr.dynamicfovscale.command;

import com.seekehr.dynamicfovscale.DynamicFOVScale;
import com.seekehr.dynamicfovscale.config.FovConfig;
import com.seekehr.dynamicfovscale.gui.GuiFovSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DynamicFOVScaleCommand extends CommandBase {
    private static final String PREFIX = "§b[DFS] §r";

    @Override
    public String getCommandName() {
        return "dynamicfovscale";
    }

    @Override
    public List<String> getCommandAliases() {
        return Collections.singletonList("dfs");
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/dfs [sprint|fly|speed <0-200>] [toggle] [reset]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            DynamicFOVScale.openGuiNextTick(new GuiFovSettings());
            return;
        }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "toggle":
                FovConfig.enabled = !FovConfig.enabled;
                FovConfig.save();
                msg(sender, "Custom dynamic FOV " + (FovConfig.enabled ? "§aenabled" : "§cdisabled"));
                return;
            case "reset":
                FovConfig.reset();
                FovConfig.save();
                msg(sender, "Reset all scales to 100%.");
                return;
            case "sprint":
            case "fly":
            case "speed":
                if (args.length < 2) {
                    msg(sender, sub + " = " + Math.round(get(sub) * 100) + "%");
                    return;
                }
                float value = FovConfig.clamp((float) parseDouble(args[1].replace("%", ""), 0, 200) / 100.0F);
                set(sub, value);
                FovConfig.save();
                msg(sender, sub + " FOV scale set to " + Math.round(value * 100) + "%");
                return;
            default:
                throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static float get(String key) {
        switch (key) {
            case "sprint": return FovConfig.sprintScale;
            case "fly": return FovConfig.flyScale;
            default: return FovConfig.speedScale;
        }
    }

    private static void set(String key, float v) {
        switch (key) {
            case "sprint": FovConfig.sprintScale = v; break;
            case "fly": FovConfig.flyScale = v; break;
            default: FovConfig.speedScale = v; break;
        }
    }

    private static void msg(ICommandSender sender, String text) {
        sender.addChatMessage(new ChatComponentText(PREFIX + text));
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, Arrays.asList("sprint", "fly", "speed", "toggle", "reset"));
        }
        return null;
    }
}
