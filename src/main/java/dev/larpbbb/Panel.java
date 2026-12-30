package dev.larpbbb;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

class Panel extends Screen {
    private static final Config.Look[] BUILT_IN = {
        new Config.Look(),
        new Config.Look("Angel", true, true, true, true, 0xFFD54A),
        new Config.Look("Demon", true, true, false, false, 0xD01018),
        new Config.Look("Cyberpunk", true, true, false, true, 0xFF2BD6),
        new Config.Look("Galaxy", true, true, false, true, 0x8A4DFF),
        new Config.Look("Electric", true, true, true, true, 0x2AA8FF),
    };
    private static final int[] COLOURS = {0xFFD54A, 0xD01018, 0xFF2BD6, 0x8A4DFF, 0x2AA8FF, 0x39FF88, 0xFFFFFF, 0x202020};
    private static final String[] CORNERS = {"Top left", "Top right", "Bottom left", "Bottom right"};
    private int row;

    Panel() { super(Text.literal("LARP BBB")); }

    @Override
    protected void init() {
        Config c = LarpBbb.config;
        row = 0;
        for (Config.Look l : BUILT_IN) button(l.name, () -> c.look = l.copy(l.name));
        toggle("Wings", () -> c.look.wings, () -> c.look.wings ^= true);
        toggle("Aura", () -> c.look.aura, () -> c.look.aura ^= true);
        toggle("Halo crown", () -> c.look.halo, () -> c.look.halo ^= true);
        toggle("Sparkles", () -> c.look.sparks, () -> c.look.sparks ^= true);
        button("Next colour", () -> {
            int next = 0;
            for (int i = 0; i < COLOURS.length; i++) if (COLOURS[i] == c.look.colour) next = (i + 1) % COLOURS.length;
            c.look.colour = COLOURS[next];
        });
        toggle("First person", () -> c.firstPerson, () -> c.firstPerson ^= true);
        toggle("FPS", () -> c.fps, () -> c.fps ^= true);
        toggle("Ping", () -> c.ping, () -> c.ping ^= true);
        toggle("Coords", () -> c.coords, () -> c.coords ^= true);
        toggle("CPS", () -> c.cps, () -> c.cps ^= true);
        toggle("Keystrokes", () -> c.keys, () -> c.keys ^= true);
        button("HUD: " + CORNERS[c.corner], () -> c.corner = (c.corner + 1) % 4);
        button("Save as preset", () -> c.saved.add(c.look.copy("Custom " + (c.saved.size() + 1))));
        if (!c.saved.isEmpty()) button("Next saved preset", () -> {
            int next = 0;
            for (int i = 0; i < c.saved.size(); i++) if (c.saved.get(i).name.equals(c.look.name)) next = (i + 1) % c.saved.size();
            c.look = c.saved.get(next).copy(c.saved.get(next).name);
        });
    }

    private void toggle(String label, BooleanSupplier on, Runnable flip) {
        button(label + ": " + (on.getAsBoolean() ? "ON" : "OFF"), flip);
    }

    private void button(String label, Runnable action) {
        int x = width / 2 - 154 + (row % 3) * 104;
        int y = 28 + (row / 3) * 22;
        row++;
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
            action.run();
            LarpBbb.config.save();
            clearAndInit();
        }).dimensions(x, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFF000000 | LarpBbb.config.look.colour);
    }

    @Override
    public boolean shouldPause() { return false; }
}
