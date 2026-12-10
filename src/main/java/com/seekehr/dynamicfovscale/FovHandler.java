package com.seekehr.dynamicfovscale;

import com.seekehr.dynamicfovscale.config.FovConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.UUID;

/**
 * Recomputes the dynamic FOV multiplier (the value vanilla calls the "FOV modifier") with per-source scales.
 * <p>
 * Only the multiplier is touched, never the base FOV from options.txt, so FOV values above 110
 * (options.txt {@code fov} above 1.0, e.g. set by another FOV changer mod) keep working.
 * With every scale at 1.0 the result is identical to vanilla.
 */
public class FovHandler {
    /** Vanilla's sprinting speed boost modifier (operation 2, amount 0.3). */
    private static final UUID SPRINT_UUID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
    private static final double SPRINT_BOOST = 0.3D;
    private static final float FLY_BOOST = 0.1F;

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onFovUpdate(FOVUpdateEvent event) {
        if (!FovConfig.enabled) return;
        event.newfov = computeModifier(event.entity);
    }

    public static float computeModifier(EntityPlayer player) {
        float f = 1.0F;

        if (player.capabilities.isFlying) {
            f *= 1.0F + FLY_BOOST * FovConfig.flyScale;
        }

        float walkSpeed = player.capabilities.getWalkSpeed();
        IAttributeInstance speedAttr = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (walkSpeed != 0.0F && speedAttr != null) {
            double attr = speedAttr.getAttributeValue();
            boolean sprinting = speedAttr.getModifier(SPRINT_UUID) != null;
            // Operation-2 modifiers multiply the final value, so dividing removes the sprint boost exactly.
            if (sprinting) attr /= 1.0D + SPRINT_BOOST;

            // Speed effect and any other movement modifiers (slowness gives a ratio below 1).
            double speedRatio = 1.0D + (attr / walkSpeed - 1.0D) * FovConfig.speedScale;
            double sprintRatio = sprinting ? 1.0D + SPRINT_BOOST * FovConfig.sprintScale : 1.0D;

            // Vanilla: f *= (attr / walkSpeed + 1) / 2
            f = (float) (f * ((speedRatio * sprintRatio + 1.0D) / 2.0D));
        }

        if (Float.isNaN(f) || Float.isInfinite(f)) f = 1.0F;

        // Vanilla bow zoom, left unchanged.
        if (player.isUsingItem() && player.getItemInUse() != null && player.getItemInUse().getItem() == Items.bow) {
            float pull = player.getItemInUseDuration() / 20.0F;
            pull = pull > 1.0F ? 1.0F : pull * pull;
            f *= 1.0F - pull * 0.15F;
        }

        return f;
    }
}
