package dev.larpbbb;

import java.util.ArrayDeque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class LarpBbb implements ClientModInitializer {
    static Config config;
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    private boolean wasLeft, wasRight;
    private int tick;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.larpbbb.panel",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("larpbbb", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Panel());
            boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
            if (l && !wasLeft) left.add(System.currentTimeMillis());
            if (r && !wasRight) right.add(System.currentTimeMillis());
            wasLeft = l;
            wasRight = r;
            if (!mc.isPaused() && ++tick % 2 == 0) Effects.spawn(mc, config, tick);
        });
        HudElementRegistry.addLast(Identifier.of("larpbbb", "hud"), (ctx, counter) -> hud(ctx));
    }

    private int count(ArrayDeque<Long> q) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peek() < cutoff) q.poll();
        return q.size();
    }

    private void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int x = config.corner % 2 == 0 ? 4 : mc.getWindow().getScaledWidth() - 124;
        int y = config.corner < 2 ? 4 : mc.getWindow().getScaledHeight() - 108;
        if (config.fps) y = line(ctx, x, y, mc.getCurrentFps() + " FPS");
        if (config.ping && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) y = line(ctx, x, y, e.getLatency() + " ms");
        }
        if (config.coords) y = line(ctx, x, y, String.format("XYZ %.0f %.0f %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        if (config.cps) y = line(ctx, x, y, count(left) + " | " + count(right) + " CPS");
        if (config.keys) {
            var o = mc.options;
            key(ctx, x + 22, y, 20, "W", o.forwardKey);
            key(ctx, x, y + 22, 20, "A", o.leftKey);
            key(ctx, x + 22, y + 22, 20, "S", o.backKey);
            key(ctx, x + 44, y + 22, 20, "D", o.rightKey);
            key(ctx, x, y + 44, 64, "SPACE", o.jumpKey);
        }
    }

    private int line(DrawContext ctx, int x, int y, String s) {
        ctx.fill(x, y, x + 120, y + 11, 0x90000000);
        ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + 3, y + 2, 0xFF000000 | config.look.colour);
        return y + 12;
    }

    private void key(DrawContext ctx, int x, int y, int w, String label, KeyBinding k) {
        ctx.fill(x, y, x + w, y + 20, k.isPressed() ? 0xD0000000 | config.look.colour : 0x90000000);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
