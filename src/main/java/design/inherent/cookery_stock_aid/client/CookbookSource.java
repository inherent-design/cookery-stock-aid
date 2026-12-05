package design.inherent.cookery_stock_aid.client;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookPage;
import com.pockyl.diegesis.api.client.book.BookPageDrawer;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import design.inherent.cookery_stock_aid.Cookbook;
import design.inherent.cookery_stock_aid.CookbookLogic;
import design.inherent.cookery_stock_aid.RecipeCatalog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

/** Immutable published recipe/stock snapshots refreshed by tick, never by drawing. */
final class CookbookSource implements BookSource {
    static long recipeEpoch;
    private static final String EMPTY = "cookery_stock_aid:no_matches";
    private static final ResourceLocation LIST_FONT = ResourceLocation.fromNamespaceAndPath("cookery_stock_aid", "book_small");
    final StationView view;
    int limit = 1;
    boolean favoritesOnly;
    int detailPage, detailPages = 1;
    String displayed = "";
    private String emptyReason = "";
    private final String session = UUID.randomUUID().toString();
    private List<RecipeCatalog.Entry> index = List.of();
    private List<BookPage> pages = List.of();
    private Map<String, RecipeCatalog.Match> matches = Map.of();
    private Map<String, List<Requirement>> requirements = Map.of();
    private Map<String, Component> nutrition = Map.of();
    private Map<ResourceLocation, ItemStack> baseDisplays = Map.of();
    private List<ItemStack> previousStock = List.of();
    private RecipeManager manager;
    private long observedEpoch = -1;
    private CompoundTag previousData;
    private int previousLimit = -1;
    private boolean previousFavorites;
    private CookbookPreferences.Values previousPreferences;
    private Boolean rememberAtOpen;
    private boolean restoringSelection = true;
    private record Requirement(Ingredient ingredient, int required, int missing) {}

    CookbookSource(StationView view) { this.view = view; }
    void begin() { rememberAtOpen = null; restoringSelection = true; refresh(); }
    boolean readyForBook() { return settingsReady() && view.state().data().hasUUID("book_id") && !pages.isEmpty(); }
    void restoringSelection(boolean restoring) { restoringSelection = restoring; }

    void refresh() {
        var mc = Minecraft.getInstance(); if (mc.player == null) { pages = List.of(); return; }
        var preferences = CookbookPreferences.current();
        if (preferences.isEmpty()) { pages = List.of(); previousPreferences = null; return; }
        if (rememberAtOpen == null) { rememberAtOpen = preferences.get().rememberRecipe(); view.setInventoryOpen(preferences.get().inventoryOpen()); }
        if (previousPreferences == null || previousPreferences.missingTypes() != preferences.get().missingTypes()) limit = preferences.get().missingTypes();
        boolean preferenceChanged = !preferences.get().equals(previousPreferences); previousPreferences = preferences.get();
        var currentManager = view.level().getRecipeManager();
        boolean reloaded = manager != currentManager || observedEpoch != recipeEpoch;
        if (reloaded) {
            manager = currentManager; observedEpoch = recipeEpoch; index = RecipeCatalog.read(manager, view.level().registryAccess());
            Map<ResourceLocation, ItemStack> displays = new HashMap<>();
            for (var entry : index) if (entry.soupBase() != null && !displays.containsKey(entry.soupBase())) {
                var base = com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager.getSoupBase(entry.soupBase());
                displays.put(entry.soupBase(), base == null ? ItemStack.EMPTY : base.getDisplayStack().copy());
            }
            baseDisplays = Map.copyOf(displays);
        }
        CompoundTag data = view.state().data(); List<ItemStack> stock = new ArrayList<>();
        for (ItemStack stack : view.state().getItems(Cookbook.TRAY)) if (!stack.isEmpty()) stock.add(stack.copy());
        if (!CookbookLogic.usesTrayOnly(view.state())) {
            var inventory = mc.player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) { ItemStack stack = inventory.getItem(i); if (!stack.isEmpty() && !stack.is(Cookbook.ITEM)) stock.add(stack.copy()); }
        }
        if (!reloaded && !preferenceChanged && data.equals(previousData) && previousLimit == limit && previousFavorites == favoritesOnly && sameStock(stock, previousStock)) return;
        previousStock = List.copyOf(stock); previousData = data.copy(); previousLimit = limit; previousFavorites = favoritesOnly;
        var favorites = CookbookLogic.favorites(data); List<BookPage> result = new ArrayList<>(); Map<String, RecipeCatalog.Match> published = new HashMap<>();
        Map<String, List<Requirement>> publishedRequirements = new HashMap<>();
        Map<String, Component> publishedNutrition = new HashMap<>();
        List<RecipeCatalog.Match> ranked = favoritesOnly
                ? index.stream().filter(e -> favorites.contains(e.id().toString())).map(e -> RecipeCatalog.match(e, stock)).toList()
                : RecipeCatalog.suggestions(index, stock, limit);
        for (var match : ranked) {
            var entry = match.recipe(); String id = entry.id().toString(); published.put(id, match);
            var food = entry.result().getFoodProperties(mc.player);
            publishedNutrition.put(id, food == null ? Component.literal("Nutrition unavailable")
                    : Component.literal("Hunger +" + food.nutrition() + " · Saturation +" + String.format(java.util.Locale.ROOT, "%.1f", food.saturation())));
            int[] groups = entry.groups(), shortages = match.missingByPosition();
            Map<Integer, Requirement> grouped = new java.util.LinkedHashMap<>();
            for (int p = 0; p < groups.length; p++) {
                Requirement before = grouped.get(groups[p]);
                grouped.put(groups[p], new Requirement(entry.ingredients().get(p), (before == null ? 0 : before.required()) + 1, (before == null ? 0 : before.missing()) + shortages[p]));
            }
            publishedRequirements.put(id, List.copyOf(grouped.values()));
            String status = match.stockReady() ? "Stock ready" : match.missingTypes() == 0 ? "Needs vessel" : "Missing " + match.missingTypes() + (match.missingTypes() == 1 ? " type" : " types");
            String note = match.stockReady() ? "Ready" : match.missingTypes() == 0 ? "Vessel" : "−" + match.missingTypes();
            // Our drawer and notes own readiness. Empty display ingredients prevent the native book from
            // silently re-matching against the full player inventory when the selected source is tray-only.
            ItemStack display = entry.result();
            display.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, display.getHoverName().copy().withStyle(style -> style.withFont(LIST_FONT)));
            result.add(new BookPage(id, display, List.of(), List.of(), Component.literal(note).withStyle(style -> style.withFont(LIST_FONT)), entry.station(), id));
        }
        if (favoritesOnly) for (String id : favorites) if (!published.containsKey(id)) {
            result.add(new BookPage(id, new ItemStack(net.minecraft.world.item.Items.BARRIER), List.of(), List.of(), Component.literal("Recipe unavailable · remove this favorite if no longer needed"), "Unavailable", id));
        }
        if (result.isEmpty()) {
            displayed = "";
            emptyReason = favoritesOnly ? "No favorites yet. Choose a suggestion and select Favorite."
                    : stock.isEmpty() ? "This source has no ingredients. Add items to the tray or choose Tray + inventory."
                    : "No recipes match this stock and missing-ingredient limit. Add ingredients or increase the limit.";
            var placeholder = new ItemStack(net.minecraft.world.item.Items.PAPER);
            placeholder.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal(favoritesOnly ? "No favorites" : "No suggestions"));
            result.add(new BookPage(EMPTY, placeholder, List.of(), List.of(), Component.empty(), "Suggestions", EMPTY));
        }
        matches = Map.copyOf(published); requirements = Map.copyOf(publishedRequirements); nutrition = Map.copyOf(publishedNutrition); pages = List.copyOf(result);
    }

    void action(String name, String recipe) {
        CompoundTag payload = new CompoundTag(); payload.putLong(CookbookLogic.REVISION, view.state().data().getLong(CookbookLogic.REVISION));
        if (recipe != null) payload.putString("recipe", recipe); view.sendAction(name, payload);
    }
    boolean isFavorite() { return CookbookLogic.favorites(view.state().data()).contains(displayed); }
    boolean settingsReady() { return previousPreferences != null; }
    void nextDetails() { detailPage = (detailPage + 1) % Math.max(1, detailPages); }
    Component spokenRecipe() {
        var match = matches.get(displayed); if (match == null) return Component.literal("That recipe is unavailable.");
        var e = match.recipe(); StringBuilder text = new StringBuilder(e.result().getHoverName().getString()).append(". ").append(e.station()).append(e.flexible() ? ", flexible. " : ", normal. ");
        for (var row : requirements.getOrDefault(displayed, List.of())) text.append(ingredientName(row.ingredient()).getString()).append(" times ").append(row.required()).append(row.missing() == 0 ? ": available. " : ": need " + row.missing() + " more. ");
        text.append(nutrition.getOrDefault(displayed, Component.empty()).getString()).append(". Values describe the displayed recipe item; cooking quality and player limits can change restoration. ");
        text.append(match.vesselAvailable() ? "Vessel available or not required. " : "Serving vessel needed. ");
        if (e.soupBase() != null) text.append("Soup base: ").append(baseName(e.soupBase())).append(". ");
        return Component.literal(text.toString());
    }
    @Override public List<BookPage> pages(StationView ignored) { return pages; }
    @Override public Object current(StationView ignored) {
        if (restoringSelection) return Boolean.TRUE.equals(rememberAtOpen) || pages.isEmpty() ? null : pages.getFirst().key();
        if (pages.stream().anyMatch(page -> page.key().toString().equals(displayed))) return displayed;
        return pages.isEmpty() ? null : pages.getFirst().key();
    }
    @Override public boolean followsCurrent() { return true; }
    @Override public boolean openByDefault() { return true; }
    @Override public boolean sorted() { return false; }
    @Override public boolean marksReady() { return false; }
    @Override public boolean listedAsLines() { return true; }
    @Override public String memory() {
        CompoundTag data = view.state().data();
        String book = data.hasUUID("book_id") ? data.getUUID("book_id").toString() : session;
        return "cookery_stock_aid:" + book;
    }
    @Override public BookPageDrawer drawer(BookPage page) { return (canvas, current) -> draw(canvas, current); }

    private void draw(PageCanvas c, BookPage page) {
        if (c.live()) {
            String id = page.key().toString();
            String current = id.equals(EMPTY) || (!matches.containsKey(id) && !CookbookLogic.favorites(view.state().data()).contains(id)) ? "" : id;
            if (!displayed.equals(current)) { displayed = current; detailPage = 0; }
        }
        float x = c.left() + 3, width = c.width() - x - 4, scale = .52f * (previousPreferences == null ? 1 : previousPreferences.detailTextSize() / 100f), y = 4;
        if (page.key().toString().equals(EMPTY)) {
            c.wrapped(Component.literal(favoritesOnly ? "No favorites" : "No suggestions"), x, y, width, scale, 2);
            c.wrapped(Component.literal(emptyReason), x, y + 17, width, scale, 8); return;
        }
        var match = matches.get(page.key().toString());
        if (match == null) { c.wrapped(Component.literal("Recipe unavailable after reload. You can remove the favorite; its ID is retained."), x, y, width, scale, 6); return; }
        var entry = match.recipe();
        c.item(entry.result(), x, y, 12);
        y += Math.max(12, c.wrapped(entry.result().getHoverName(), x + 15, y, width - 15, scale, 3)) + 3;
        Component food = nutrition.getOrDefault(page.key().toString(), Component.literal("Nutrition unavailable"));
        float foodHeight = c.wrapped(food, x, y, width, scale, 2);
        c.tooltip(x, y, width, foodHeight, List.of(food, Component.literal("Per item, from the displayed recipe result. Cooking quality and player limits can change restoration.")));
        y += foodHeight + 3;
        String status = match.stockReady() ? "Stock ready" : match.missingTypes() == 0 ? "Needs vessel" : "Missing " + match.missingTypes() + (match.missingTypes() == 1 ? " type" : " types");
        y += c.wrapped(Component.literal(entry.station() + " · " + (entry.flexible() ? "Flexible" : "Normal")), x, y, width, scale, 2) + 2;
        y += c.wrapped(Component.literal(status), x, y, width, scale, 2) + 4;
        float footerScale = scale * .9f;
        Component vesselName = entry.vessel().isEmpty() ? Component.literal("None") : ingredientName(entry.vessel());
        ItemStack[] vessels = entry.vessel().getItems(); boolean vesselIcon = vessels.length > 0;
        float vesselWidth = width - (vesselIcon ? 11 : 0);
        float vesselHeight = Minecraft.getInstance().font.lineHeight * footerScale + wrappedHeight(vesselName, vesselWidth, footerScale, 2) + 3;
        Component baseText = entry.soupBase() == null ? Component.empty() : Component.literal("Base: " + baseName(entry.soupBase()));
        ItemStack baseDisplay = entry.soupBase() == null ? ItemStack.EMPTY : baseDisplays.getOrDefault(entry.soupBase(), ItemStack.EMPTY);
        float baseHeight = entry.soupBase() == null ? 0 : Math.max(8, wrappedHeight(baseText, width - (baseDisplay.isEmpty() ? 0 : 11), footerScale, 2)) + 3;
        float footerY = c.height() - vesselHeight - baseHeight - 2;
        float bottom = footerY - 3;
        var lines = requirements.getOrDefault(page.key().toString(), List.of());
        List<List<Requirement>> laidOut = new ArrayList<>(); List<Requirement> current = new ArrayList<>(); float used = 0;
        for (var row : lines) {
            float height = requirementHeight(row, width - 11, scale);
            if (!current.isEmpty() && used + height > Math.max(1, bottom - y)) { laidOut.add(List.copyOf(current)); current.clear(); used = 0; }
            current.add(row); used += height;
        }
        if (!current.isEmpty() || laidOut.isEmpty()) laidOut.add(List.copyOf(current));
        detailPages = laidOut.size(); detailPage = Math.min(detailPage, detailPages - 1);
        for (var row : laidOut.get(detailPage)) {
            Ingredient ingredient = row.ingredient(); ItemStack[] choices = ingredient.getItems();
            if (choices.length > 0) c.item(choices[0], x, y, 8);
            Component label = requirementLabel(row); float height = requirementHeight(row, width - 11, scale);
            Component shortage = shortageLabel(row);
            c.tooltip(x, y, width, height, row.missing() == 0 ? List.of(label) : List.of(label, shortage));
            float nameHeight = c.wrapped(label, x + 11, y, width - 11, scale, 3);
            if (row.missing() > 0) c.wrapped(shortage, x + 11, y + nameHeight, width - 11, scale, 1);
            y += height;
        }
        Component vesselText = Component.literal("Vessel:\n").append(vesselName);
        c.tooltip(x, footerY, width, vesselHeight, List.of(vesselText));
        if (vesselIcon) c.item(vessels[0], x, footerY, 8);
        c.text(Component.literal("Vessel:"), x + (vesselIcon ? 11 : 0), footerY, footerScale);
        c.wrapped(vesselName, x + (vesselIcon ? 11 : 0), footerY + Minecraft.getInstance().font.lineHeight * footerScale, vesselWidth, footerScale, 2);
        if (entry.soupBase() != null) {
            float baseY = footerY + vesselHeight;
            c.tooltip(x, baseY, width, baseHeight, List.of(baseText, Component.literal(entry.soupBase().toString())));
            if (!baseDisplay.isEmpty()) c.item(baseDisplay, x, baseY, 8);
            c.wrapped(baseText, x + (baseDisplay.isEmpty() ? 0 : 11), baseY, width - (baseDisplay.isEmpty() ? 0 : 11), footerScale, 2);
        }
    }

    private String baseName(ResourceLocation id) {
        ItemStack display = baseDisplays.getOrDefault(id, ItemStack.EMPTY);
        return display.isEmpty() ? id.toString() : display.getHoverName().getString();
    }
    private static Component requirementLabel(Requirement row) { return ingredientName(row.ingredient()).copy().append(" ×" + row.required()); }
    private static Component shortageLabel(Requirement row) { return Component.literal(row.missing() + " missing").withStyle(ChatFormatting.RED); }
    private static float requirementHeight(Requirement row, float width, float scale) {
        float height = wrappedHeight(requirementLabel(row), width, scale, 3);
        if (row.missing() > 0) height += Minecraft.getInstance().font.lineHeight * scale;
        return Math.max(8, height) + 3;
    }
    private static float wrappedHeight(Component text, float width, float scale, int maximumLines) {
        int lines = Minecraft.getInstance().font.split(text, Math.max(1, (int) (width / scale))).size();
        return Math.min(maximumLines, lines) * Minecraft.getInstance().font.lineHeight * scale;
    }
    private static Component ingredientName(Ingredient ingredient) {
        ItemStack[] choices = ingredient.getItems(); return choices.length == 0 ? Component.literal("Unavailable ingredient") : choices.length == 1 ? choices[0].getHoverName() : choices[0].getHoverName().copy().append(" or alternatives");
    }
    private static boolean sameStock(List<ItemStack> a, List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!ItemStack.matches(a.get(i), b.get(i))) return false; return true;
    }
}
