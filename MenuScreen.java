package nova;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Nova Visuals")); }

    @Override
    protected void init() {
        add(0, () -> "HUD: " + on(Nova.hud), () -> Nova.hud = !Nova.hud);
        add(1, () -> "Cercuri la săritură: " + on(Nova.circles), () -> Nova.circles = !Nova.circles);
        add(2, () -> "Urmă: " + on(Nova.trail), () -> Nova.trail = !Nova.trail);
        add(3, () -> "Efecte la lovitură: " + on(Nova.hits), () -> Nova.hits = !Nova.hits);
        add(4, () -> "Culoare: " + (Nova.color + 1), () -> Nova.color = (Nova.color + 1) % Nova.COLORS.length);
    }

    private static String on(boolean b) { return b ? "DA" : "NU"; }

    private void add(int row, Supplier<String> label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
            action.run();
            Nova.save();
            b.setMessage(Text.literal(label.get()));
        }).dimensions(width / 2 - 100, height / 2 - 60 + row * 24, 200, 20).build());
    }

    @Override
    public boolean shouldPause() { return false; }
}
