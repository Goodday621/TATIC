package com.tatic.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class TaticController {

    public static void handleCommand(String body) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        mc.execute(() -> {
            try {
                if (body.contains("\"forward\":true"))  mc.options.forwardKey.setPressed(true);
                if (body.contains("\"forward\":false")) mc.options.forwardKey.setPressed(false);
                if (body.contains("\"back\":true"))     mc.options.backKey.setPressed(true);
                if (body.contains("\"back\":false"))    mc.options.backKey.setPressed(false);
                if (body.contains("\"left\":true"))     mc.options.leftKey.setPressed(true);
                if (body.contains("\"left\":false"))    mc.options.leftKey.setPressed(false);
                if (body.contains("\"right\":true"))    mc.options.rightKey.setPressed(true);
                if (body.contains("\"right\":false"))   mc.options.rightKey.setPressed(false);
                if (body.contains("\"jump\":true"))     mc.options.jumpKey.setPressed(true);
                if (body.contains("\"jump\":false"))    mc.options.jumpKey.setPressed(false);
                if (body.contains("\"sneak\":true"))    mc.options.sneakKey.setPressed(true);
                if (body.contains("\"sneak\":false"))   mc.options.sneakKey.setPressed(false);
                if (body.contains("\"sprint\":true"))   mc.options.sprintKey.setPressed(true);
                if (body.contains("\"sprint\":false"))  mc.options.sprintKey.setPressed(false);
                if (body.contains("\"attack\":true"))   mc.options.attackKey.setPressed(true);
                if (body.contains("\"attack\":false"))  mc.options.attackKey.setPressed(false);

                if (body.contains("\"chat\":")) {
                    String msg = body.split("\"chat\":\"")[1].split("\"")[0];
                    mc.player.networkHandler.sendChatMessage(msg);
                }

                if (body.contains("\"yaw\":")) {
                    float yaw   = Float.parseFloat(body.split("\"yaw\":")[1].split("[,}]")[0].trim());
                    float pitch = Float.parseFloat(body.split("\"pitch\":")[1].split("[,}]")[0].trim());
                    mc.player.setYaw(yaw);
                    mc.player.setPitch(pitch);
                }

            } catch (Exception e) {
                TaticMod.LOGGER.error("Command error: " + e.getMessage());
            }
        });
    }

    public static String getState() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return "{\"online\":false}";
        ClientPlayerEntity p = mc.player;
        Vec3d pos = p.getPos();
        return String.format(
            "{\"online\":true,\"health\":%.1f,\"food\":%d,\"x\":%.1f,\"y\":%.1f,\"z\":%.1f,\"yaw\":%.1f,\"pitch\":%.1f,\"username\":\"%s\",\"dimension\":\"%s\"}",
            p.getHealth(),
            p.getHungerManager().getFoodLevel(),
            pos.x, pos.y, pos.z,
            p.getYaw(), p.getPitch(),
            p.getName().getString(),
            p.getWorld().getRegistryKey().getValue().getPath()
        );
    }
}
