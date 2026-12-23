package pl.aurora.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private record Tile(ButtonWidget button, BooleanSupplier on, int color) {}

    private final List<Tile> tiles = new ArrayList<>();

    public MenuScreen() { super(Text.literal("Aurora Visuals")); }

    @Override
    protected void init() {
        tiles.clear();
        add("Jump Circles", () -> Settings.jumpCircles, () -> Settings.jumpCircles = !Settings.jumpCircles, 0xFF5C7A);
        add("China Hat (F5)", () -> Settings.chinaHat, () -> Settings.chinaHat = !Settings.chinaHat, 0xFF9F43);
        add("Trail (F5)", () -> Settings.trail, () -> Settings.trail = !Settings.trail, 0xE0B000);
        add("Target Ring", () -> Settings.targetRing, () -> Settings.targetRing = !Settings.targetRing, 0x2ECC71);
        add("Hit Particles", () -> Settings.hitParticles, () -> Settings.hitParticles = !Settings.hitParticles, 0x00B8A9);
        add("HUD", () -> Settings.hud, () -> Settings.hud = !Settings.hud, 0x2E9BFF);
        add("Halo (F5)", () -> Settings.halo, () -> Settings.halo = !Settings.halo, 0x6C5CE7);
        add("Celownik kropka", () -> Settings.dot, () -> Settings.dot = !Settings.dot, 0xA55EEA);
        add("Rainbow", () -> Settings.aurora, () -> Settings.aurora = !Settings.aurora, 0xE84393);
        add("Zmień kolor", () -> true,
                () -> Settings.color = (Settings.color + 1) % Settings.COLORS.length, -1);
        add(styleName(), () -> true,
                () -> {
                    Settings.style = (Settings.style + 1) % Settings.STYLES.length;
                    tiles.get(10).button().setMessage(Text.literal(styleName()));
                }, -1);
    }

    private static String styleName() {
        return "Styl: " + Settings.STYLES[Settings.style];
    }

    private void add(String name, BooleanSupplier on, Runnable action, int color) {
        int i = tiles.size();
        int x = width / 2 - 134 + (i % 2) * 138;
        int y = height / 2 - 72 + (i / 2) * 28;
        ButtonWidget button = ButtonWidget.builder(Text.literal(name), b -> action.run())
                .dimensions(x, y, 130, 24).build();
        addDrawableChild(button);
        tiles.add(new Tile(button, on, color));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int left = width / 2 - 142, top = height / 2 - 102;
        ctx.fill(left, top, left + 284, top + 202, 0xE0101018);
        for (int i = 0; i < 284; i += 4) {
            ctx.fill(left + i, top, left + i + 4, top + 3, 0xFF000000 | Settings.rgb(i / 45.0));
        }
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, top + 12,
                0xFF000000 | Settings.rgb());

        for (Tile t : tiles) {
            ButtonWidget b = t.button();
            boolean on = t.on().getAsBoolean();
            int color = t.color() < 0 ? Settings.rgb() : t.color();
            int x = b.getX(), y = b.getY(), w = b.getWidth();
            ctx.fill(x, y, x + w, y + 24, on ? 0xFF000000 | color : 0xFF2A2A35);
            ctx.fill(x, y + 21, x + w, y + 24, 0xFF000000 | color);
            if (b.isHovered()) ctx.fill(x, y, x + w, y + 24, 0x40FFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, b.getMessage(), x + w / 2, y + 7,
                    on ? 0xFFFFFFFF : 0xFF9999AA);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
