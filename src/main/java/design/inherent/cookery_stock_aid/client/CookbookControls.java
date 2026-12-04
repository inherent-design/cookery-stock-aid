package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.ScreenOverlay;
import design.inherent.cookery_stock_aid.CookbookLogic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/** Compact native controls over the existing book and server commands; menus own no separate draft. */
final class CookbookControls implements ScreenOverlay {
    private enum Menu { NONE, FILTERS, ACTIONS }
    private final CookbookSource source;
    private final List<Button> buttons = new ArrayList<>();
    private final List<String> ids = new ArrayList<>();
    private int width = -1, height = -1, bottom, panelX, panelY, panelWidth, panelBottom;
    private String focus = "", captions = "";
    private Menu menu = Menu.NONE;
    private boolean closed;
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
    @Override public void onClosed() { closed = true; menu = Menu.NONE; captions = ""; }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (closed) return;
        update(); var font = Minecraft.getInstance().font;
        graphics.fill(4, 4, width - 4, bottom, 0xEE202020);
        if (menu != Menu.NONE) {
            graphics.fill(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelBottom + 3, 0xFFAAAAAA);
            graphics.fill(panelX - 2, panelY - 2, panelX + panelWidth + 2, panelBottom + 2, 0xFF303030);
            if (menu == Menu.FILTERS) {
                graphics.drawString(font, "Ingredient source", panelX + 5, panelY + 4, 0xFFE8E8E8, false);
                graphics.drawString(font, "Missing ingredient types", panelX + 5, panelY + 92, 0xFFE8E8E8, false);
            }
        }
        for (Button button : buttons) button.render(graphics, mouseX, mouseY, tick);
        int textY = buttons.get(3).getY() + 25;
        graphics.drawWordWrap(font, Component.literal(summary()), 9, textY, width - 18, 0xFFE8E8E8);
        String message = feedback();
        if (!message.isEmpty()) graphics.drawWordWrap(font, Component.literal(message), 9, textY + textHeight(summary()) + 3, width - 18, 0xFFE8E8E8);
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (closed || !source.view.isFocused()) return true;
        update();
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            if (b.active && b.isMouseOver(x, y)) { setFocus(ids.get(i), false); b.mouseClicked(x, y, button); return true; }
        }
        if (menu != Menu.NONE && !(x >= panelX && x <= panelX + panelWidth && y >= panelY && y <= panelBottom)) dismiss();
        return true;
    }
    boolean key(int key, int modifiers) {
        if (closed || !source.view.isFocused()) return false;
        update();
        if (key == GLFW.GLFW_KEY_ESCAPE && menu != Menu.NONE) { dismiss(); update(); return true; }
        if (key == GLFW.GLFW_KEY_TAB) {
            var available = new ArrayList<String>();
            for (int i = 0; i < buttons.size(); i++) if (buttons.get(i).active) available.add(ids.get(i));
            boolean reverse = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
            int current = available.indexOf(focus);
            setFocus(available.get(current < 0 ? (reverse ? available.size() - 1 : 0)
                    : Math.floorMod(current + (reverse ? -1 : 1), available.size())), true);
            return true;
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
        int index = ids.indexOf(id);
        if (narrate && index >= 0) Minecraft.getInstance().getNarrator().sayNow(buttons.get(index).getMessage());
    }
    private void toggle(Menu next) {
        if (menu == next) { dismiss(); return; }
        menu = next; captions = ""; update();
        setFocus(next == Menu.FILTERS ? "auto" : source.settingsReady() && !source.displayed.isEmpty() ? "read" : "return", true);
    }
    private void dismiss() { focus = menu == Menu.FILTERS ? "filters" : "actions"; menu = Menu.NONE; captions = ""; }
    private String sourceLabel() {
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        return mode.equals("auto") ? "Auto: " + (CookbookLogic.usesTrayOnly(source.view.state()) ? "tray only" : "tray + inventory")
                : mode.equals("all") ? "Tray + inventory" : "Tray only";
    }
    private String summary() { return sourceLabel() + " · " + (source.limit == 0 ? "Ready now" : "Missing up to " + source.limit + (source.limit == 1 ? " type" : " types")); }
    private void update() {
        var mc = Minecraft.getInstance(); int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        String mode = CookbookLogic.sourceMode(source.view.state().data());
        String signature = menu + "|" + summary() + "|" + source.favoritesOnly + "|" + source.isFavorite() + "|" + source.displayed + "|" + source.detailPage + "|" + source.detailPages + "|" + feedback();
        if (width != w || height != h || !captions.equals(signature)) {
            width = w; height = h; captions = signature; buttons.clear(); ids.clear();
            List<String> labels = List.of("Filters", source.favoritesOnly ? "Show suggestions" : "Show favorites", source.isFavorite() ? "Remove favorite" : "Favorite recipe", "Actions");
            int x = 9, y = 9;
            for (int i = 0; i < labels.size(); i++) {
                String label = labels.get(i);
                boolean icon = i == 0 || i == 1 && !source.favoritesOnly || i == 2;
                int measured = Math.min(Math.max(60, mc.font.width(label) + 16 + (icon ? 16 : 0)), width - 18);
                if (x + measured > width - 9) { x = 9; y += 24; }
                switch (i) {
                    case 0 -> add("filters", label, x, y, measured, () -> toggle(Menu.FILTERS));
                    case 1 -> add("favorites", label, x, y, measured, () -> { source.favoritesOnly = !source.favoritesOnly; source.refresh(); });
                    case 2 -> add("favorite", label, x, y, measured, () -> source.action("favorite", source.displayed));
                    case 3 -> add("actions", label, x, y, measured, () -> toggle(Menu.ACTIONS));
                }
                x += measured + 5;
            }
            bottom = y + 25 + textHeight(summary()) + (feedback().isEmpty() ? 0 : textHeight(feedback()) + 3) + 5;
            panelWidth = Math.min(270, width - 24); panelX = width - panelWidth - 12; panelY = bottom + 5;
            if (menu == Menu.FILTERS) {
                int py = panelY + 17;
                for (String choice : List.of("auto", "tray", "all")) {
                    String label = choice.equals("auto") ? "Auto" : choice.equals("tray") ? "Tray only" : "Tray + inventory";
                    add(choice, label + (mode.equals(choice) ? " (selected)" : ""), panelX + 5, py, panelWidth - 10, () -> source.action("source_" + choice, null)); py += 24;
                }
                int bw = (panelWidth - 15) / 2;
                for (int i = 0; i < 4; i++) {
                    final int limit = i;
                    add("missing_" + i, (i == 0 ? "Ready" : "Up to " + i) + (source.limit == i ? " (selected)" : ""), panelX + 5 + i % 2 * (bw + 5), panelY + 105 + i / 2 * 24, bw,
                            () -> { source.limit = limit; source.refresh(); });
                }
                panelBottom = panelY + 156;
            } else if (menu == Menu.ACTIONS) {
                add("details", "Details " + (source.detailPage + 1) + "/" + source.detailPages, panelX + 5, panelY + 5, panelWidth - 10, () -> { source.nextDetails(); dismiss(); });
                add("read", "Read recipe", panelX + 5, panelY + 29, panelWidth - 10, () -> { mc.getNarrator().sayNow(source.spokenRecipe()); dismiss(); });
                add("return", "Return all to inventory", panelX + 5, panelY + 53, panelWidth - 10, () -> { source.action("return_all", null); dismiss(); });
                add("settings", "Settings", panelX + 5, panelY + 77, panelWidth - 10, () -> { dismiss(); focus = "actions"; settingsParent = mc.screen; mc.setScreen(CookbookPreferences.screen(settingsParent)); });
                panelBottom = panelY + 102;
            }
        }
        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i); String id = ids.get(i); b.setFocused(id.equals(focus));
            b.active = List.of("filters", "actions", "return", "settings").contains(id) || source.settingsReady();
            if (List.of("favorite", "read").contains(id) && source.displayed.isEmpty()) b.active = false;
            if (id.equals("details") && source.detailPages <= 1) b.active = false;
        }
    }
    private void add(String id, String label, int x, int y, int w, Runnable action) {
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
        Button b = icon == null ? builder.build() : builder.build(value -> new IconButton(value, icon));
        b.setTooltip(Tooltip.create(Component.literal(id.equals("filters") ? "Choose Auto or a manual source and a missing-type limit. Tab moves between controls; Escape dismisses the menu." : label)));
        buttons.add(b); ids.add(id);
    }
    /** Native button background, input and narration; only its label layout gains an optional glyph. */
    private static final class IconButton extends Button {
        private final ResourceLocation icon;
        IconButton(Button.Builder builder, String name) {
            super(builder);
            icon = ResourceLocation.fromNamespaceAndPath("cookery_stock_aid", "textures/gui/icons/" + name + ".png");
        }
        @Override public void renderString(GuiGraphics graphics, Font font, int color) {
            // At very narrow widths the action text has priority over decorative artwork.
            if (getWidth() < 40) { super.renderString(graphics, font, color); return; }
            graphics.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
            try {
                graphics.blit(icon, getX() + 5, getY() + (getHeight() - 12) / 2, 0, 0, 12, 12, 12, 12);
            } finally { graphics.setColor(1, 1, 1, 1); }
            renderScrollingString(graphics, font, getMessage(), getX() + 21, getY(), getX() + getWidth() - 5, getY() + getHeight(), color);
        }
    }
    private String feedback() {
        String outcome = source.view.state().data().getString("message");
        if (!source.settingsReady()) return (outcome.isEmpty() ? "" : outcome + " ")
                + "Recipe preferences are unavailable. Open Settings for details. You can still return tray items.";
        return outcome;
    }
    private int textHeight(String message) { return Minecraft.getInstance().font.split(Component.literal(message), Math.max(1, width - 18)).size() * Minecraft.getInstance().font.lineHeight; }
}
