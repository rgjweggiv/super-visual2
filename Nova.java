package nova;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class Nova implements ClientModInitializer {
    public static boolean hud = true, circles = true, trail = true, hits = true;
    public static final int[] COLORS = {0x8A5CFF, 0x00E5FF, 0xFF4D8D, 0x55FF88};
    public static int color = 0;

    private boolean wasOnGround = true;
    private int age = -1;
    private double cx, cy, cz;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Nova Visuals menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        load();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            if (mc.player == null || mc.world == null || mc.isPaused()) return;
            var p = mc.player;
            var dust = new DustParticleEffect(COLORS[color], 0.9f);

            boolean onGround = p.isOnGround();
            if (circles && wasOnGround && !onGround && p.getVelocity().y > 0) {
                age = 0; cx = p.getX(); cy = p.getY() + 0.05; cz = p.getZ();
            }
            wasOnGround = onGround;

            if (age >= 0) {
                double r = 0.3 + age * 0.18;
                for (int i = 0; i < 32; i++) {
                    double a = Math.PI * 2 * i / 32;
                    mc.world.addParticleClient(dust, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, 0, 0, 0);
                }
                if (++age > 8) age = -1;
            }

            if (trail && p.getVelocity().horizontalLengthSquared() > 0.005) {
                mc.world.addParticleClient(dust, p.getX(), p.getY() + 0.15, p.getZ(), 0, 0, 0);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hits && world.isClient()) {
                for (int i = 0; i < 14; i++) {
                    world.addParticleClient(ParticleTypes.END_ROD,
                            entity.getX(), entity.getY() + entity.getHeight() / 2, entity.getZ(),
                            (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3, (Math.random() - 0.5) * 0.3);
                }
            }
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("novavisuals", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!hud || mc.player == null || mc.options.hudHidden) return;
            String[] lines = {
                    "Nova Visuals",
                    "FPS: " + mc.getCurrentFps(),
                    String.format("XYZ: %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ())
            };
            ctx.fill(4, 4, 120, 42, 0x90000000);
            ctx.fill(4, 4, 6, 42, 0xFF000000 | COLORS[color]);
            for (int i = 0; i < lines.length; i++) {
                ctx.drawTextWithShadow(mc.textRenderer, lines[i], 10, 8 + i * 11,
                        i == 0 ? 0xFF000000 | COLORS[color] : 0xFFFFFFFF);
            }
        });
    }

    private static Path config() {
        return FabricLoader.getInstance().getConfigDir().resolve("novavisuals.properties");
    }

    private static void load() {
        if (!Files.exists(config())) return;
        try (var in = Files.newInputStream(config())) {
            var s = new Properties();
            s.load(in);
            hud = Boolean.parseBoolean(s.getProperty("hud", "true"));
            circles = Boolean.parseBoolean(s.getProperty("circles", "true"));
            trail = Boolean.parseBoolean(s.getProperty("trail", "true"));
            hits = Boolean.parseBoolean(s.getProperty("hits", "true"));
            color = Math.floorMod(Integer.parseInt(s.getProperty("color", "0")), COLORS.length);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Nova Visuals: " + e);
        }
    }

    public static void save() {
        var s = new Properties();
        s.setProperty("hud", "" + hud);
        s.setProperty("circles", "" + circles);
        s.setProperty("trail", "" + trail);
        s.setProperty("hits", "" + hits);
        s.setProperty("color", "" + color);
        try (var out = Files.newOutputStream(config())) {
            s.store(out, "Nova Visuals");
        } catch (IOException e) {
            System.err.println("Nova Visuals: " + e);
        }
    }
}
