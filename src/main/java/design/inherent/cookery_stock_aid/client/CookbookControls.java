package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.ScreenOverlay;
import design.inherent.cookery_stock_aid.CookbookLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** Native controls over the existing book and server commands; the filter owns no separate draft. */
final class CookbookControls implements ScreenOverlay {
    private enum Menu { NONE, FILTERS }
    private final CookbookSource source;
    private final List<Button> buttons = new ArrayList<>();
    private final List<String> ids = new ArrayList<>();
    private int width = -1, height = -1, bottom, summaryY, panelX, panelY, panelWidth, panelBottom;
    private String focus = "", captions = "";
    private Menu menu = Menu.NONE;
    private MissingSlider slider;
    private boolean closed, dragging;
    private net.minecraft.client.gui.screens.Screen settingsParent;
    CookbookControls(CookbookSource source) { this.source = source; }
    void open() { closed = false; }
    boolean menuOpen() { return !closed && menu != Menu.NONE; }
    void resumeIfReturned() {
        var mc = Minecraft.getInstance();
        if (settingsParent != null && mc.screen == settingsParent && source.view.isFocused()) {
            settingsParent = null; open(); source.view.showOverlay(this);
        }
    }
    @Override public boolean beside() { return true; }
    @Override public boolean contains(double x, double y) {
        return !closed && (menu != Menu.NONE || x >= 4 && x < width - 4 && y >= 4 && y <= bottom);
    }
    @Override public void onClosed() { closed = true; dragging = false; menu = Menu.NONE; captions = ""; }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (closed) return;
        update(); var mc = Minecraft.getInstance(); var font = mc.font;
        // ScreenOverlay has no drag/release callback. Capture starts only on this slider's click;
        // continue it using the original mouse button state, and drop it on release/focus loss.
        if (dragging) {
            if (menu == Menu.FILTERS && source.view.isFocused() && slider.active && mc.mouseHandler.isLeftPressed()) slider.dragTo(mouseX);
            else dragging = false;
        }
        graphics.fill(4, 4, width - 4, bottom, 0xEE202020);
        for (int i = 0; i < Math.min(7, buttons.size()); i++) buttons.get(i).render(graphics, mouseX, mouseY, tick);
        graphics.drawWordWrap(font, Component.literal(summary()), 13, summaryY, width - 22, 0xFFE8E8E8);
        String message = feedback();
        if (!message.isEmpty()) graphics.drawWordWrap(font, Component.literal(message), 9, summaryY + summaryHeight() + 3, width - 18, 0xFFE8E8E8);
        if (menu == Menu.FILTERS) {
            graphics.fill(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelBottom + 3, 0xFFAAAAAA);
            graphics.fill(panelX - 2, panelY - 2, panelX + panelWidth + 2, panelBottom + 2, 0xFF303030);
            graphics.drawString(font, "Ingredient source", panelX + 5, panelY + 4, 0xFFE8E8E8, false);
            graphics.drawString(font, "Missing ingredient types", panelX + 5, panelY + 92, 0xFFE8E8E8, false);
            for (int i = 7; i < buttons.size(); i++) buttons.get(i).render(graphics, mouseX, mouseY, tick);
            slider.render(graphics, mouseX, mouseY, tick);
        }
        // Draw only this layer's tooltip, after all its content. Never queue a toolbar tooltip
        // through the enclosing screen while a filter panel covers the book.
        Component tip = null;
        for (int i = menu == Menu.NONE ? 0 : 7; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            if (b.isMouseOver(mouseX, mouseY) || tip == null && b.isFocused()) tip = Component.literal(ids.get(i).equals("filters")
                    ? "Choose Auto or a manual source and a missing-type limit. Tab moves between controls; Escape dismisses the menu." : b.getMessage().getString());
        }
        if (menu == Menu.FILTERS && (slider.isHoveredOrFocused())) tip = Component.literal(slider.getMessage().getString() + ". Drag, or use Left and Right; Home and End select 0 and 3.");
        if (tip != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            graphics.renderTooltip(font, font.split(tip, Math.max(40, Math.min(260, width - 24))), mouseX, mouseY);
            graphics.pose().popPose();
        }
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (closed || !source.view.isFocused()) return true;
        update();
        if (menu == Menu.FILTERS && slider.active && slider.isMouseOver(x, y)) {
            if (button == 0) { setFocus("missing", false); slider.mouseClicked(x, y, button); dragging = true; }
            return true;
        }
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            if (b.active && b.isMouseOver(x, y)) { setFocus(ids.get(i), false); b.mouseClicked(x, y, button); return true; }
        }
        if (menu != Menu.NONE && !(x >= panelX && x <= panelX + panelWidth && y >= panelY && y <= panelBottom)) dismiss();
        return true;
    }
    @Override public void mouseScrolled(double x, double y, double amount) {
        if (!closed && source.view.isFocused() && menu == Menu.FILTERS && slider.active && slider.isMouseOver(x, y)) slider.step(amount > 0 ? 1 : amount < 0 ? -1 : 0);
    }
    boolean key(int key, int modifiers) {
        if (closed || !source.view.isFocused()) return false;
        update();
        if (key == GLFW.GLFW_KEY_ESCAPE && menu != Menu.NONE) { dismiss(); update(); return true; }
        if (key == GLFW.GLFW_KEY_TAB) {
            var available = new ArrayList<String>();
            for (int i = 0; i < buttons.size(); i++) if (buttons.get(i).active && (menu == Menu.NONE || i >= 7)) available.add(ids.get(i));
            if (menu == Menu.FILTERS && slider.active) available.add("missing");
            if (available.isEmpty()) return menu != Menu.NONE;
            boolean reverse = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
            int current = available.indexOf(focus);
            setFocus(available.get(current < 0 ? (reverse ? available.size() - 1 : 0)
                    : Math.floorMod(current + (reverse ? -1 : 1), available.size())), true);
            return true;
        }
        if (menu == Menu.FILTERS && focus.equals("missing") && slider.active) {
            switch (key) {
                case GLFW.GLFW_KEY_LEFT -> slider.step(-1);
                case GLFW.GLFW_KEY_RIGHT -> slider.step(1);
                case GLFW.GLFW_KEY_HOME -> slider.choose(0);
                case GLFW.GLFW_KEY_END -> slider.choose(3);
                default -> { return true; }
            }
            Minecraft.getInstance().getNarrator().sayNow(slider.getMessage()); return true;
        }
        int current = ids.indexOf(focus);
        if (current >= 0 && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE)) {
            Button button = buttons.get(current); if (button.active) button.onPress(); return true;
        }
        return menu != Menu.NONE;
    }
    private void setFocus(String id, boolean narrate) {
        focus = id;
        for (int i = 0; i < buttons.size(); i++) buttons.get(i).setFocused(ids.get(i).equals(id));
        if (slider != null) slider.setFocused(id.equals("missing"));
        int index = ids.indexOf(id);
        if (narrate && index >= 0) Minecraft.getInstance().getNarrator().sayNow(buttons.get(index).getMessage());
        else if (narrate && id.equals("missing")) Minecraft.getInstance().getNarrator().sayNow(slider.getMessage());
    }
    private void toggleFilters() {
        if (menu == Menu.FILTERS) { dismiss(); return; }
        menu = Menu.FILTERS; captions = ""; update(); setFocus("auto", true);
    }
    private void dismiss() { focus = "filters"; menu = Menu.NONE; dragging = false; captions = ""; }
    private String sourceLabel() {
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        return mode.equals("auto") ? "Auto: " + (CookbookLogic.usesTrayOnly(source.view.state()) ? "tray only" : "tray + inventory")
                : mode.equals("all") ? "Tray + inventory" : "Tray only";
    }
    private String summary() { return sourceLabel() + " · " + missingLabel(source.limit); }
    private static String missingLabel(int limit) { return limit == 0 ? "Ready only" : "Up to " + limit + " missing ingredient" + (limit == 1 ? "" : "s"); }
    private void update() {
        var mc = Minecraft.getInstance(); int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        String signature = menu + "|" + summary() + "|" + source.favoritesOnly + "|" + source.isFavorite() + "|" + source.displayed + "|" + source.detailPage + "|" + source.detailPages + "|" + feedback();
        if (width != w || height != h || !captions.equals(signature)) {
            width = w; height = h; captions = signature; buttons.clear(); ids.clear();
            List<String> labels = List.of("Filters", source.favoritesOnly ? "Show suggestions" : "Show favorites", source.isFavorite() ? "Remove favorite" : "Favorite recipe",
                    "Details " + (source.detailPage + 1) + "/" + source.detailPages, "Read recipe", "Return all to inventory", "Settings");
            int x = 9, y = 9;
            for (int i = 0; i < labels.size(); i++) {
                String label = labels.get(i); boolean iconOnly = i >= 3;
                boolean icon = i == 0 || i == 1 && !source.favoritesOnly || i == 2;
                int measured = iconOnly ? 24 : Math.min(Math.max(60, mc.font.width(label) + 16 + (icon ? 16 : 0)), width - 18);
                if (x + measured > width - 9) { x = 9; y += 24; }
                switch (i) {
                    case 0 -> add("filters", label, x, y, measured, this::toggleFilters, false);
                    case 1 -> add("favorites", label, x, y, measured, () -> { source.favoritesOnly = !source.favoritesOnly; source.refresh(); }, false);
                    case 2 -> add("favorite", label, x, y, measured, () -> source.action("favorite", source.displayed), false);
                    case 3 -> add("details", label, x, y, measured, source::nextDetails, true);
                    case 4 -> add("read", label, x, y, measured, () -> mc.getNarrator().sayNow(source.spokenRecipe()), true);
                    case 5 -> add("return", label, x, y, measured, () -> source.action("return_all", null), true);
                    case 6 -> add("settings", label, x, y, measured, () -> { menu = Menu.NONE; dragging = false; focus = "settings"; settingsParent = mc.screen; mc.setScreen(CookbookPreferences.screen(settingsParent)); }, true);
                }
                x += measured + 5;
            }
            summaryY = y + 27;
            bottom = summaryY + summaryHeight() + (feedback().isEmpty() ? 0 : textHeight(feedback()) + 3) + 5;
            panelWidth = Math.min(270, width - 24); panelX = width - panelWidth - 12; panelY = bottom + 5;
            if (menu == Menu.FILTERS) {
                int py = panelY + 17;
                for (String choice : List.of("auto", "tray", "all")) {
                    String label = choice.equals("auto") ? "Auto" : choice.equals("tray") ? "Tray only" : "Tray + inventory";
                    add(choice, label + (mode.equals(choice) ? " (selected)" : ""), panelX + 5, py, panelWidth - 10, () -> source.action("source_" + choice, null), false); py += 24;
                }
                if (slider == null) slider = new MissingSlider();
                slider.setX(panelX + 5); slider.setY(panelY + 105); slider.setWidth(panelWidth - 10); slider.sync();
                panelBottom = panelY + 130;
            }
        }
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i); String id = ids.get(i); b.setFocused(id.equals(focus));
            b.active = List.of("filters", "return", "settings").contains(id) || source.settingsReady();
            if (List.of("favorite", "read").contains(id) && source.displayed.isEmpty()) b.active = false;
            if (id.equals("details") && source.detailPages <= 1) b.active = false;
        }
        if (slider != null) { slider.active = source.settingsReady(); slider.setFocused(focus.equals("missing")); }
    }
    private void add(String id, String label, int x, int y, int w, Runnable action, boolean iconOnly) {
        String icon = switch (id) {
            case "filters" -> "filters";
            case "favorites" -> source.favoritesOnly ? null : "favorites";
            case "favorite" -> source.isFavorite() ? "favorite-on" : "favorite-off";
            case "tray" -> "tray";
            case "all" -> "inventory";
            case "details" -> "recipe-details";
            case "read" -> "read-recipe";
            case "return" -> "return-all-to-inventory";
            case "settings" -> "settings";
            default -> null;
        };
        var builder = Button.builder(Component.literal(label), ignored -> { if (!closed && source.view.isFocused()) action.run(); }).bounds(x, y, w, 20);
        Button b = icon == null ? builder.build() : builder.build(value -> new IconButton(value, icon, iconOnly));
        buttons.add(b); ids.add(id);
    }
    private final class MissingSlider extends AbstractSliderButton {
        MissingSlider() { super(0, 0, 100, 20, Component.empty(), source.limit / 3.0); updateMessage(); }
        void sync() { value = source.limit / 3.0; updateMessage(); }
        void choose(int limit) { int next = Math.clamp(limit, 0, 3); value = next / 3.0; if (source.limit != next) { source.limit = next; source.refresh(); } updateMessage(); }
        void step(int delta) { choose(source.limit + delta); }
        void dragTo(double x) { choose((int)Math.round(3 * Math.clamp((x - getX() - 4) / (getWidth() - 8), 0, 1))); }
        @Override protected void updateMessage() { setMessage(Component.literal(missingLabel(source.limit))); }
        @Override protected void applyValue() { choose((int)Math.round(value * 3)); }
    }
    /** Native input and full narration; action-only buttons draw their reviewed glyph at the center. */
    private static final class IconButton extends Button {
        private final ResourceLocation icon;
        private final boolean iconOnly;
        IconButton(Button.Builder builder, String name, boolean iconOnly) {
            super(builder); this.iconOnly = iconOnly;
            icon = ResourceLocation.fromNamespaceAndPath("cookery_stock_aid", "textures/gui/icons/" + name + ".png");
        }
        @Override public void renderString(GuiGraphics graphics, Font font, int color) {
            graphics.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
            try { graphics.blit(icon, getX() + (iconOnly ? (getWidth() - 12) / 2 : 5), getY() + (getHeight() - 12) / 2, 0, 0, 12, 12, 12, 12); }
            finally { graphics.setColor(1, 1, 1, 1); }
            if (!iconOnly) renderScrollingString(graphics, font, getMessage(), getX() + 21, getY(), getX() + getWidth() - 5, getY() + getHeight(), color);
        }
    }
    private String feedback() {
        String outcome = source.view.state().data().getString("message");
        if (!source.settingsReady()) return (outcome.isEmpty() ? "" : outcome + " ")
                + "Recipe preferences are unavailable. Open Settings for details. You can still return tray items.";
        return outcome;
    }
    private int summaryHeight() { return Minecraft.getInstance().font.split(Component.literal(summary()), Math.max(1, width - 22)).size() * Minecraft.getInstance().font.lineHeight; }
    private int textHeight(String message) { return Minecraft.getInstance().font.split(Component.literal(message), Math.max(1, width - 18)).size() * Minecraft.getInstance().font.lineHeight; }
}
