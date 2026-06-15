package com.aimassist.client;

import com.aimassist.config.AimAssistConfig;
import com.aimassist.screen.ConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

public class AimAssistMod implements ClientModInitializer {

    public static final String MOD_ID = "aimassist";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openConfigKey;
    private static KeyBinding toggleAssistKey;

    @Override
    public void onInitializeClient() {
        AimAssistConfig.load();

        // Keybind: open config screen (default: G)
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aimassist.open_config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.aimassist"
        ));

        // Keybind: toggle aim assist on/off (default: H)
        toggleAssistKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aimassist.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.aimassist"
        ));

        // Per-tick client event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Handle config screen open
            while (openConfigKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ConfigScreen(null));
                }
            }

            // Handle toggle
            while (toggleAssistKey.wasPressed()) {
                AimAssistConfig.INSTANCE.enabled = !AimAssistConfig.INSTANCE.enabled;
                AimAssistConfig.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            net.minecraft.text.Text.literal(
                                    "§b[AimAssist] §f" + (AimAssistConfig.INSTANCE.enabled ? "§aEnabled" : "§cDisabled")
                            ), true
                    );
                }
            }

            // Run aim assist logic
            if (AimAssistConfig.INSTANCE.enabled) {
                applyAimAssist(client);
            }
        });

        LOGGER.info("AimAssist mod loaded. Press G to configure, H to toggle.");
    }

    private void applyAimAssist(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        if (client.currentScreen != null) return; // Don't run when a screen is open

        PlayerEntity localPlayer = client.player;
        AimAssistConfig cfg = AimAssistConfig.INSTANCE;

        double range = cfg.detectionRange;
        float strength = cfg.assistStrength / 100f; // 0.0 – 1.0

        // Gather all OTHER players within range
        List<PlayerEntity> candidates = client.world.getEntitiesByClass(
                PlayerEntity.class,
                localPlayer.getBoundingBox().expand(range),
                p -> p != localPlayer && !p.isSpectator() && !p.isDead()
        );

        if (candidates.isEmpty()) return;

        // Find the closest player to the current crosshair direction
        PlayerEntity target = getClosestToCrosshair(localPlayer, candidates, cfg.fovDegrees);
        if (target == null) return;

        // Calculate the angle delta toward the target's eye level
        Vec3d eyePos = localPlayer.getEyePos();
        Vec3d targetPos = target.getEyePos();
        Vec3d delta = targetPos.subtract(eyePos);

        double horizontalDist = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float targetYaw = (float) (MathHelper.atan2(-delta.x, delta.z) * (180.0 / Math.PI));
        float targetPitch = (float) (-MathHelper.atan2(delta.y, horizontalDist) * (180.0 / Math.PI));

        float currentYaw = localPlayer.getYaw();
        float currentPitch = localPlayer.getPitch();

        // Wrap yaw delta to [-180, 180]
        float yawDelta = MathHelper.wrapDegrees(targetYaw - currentYaw);
        float pitchDelta = targetPitch - currentPitch;

        // Apply smooth lerp scaled by strength
        float lerpFactor = strength * 0.15f; // Max 15% correction per tick — smooth, not snappy
        float newYaw = currentYaw + yawDelta * lerpFactor;
        float newPitch = MathHelper.clamp(currentPitch + pitchDelta * lerpFactor, -90f, 90f);

        localPlayer.setYaw(newYaw);
        localPlayer.setPitch(newPitch);

        // Also update the camera
        if (client.gameRenderer != null && client.getCameraEntity() == localPlayer) {
            client.getCameraEntity().setYaw(newYaw);
            client.getCameraEntity().setPitch(newPitch);
        }
    }

    /**
     * Among candidates, find the one whose angle from the player's current look direction
     * is smallest AND within the configured FOV cone.
     */
    private PlayerEntity getClosestToCrosshair(PlayerEntity localPlayer, List<PlayerEntity> candidates, float fovDegrees) {
        Vec3d eyePos = localPlayer.getEyePos();
        Vec3d lookVec = localPlayer.getRotationVector(); // normalised direction vector

        float halfFov = fovDegrees / 2f;

        PlayerEntity best = null;
        float bestAngle = Float.MAX_VALUE;

        for (PlayerEntity candidate : candidates) {
            Vec3d toTarget = candidate.getEyePos().subtract(eyePos).normalize();
            // Dot product gives cos(angle)
            double dot = lookVec.dotProduct(toTarget);
            // Clamp to valid acos range
            float angle = (float) Math.toDegrees(Math.acos(MathHelper.clamp((float) dot, -1f, 1f)));

            if (angle < halfFov && angle < bestAngle) {
                bestAngle = angle;
                best = candidate;
            }
        }

        return best;
    }
}
