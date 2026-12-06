package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.book.PageCanvas;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.server.packs.resources.ResourceManager;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Read-only HUD presentation of the cached recipe item's food properties. */
final class NutritionDisplay {
    private static final ResourceLocation HALF = sprite("food_half");
    private static final ResourceLocation FULL = sprite("food_full");
    private static final int BLACK = 0xFF000000;
    private static final int GOLD = 0xFFFFD45C;
    private record Pixel(int x, int y) {}
    private record Silhouette(List<Pixel> edge, List<Pixel> outside) {
        static final Silhouette EMPTY = new Silhouette(List.of(), List.of());
    }
    private static volatile Silhouette fullShape = Silhouette.EMPTY, halfShape = Silhouette.EMPTY;

    static void reload(ResourceManager resources) {
        // Reference the active resource pack's silhouette; never copy Minecraft art into the JAR.
        fullShape = silhouette(resources, FULL);
        halfShape = silhouette(resources, HALF);
    }
    private static Silhouette silhouette(ResourceManager resources, ResourceLocation sprite) {
        List<Pixel> edge = new ArrayList<>(), outside = new ArrayList<>();
        try (var stream = resources.open(sprite); var image = NativeImage.read(stream)) {
            boolean[][] opaque = new boolean[9][9];
            for (int y = 0; y < 9; y++) for (int x = 0; x < 9; x++) {
                int sx = Math.min(image.getWidth() - 1, (int)((x + .5f) * image.getWidth() / 9));
                int sy = Math.min(image.getHeight() - 1, (int)((y + .5f) * image.getHeight() / 9));
                opaque[y][x] = (image.getPixelRGBA(sx, sy) >>> 24) != 0;
            }
            for (int y = 0; y < 9; y++) for (int x = 0; x < 9; x++) {
                if (opaque[y][x] && (x == 0 || y == 0 || x == 8 || y == 8 || !opaque[y][x - 1] || !opaque[y][x + 1] || !opaque[y - 1][x] || !opaque[y + 1][x])) edge.add(new Pixel(x, y));
            }
            // Dilate the pack's alpha mask by one pixel, keeping only the new exterior pixels.
            for (int y = -1; y <= 9; y++) for (int x = -1; x <= 9; x++) {
                if (x >= 0 && x < 9 && y >= 0 && y < 9 && opaque[y][x]) continue;
                boolean adjacent = false;
                for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                    int nx = x + dx, ny = y + dy;
                    if (nx >= 0 && nx < 9 && ny >= 0 && ny < 9 && opaque[ny][nx]) adjacent = true;
                }
                if (adjacent) outside.add(new Pixel(x, y));
            }
        } catch (IOException error) {
            org.slf4j.LoggerFactory.getLogger(NutritionDisplay.class).warn("Could not read hunger sprite for nutrition contours; exact food values remain available", error);
        }
        return new Silhouette(List.copyOf(edge), List.copyOf(outside));
    }
    record Values(int hunger, float saturation) {
        boolean available() { return hunger >= 0 && Float.isFinite(saturation) && saturation >= 0; }
        boolean overflow() { return hunger > 20 || saturation > 20; }
        int symbols() { return Math.max(1, (int)Math.ceil(Math.min(20, Math.max(hunger, saturation)) / 2.0)); }
        List<Component> tooltip() {
            return available() ? List.of(Component.literal("Hunger: +" + hunger), Component.literal("Saturation: +" + decimal(saturation)))
                    : List.of(Component.literal("Nutrition unavailable"));
        }
        Component spoken() { return available() ? tooltip().getFirst().copy().append(". ").append(tooltip().getLast()) : Component.literal("Nutrition unavailable"); }
    }

    static float draw(PageCanvas canvas, Values values, float x, float y, float width, float textScale, boolean numbers) {
        if (values == null || !values.available()) return canvas.wrapped(Component.literal("Nutrition unavailable"), x, y, width, textScale, 2);
        if (numbers) return drawNumbers(canvas, values, x, y, width, textScale);
        int count = values.symbols();
        float marker = values.overflow() ? 6 : 0;
        float size = Math.min(9, Math.max(.1f, (width - marker - (count - 1)) / count * 9 / 11));
        float unit = size / 9, footprint = size + 2 * unit;
        for (int i = 0; i < count; i++) {
            float at = x + unit + i * (footprint + 1);
            int hunger = values.hunger() - i * 2;
            if (hunger > 0) {
                border(canvas, hunger >= 2 ? fullShape : halfShape, at, y + unit, size, 1);
                image(canvas, hunger >= 2 ? FULL : HALF, at, y + unit, size, 1);
            }
            float filled = Math.clamp((values.saturation() - i * 2) / 2, 0, 1);
            border(canvas, fullShape, at, y + unit, size, filled);
            outline(canvas, at, y + unit, size, filled);
        }
        if (values.overflow()) canvas.text(Component.literal("+"), x + count * (footprint + 1), y, textScale);
        canvas.tooltip(x, y, width, footprint, values.tooltip());
        return footprint;
    }
    private static float drawNumbers(PageCanvas canvas, Values values, float x, float y, float width, float scale) {
        Component hunger = Component.literal("+" + values.hunger());
        Component saturation = Component.literal("+" + decimal(values.saturation()));
        float hungerWidth = 14 + canvas.measure(hunger, scale), saturationWidth = 14 + canvas.measure(saturation, scale);
        float firstHeight = numberPair(canvas, hunger, x, y, width, scale, false);
        if (hungerWidth + 8 + saturationWidth <= width) {
            float secondHeight = numberPair(canvas, saturation, x + hungerWidth + 8, y, width - hungerWidth - 8, scale, true);
            return Math.max(firstHeight, secondHeight);
        }
        return firstHeight + 3 + numberPair(canvas, saturation, x, y + firstHeight + 3, width, scale, true);
    }
    private static float numberPair(PageCanvas canvas, Component amount, float x, float y, float width, float scale, boolean saturation) {
        border(canvas, fullShape, x + 1, y + 1, 9, 1);
        image(canvas, FULL, x + 1, y + 1, 9, 1);
        if (saturation) outline(canvas, x + 1, y + 1, 9, 1);
        float height = canvas.wrapped(amount, x + 14, y + 1, Math.max(1, width - 14), scale, 8);
        return Math.max(11, height + 1);
    }
    private static void border(PageCanvas canvas, Silhouette shape, float x, float y, float size, float filled) {
        if (filled <= 0) return;
        float unit = size / 9, covered = filled >= 1 ? 10 : filled * 9 + 1;
        for (Pixel pixel : shape.outside()) if (pixel.x() < covered) {
            canvas.rect(x + pixel.x() * unit, y + pixel.y() * unit, Math.min(1, covered - pixel.x()) * unit, unit, BLACK, 0);
        }
    }
    private static void outline(PageCanvas canvas, float x, float y, float size, float filled) {
        if (filled <= 0) return;
        float unit = size / 9, covered = filled * 9;
        for (Pixel pixel : fullShape.edge()) if (pixel.x() < covered) {
            canvas.rect(x + pixel.x() * unit, y + pixel.y() * unit, Math.min(1, covered - pixel.x()) * unit, unit, GOLD, 2);
        }
    }
    private static void image(PageCanvas canvas, ResourceLocation sprite, float x, float y, float size, int depth) {
        canvas.image(sprite, 9, 9, 0, 0, 9, 9, x, y, size, size, 0xFFFFFFFF, depth);
    }
    private static ResourceLocation sprite(String name) { return ResourceLocation.withDefaultNamespace("textures/gui/sprites/hud/" + name + ".png"); }
    private static String decimal(float value) { return new BigDecimal(Float.toString(value)).stripTrailingZeros().toPlainString(); }
    private NutritionDisplay() {}
}
