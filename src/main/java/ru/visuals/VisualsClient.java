package ru.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class VisualsClient implements ClientModInitializer {
    public static KeyMapping openKey;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("visuals", path);
    }

    @Override
    public void onInitializeClient() {
        Settings.load();
        HudElementRegistry.addLast(id("hud"), (graphics, delta) -> Visuals.renderHud(graphics));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && entity instanceof LivingEntity living) Visuals.setTarget(living);
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(Visuals::tick);
        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.visuals.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                if (client.screen == null && client.player != null) client.setScreen(new VisualMenu());
            }
        });
    }
}
