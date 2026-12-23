package pl.aurora.visuals;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    private int row;

    public MenuScreen() { super(Text.literal("Aurora Visuals")); }

    @Override
    protected void init() {
        row = 0;
        toggle("Jump Circles", () -> Settings.jumpCircles, () -> Settings.jumpCircles = !Settings.jumpCircles);
        toggle("China Hat (F5)", () -> Settings.chinaHat, () -> Settings.chinaHat = !Settings.chinaHat);
        toggle("Trail", () -> Settings.trail, () -> Settings.trail = !Settings.trail);
        toggle("Target Ring", () -> Settings.targetRing, () -> Settings.targetRing = !Settings.targetRing);
        toggle("Hit Particles", () -> Settings.hitParticles, () -> Settings.hitParticles = !Settings.hitParticles);
        toggle("HUD", () -> Settings.hud, () -> Settings.hud = !Settings.hud);
        toggle("Halo (F5)", () -> Settings.halo, () -> Settings.halo = !Settings.halo);
        toggle("Celownik kropka", () -> Settings.dot, () -> Settings.dot = !Settings.dot);
        toggle("Kolory zorzy", () -> Settings.aurora, () -> Settings.aurora = !Settings.aurora);
        addDrawableChild(ButtonWidget.builder(Text.literal("Zmień kolor"),
                        b -> Settings.color = (Settings.color + 1) % Settings.COLORS.length)
                .dimensions(width / 2 - 75, 16 + row * 22, 150, 20).build());
    }

    private void toggle(String name, BooleanSupplier get, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            flip.run();
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(width / 2 - 75, 16 + row++ * 22, 150, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public boolean shouldPause() { return false; }
}
