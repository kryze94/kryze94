package dev.kryze94;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Kryze94Client implements ClientModInitializer {
    public static final String MOD_ID = "kryze94";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || client.currentScreen != null) return;

            boolean attackingPlayer = client.options.attackKey.isPressed()
                    && client.crosshairTarget instanceof EntityHitResult hit
                    && hit.getEntity() instanceof PlayerEntity;

            if (attackingPlayer) {
                client.player.setSprinting(false);
            } else {
                boolean movingForward = client.options.forwardKey.isPressed();
                boolean shouldSprint = movingForward
                        && !client.options.sneakKey.isPressed()
                        && !client.player.isUsingItem()
                        && !client.player.horizontalCollision;
                client.player.setSprinting(shouldSprint);
            }
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "main_hud"), (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || !Kryze94Config.hudEnabled) return;

            int y = 8;
            context.drawTextWithShadow(client.textRenderer, Text.literal("KRYZE94"), 8, y, 0xFF8B5CF6);
            y += 12;
            String keys = "Keys: "
                    + keyState(client.options.forwardKey.isPressed(), "W")
                    + keyState(client.options.leftKey.isPressed(), "A")
                    + keyState(client.options.backKey.isPressed(), "S")
                    + keyState(client.options.rightKey.isPressed(), "D")
                    + keyState(client.options.jumpKey.isPressed(), "SPACE");
            context.drawTextWithShadow(client.textRenderer, Text.literal(keys), 8, y, 0xFFFFFFFF);

            if (Kryze94Config.targetHudEnabled) {
                HostileEntity mob = client.world.getEntitiesByClass(
                        HostileEntity.class,
                        client.player.getBoundingBox().expand(12.0),
                        entity -> entity.isAlive()
                ).stream().min((a, b) -> Double.compare(
                        a.squaredDistanceTo(client.player), b.squaredDistanceTo(client.player)
                )).orElse(null);

                y += 14;
                String info = mob == null ? "Nearby mob: none"
                        : "Nearby mob: " + mob.getName().getString() + " - "
                        + String.format(java.util.Locale.ROOT, "%.1f", mob.getHealth()) + " HP";
                context.drawTextWithShadow(client.textRenderer, Text.literal(info), 8, y, 0xFFFFC857);
            }
        });

        LOGGER.info("KRYZE94 initialized with automatic sprint");
    }

    private static String keyState(boolean pressed, String key) {
        return pressed ? "[" + key + "] " : key + " ";
    }
}
