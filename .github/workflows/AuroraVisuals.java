package pl.aurora.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class AuroraVisuals implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Aurora Visuals menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            Effects.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                Effects.setTarget(living);
                if (Settings.hitParticles) {
                    for (int i = 0; i < 20; i++) {
                        MinecraftClient.getInstance().particleManager.addParticle(ParticleTypes.END_ROD,
                                living.getX(), living.getBodyY(0.6), living.getZ(),
                                (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
                    }
                }
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (Settings.dot && mc.player != null && !mc.options.hudHidden
                    && mc.options.getPerspective().isFirstPerson()) {
                int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
                ctx.fill(x - 1, y - 1, x + 1, y + 1, 0xFF000000 | Settings.rgb());
            }
            if (!Settings.hud || mc.player == null || mc.options.hudHidden) return;
            String text = "Aurora | " + mc.getCurrentFps() + " FPS | XYZ "
                    + (int) Math.floor(mc.player.getX()) + " "
                    + (int) Math.floor(mc.player.getY()) + " "
                    + (int) Math.floor(mc.player.getZ());
            int w = mc.textRenderer.getWidth(text);
            ctx.fill(4, 4, w + 14, 20, 0x90000000);
            ctx.fill(4, 4, 6, 20, 0xFF000000 | Settings.rgb());
            ctx.drawTextWithShadow(mc.textRenderer, text, 10, 8, 0xFFFFFFFF);
        });
    }
}
