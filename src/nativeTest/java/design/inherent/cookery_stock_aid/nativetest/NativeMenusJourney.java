package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import com.pockyl.diegesis.impl.client.focus.FocusScreen;
import design.inherent.cookery_stock_aid.CookbookLogic;
import design.inherent.cookery_stock_aid.client.CookbookPreferences;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Excluded actual-root input checks. Canvas recording distinguishes item submission from visual inspection. */
final class NativeMenusJourney {
    private static int phase, wait, originalScale;
    private static final List<String> observations = new ArrayList<>();
    static boolean tick(StationView view, Map<String, Object> report) throws Exception {
        var mc = Minecraft.getInstance(); report.put("menuPhase", phase); report.put("observations", observations);
        if (++wait < 12) return false;
        if (phase == 0) {
            require(CookbookLogic.sourceMode(view.state().data()).equals("auto"), "New book defaults to Auto");
            require(CookbookPreferences.current().orElseThrow().missingTypes() == 1, "Owned fixture defaults to missing one");
            require(buttons().size() == 4, "Only four main actions remain visible");
            verifyIconResources(report);
            require(icon("Filters").endsWith("/filters.png") && icon("Show favorites").endsWith("/favorites.png")
                    && icon("Favorite recipe").endsWith("/favorite-off.png"), "Actual toolbar separates filters, collection and recipe toggle glyphs");
            originalScale = mc.options.guiScale().get();
            press(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_SHIFT); require(focused().equals("Actions"), "Initial reverse Tab reaches final main action");
            press(GLFW.GLFW_KEY_ENTER, 0); next("default_auto_one_and_keyboard_action_menu");
        } else if (phase == 1) {
            require(icon("Read recipe").endsWith("/read-recipe.png") && icon("Return all to inventory").endsWith("/return-all-to-inventory.png")
                    && icon("Settings").endsWith("/settings.png"), "Original action controls retain distinct labelled glyphs");
            report.put("actionIconStates", buttons().stream().map(b -> Map.of("label", b.getMessage().getString(), "active", b.active, "color", b.getFGColor())).toList());
            capture("actions.png");
            require(focused().equals("Read recipe"), "Action menu focuses first enabled recipe action, not Return all");
            press(GLFW.GLFW_KEY_TAB, 0); require(focused().equals("Return all to inventory"), "Keyboard can reach item recovery");
            press(GLFW.GLFW_KEY_TAB, 0); require(focused().equals("Settings"), "Keyboard can reach Settings");
            press(GLFW.GLFW_KEY_ENTER, 0); next("native_settings_activation");
        } else if (phase == 2) {
            require(mc.screen.getClass().getName().startsWith("design.inherent.reform."), "Original shared configuration opens");
            mc.screen.onClose(); next("original_child_return");
        } else if (phase == 3) {
            if (!(mc.screen instanceof FocusScreen)) return false;
            require(focused().equals("Actions"), "Settings return retains its menu trigger focus");
            press(GLFW.GLFW_KEY_TAB, 0); require(focused().equals("Filters"), "Main traversal wraps to Filters");
            press(GLFW.GLFW_KEY_ENTER, 0);
            require(has("Auto (selected)") && has("Up to 1 (selected)"), "Filter menu visibly identifies Auto and missing-one defaults");
            require(icon("Tray only").endsWith("/tray.png") && icon("Tray + inventory").endsWith("/inventory.png")
                    && icon("Auto (selected)").isEmpty(), "Source artwork supplements explicit source labels without inventing an Auto symbol");
            capture("filters.png"); NativeCookbookJourney.button("Tray only"); next("explicit_manual_source_selected");
        } else if (phase == 4) {
            if (!CookbookLogic.sourceMode(view.state().data()).equals("tray")) return false;
            require(CookbookLogic.usesTrayOnly(view.state()), "Empty manual Tray only remains manual");
            NativeCookbookJourney.button("Auto"); NativeCookbookJourney.button("Up to 2");
            require(((Number)field(source(), "limit")).intValue() == 2, "Missing limit changes through actual menu");
            NativeCookbookJourney.button("Up to 1"); next("manual_auto_and_bounded_limit_controls");
        } else if (phase == 5) {
            if (!CookbookLogic.sourceMode(view.state().data()).equals("auto")) return false;
            press(GLFW.GLFW_KEY_ESCAPE, 0);
            require(menu().equals("NONE") && focused().equals("Filters") && mc.screen instanceof FocusScreen, "Escape closes only the menu and restores trigger focus");
            press(GLFW.GLFW_KEY_ENTER, 0); mc.options.guiScale().set(originalScale == 3 ? 4 : 3); mc.resizeDisplay(); next("original_menu_reflow_requested");
        } else if (phase == 6) {
            int width = mc.getWindow().getGuiScaledWidth(), height = mc.getWindow().getGuiScaledHeight();
            require(focused().equals("Auto (selected)"), "Menu focus survives native resize");
            List<Button> controls = buttons();
            for (Button b : controls) require(b.getX() >= 4 && b.getY() >= 4 && b.getX()+b.getWidth() <= width-4 && b.getY()+b.getHeight() <= height-4, "Native button stays inside resized viewport: " + b.getMessage().getString());
            for (int i=0;i<controls.size();i++) for (int k=i+1;k<controls.size();k++) {
                Button a=controls.get(i), b=controls.get(k);
                require(a.getX()+a.getWidth()<=b.getX() || b.getX()+b.getWidth()<=a.getX() || a.getY()+a.getHeight()<=b.getY() || b.getY()+b.getHeight()<=a.getY(), "Menu action bounds do not overlap");
            }
            report.put("resizedViewport", List.of(width,height)); capture("menu-reflow.png");
            mc.options.guiScale().set(originalScale); mc.resizeDisplay(); next("native_reflow_focus_bounds_pass");
        } else if (phase == 7) {
            FocusScreen.forcedMouse = new double[]{9,150}; mc.screen.mouseMoved(9,150); mc.screen.mouseClicked(9,150,0); mc.screen.mouseReleased(9,150,0);
            report.put("outsideClickImmediate", Map.of("menu",menu(),"focusedNativeButton",focused(),"retainedFocusIdentity",field(overlay(),"focus")));
            require(menu().equals("NONE") && field(overlay(),"focus").equals("filters"), "Outside click dismisses menu and retains trigger identity before the next render");
            next("outside_click_dispatched_before_native_layout_refresh");
        } else if (phase == 8) {
            require(menu().equals("NONE") && focused().equals("Filters"), "Next native frame restores actual trigger focus after outside dismissal");
            require(mc.player.getInventory().getItem(1).getCount()==5 && mc.player.inventoryMenu.getCarried().isEmpty(), "Dismissal leaves all five eggs and empty cursor");
            NativeCookbookJourney.button("Show favorites"); next("original_favorite_soup_publication");
        } else if (phase == 9) {
            if (!field(source(),"displayed").equals("kaleidoscope_cookery:stockpot/beef_meatball_soup")) return false;
            require(icon("Remove favorite").endsWith("/favorite-on.png") && icon("Show suggestions").isEmpty(), "Filled favorite and suggestions preserve distinct meanings");
            Object source=source(); var spoken=source.getClass().getDeclaredMethod("spokenRecipe");spoken.setAccessible(true);
            String narration=((Component)spoken.invoke(source)).getString();
            require(!narration.toLowerCase().contains("not been checked") && !narration.toLowerCase().contains("not checked"), "No station disclaimer in recipe narration");
            List<String> items=new ArrayList<>(), texts=new ArrayList<>();
            PageCanvas canvas=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,method,args)->switch(method.getName()) {
                case "width" -> 100f; case "height" -> 110f; case "left","middle","time" -> 0f;
                case "live","leftPage","hovered" -> false; case "ink" -> 0xFF000000;
                case "item" -> {items.add(BuiltInRegistries.ITEM.getKey(((ItemStack)args[0]).getItem()).toString());yield null;}
                case "wrapped" -> {Component text=(Component)args[0];texts.add(text.getString());yield Math.min((Integer)args[5],mc.font.split(text,Math.max(1,(int)((Float)args[3]/(Float)args[4]))).size())*mc.font.lineHeight*(Float)args[4];}
                default -> null;
            });
            BookSource original=(BookSource)source;var page=original.pages(view).getFirst();original.drawer(page).draw(canvas,page);
            require(items.contains("minecraft:bowl") && items.contains("minecraft:water_bucket"), "Actual drawer submits native serving vessel and registered base display items");
            require(texts.stream().noneMatch(t->t.toLowerCase().contains("not checked")), "No station footer callout");
            report.put("drawerItemSubmissions",items);report.put("drawerText",texts);report.put("spokenRecipe",narration);
            capture("soup-icons.png"); report.put("menusPassed",true);next("actual_base_vessel_draw_and_no_station_disclaimer");return true;
        }
        if(wait>220)throw new IllegalStateException("Menu phase timed out: "+phase);
        return false;
    }
    private static Object overlay()throws Exception {Field f=FocusScreen.class.getDeclaredField("overlay");f.setAccessible(true);return f.get(null);}
    private static String icon(String label)throws Exception {
        Button button=buttons().stream().filter(b->b.getMessage().getString().equals(label)).findFirst().orElseThrow();
        if(button.getClass()==Button.class)return "";
        require(button.getWidth()>=Minecraft.getInstance().font.width(button.getMessage())+26,"Native glyph and complete label have separate space: "+label);
        return field(button,"icon").toString();
    }
    private static void verifyIconResources(Map<String,Object> report)throws Exception {
        var resources=Minecraft.getInstance().getResourceManager();
        var prefix="textures/gui/icons/";
        var id=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cookery_stock_aid",prefix+"provenance.json");
        try(var reader=resources.openAsReader(id)) {
            var manifest=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
            List<String> decoded=new ArrayList<>();
            for(var value:manifest.getAsJsonArray("icons")) {
                var icon=value.getAsJsonObject();var name=icon.get("file").getAsString();
                try(var input=resources.open(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("cookery_stock_aid",prefix+name));
                    var image=com.mojang.blaze3d.platform.NativeImage.read(input)) {
                    require(image.getWidth()==12 && image.getHeight()==12,"Native action PNG retains12px dimensions: "+name);
                    var rows=icon.getAsJsonArray("rows");
                    for(int y=0;y<12;y++)for(int x=0;x<12;x++) {
                        int pixel=image.getPixelRGBA(x,y);boolean filled=rows.get(y).getAsString().charAt(x)=='1';
                        require(filled ? pixel==-1 : (pixel>>>24)==0,"Native decoded pixels equal reviewed rows: "+name);
                    }
                    decoded.add(name);
                }
            }
            require(decoded.size()==10,"All ten reviewed action/source resources decoded");report.put("nativeDecodedIcons",decoded);
        }
    }
    private static Object source()throws Exception {return field(overlay(),"source");}
    private static Object field(Object object,String name)throws Exception {Field f=object.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(object);}
    @SuppressWarnings("unchecked") private static List<Button> buttons()throws Exception {return (List<Button>)field(overlay(),"buttons");}
    private static String focused()throws Exception {return buttons().stream().filter(Button::isFocused).map(b->b.getMessage().getString()).findFirst().orElse("");}
    private static boolean has(String text)throws Exception {return buttons().stream().anyMatch(b->b.getMessage().getString().equals(text));}
    private static String menu()throws Exception {return field(overlay(),"menu").toString();}
    private static void press(int key,int modifiers){Minecraft.getInstance().screen.keyPressed(key,0,modifiers);}
    private static void capture(String name){var mc=Minecraft.getInstance();net.minecraft.client.Screenshot.grab(java.nio.file.Path.of(System.getProperty("stockaid.reportRoot")).toFile(),name,mc.getMainRenderTarget(),ignored->{});}
    private static void require(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static void next(String name){observations.add(name);phase++;wait=0;}
    private NativeMenusJourney(){}
}
