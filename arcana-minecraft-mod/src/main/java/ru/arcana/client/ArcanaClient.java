package ru.arcana.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.arcana.ArcanaMod;
import ru.arcana.client.mixin.GameRendererAccessor;
import ru.arcana.client.screen.GrimoireScreen;
import ru.arcana.client.vfx.ArcanaVfx;
import ru.arcana.item.ArcanaItems;
import ru.arcana.magic.ArcanaSpell;

public final class ArcanaClient implements ClientModInitializer {
    private static KeyBinding openGrimoire;
    private static int shaderTicks;
    private static ArcanaSpell clientSelected = ArcanaSpell.ALL.getFirst();

    @Override
    public void onInitializeClient() {
        openGrimoire = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arcana.open_grimoire",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                KeyBinding.MISC_CATEGORY
        ));

        UseItemCallback.EVENT.register((player, world, hand) -> {
            var stack = player.getStackInHand(hand);
            if (world.isClient && stack.isOf(ArcanaItems.ARCANE_GRIMOIRE)) {
                ArcanaVfx.trigger(clientSelected);
                pulseShader();
            }
            return TypedActionResult.pass(stack);
        });

        ArcanaVfx.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGrimoire.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new GrimoireScreen());
                    pulseShader();
                }
            }
            if (shaderTicks > 0 && --shaderTicks == 0) {
                client.gameRenderer.disablePostProcessor();
            }
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;
            if (!client.player.getMainHandStack().isOf(ArcanaItems.ARCANE_GRIMOIRE)
                    && !client.player.getOffHandStack().isOf(ArcanaItems.ARCANE_GRIMOIRE)) return;

            int x = 12;
            int y = context.getScaledWindowHeight() - 34;
            int accent = 0xFF000000 | clientSelected.color();
            context.fill(x - 5, y - 5, x + 168, y + 24, 0xB90A1020);
            context.fill(x - 5, y - 5, x - 2, y + 24, accent);
            context.drawTextWithShadow(client.textRenderer, "ARCANA  /  " + clientSelected.name(), x + 3, y, 0xFFF1F6FF);
            context.drawTextWithShadow(client.textRenderer, "B — фолиант   •   ПКМ — сотворить", x + 3, y + 12, 0xFF9BAAC5);
        });
    }

    public static void setSelected(ArcanaSpell spell) {
        clientSelected = spell;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.networkHandler != null) {
            client.player.networkHandler.sendChatCommand("arcana select " + spell.id());
        }
        pulseShader();
    }

    public static ArcanaSpell getSelected() {
        return clientSelected;
    }

    public static void pulseShader() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        try {
            ((GameRendererAccessor) client.gameRenderer).arcana$loadPostProcessor(Identifier.of(ArcanaMod.MOD_ID, "arcane_veil"));
            shaderTicks = 42;
        } catch (RuntimeException ignored) {
            // If a third-party renderer disables vanilla post effects, the procedural HUD and particles still work.
            shaderTicks = 0;
        }
    }
}
