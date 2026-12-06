package design.inherent.diegesisbook.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.Book;
import design.inherent.diegesisbook.*;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Glue only: all additional behavior is opt-in and lives in the extractable bridge. */
@Mixin(value = Book.class, remap = false)
public abstract class BookMixin implements ExtendedBook {
    @Unique private BookExtension stockAid$extension;
    @Override public void stockAid$attach(BookBinding binding) { stockAid$extension = new BookExtension(this, binding); }
    @Override public void stockAid$openSearch() { if (stockAid$extension != null) stockAid$extension.openSearch(); }
    @Override public boolean stockAid$key(int key,int scan,int modifiers) { return stockAid$extension != null && stockAid$extension.key(key,scan,modifiers); }
    @Override public boolean stockAid$character(char character,int modifiers) { return stockAid$extension != null && stockAid$extension.character(character,modifiers); }
    @Inject(method = "shut", at = @At("HEAD"))
    private void stockAid$closeSearch(StationView view, CallbackInfo ci) { if (stockAid$extension != null) stockAid$extension.closeSearch(); }
    @Inject(method = "drawTabs", at = @At("HEAD"), cancellable = true)
    private void stockAid$searchSlip(@Coerce Object sheet, CallbackInfo ci) { if (stockAid$extension != null && stockAid$extension.handlesSearch() && (boolean)NativeBookAccess.call(this,"searching")) ci.cancel(); }
    @Inject(method = "pages", at = @At("HEAD"), cancellable = true)
    private void stockAid$pages(CallbackInfoReturnable<Integer> ci) { if (stockAid$extension != null && stockAid$extension.lines()) ci.setReturnValue(stockAid$extension.pages()); }
    @Inject(method = "placeIndex", at = @At("RETURN"), cancellable = true)
    private void stockAid$index(@Coerce Object entry, CallbackInfoReturnable<Integer> ci) { if (stockAid$extension != null && stockAid$extension.lines()) ci.setReturnValue(stockAid$extension.pageIndex(ci.getReturnValue())); }
    @Inject(method = "entryAt", at = @At("HEAD"), cancellable = true)
    private void stockAid$entry(float x, float y, CallbackInfoReturnable<Object> ci) { if (stockAid$extension != null && stockAid$extension.lines()) ci.setReturnValue(stockAid$extension.entryAt(x, y)); }
    @Inject(method = "drawList", at = @At("HEAD"), cancellable = true)
    private void stockAid$list(@Coerce Object sheet, @Coerce Object leaf, boolean live, CallbackInfo ci) { if (stockAid$extension != null && stockAid$extension.drawList(sheet, leaf, live)) ci.cancel(); }
    @Inject(method = "drawList", at = @At("TAIL"))
    private void stockAid$batchBack(@Coerce Object sheet, @Coerce Object leaf, boolean live, CallbackInfo ci) { if (stockAid$extension != null) stockAid$extension.drawBatchBack(sheet, leaf, live); }
    @Redirect(method = "lay", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book;closePlace()V"))
    private void stockAid$keepVariants(Book target) { if (stockAid$extension == null || !stockAid$extension.keepVariantsOpen()) NativeBookAccess.call(target, "closePlace"); }
    @Inject(method = "seeShown", at = @At("HEAD"), cancellable = true)
    private void stockAid$seen(CallbackInfo ci) { if (stockAid$extension != null && stockAid$extension.lines()) { stockAid$extension.seeShown(); ci.cancel(); } }
    @Inject(method = "shownAt", at = @At("HEAD"), cancellable = true)
    private void stockAid$shown(@Coerce Object entry, CallbackInfoReturnable<Object> ci) { if (stockAid$extension != null) ci.setReturnValue(stockAid$extension.preferred(entry)); }
    @Inject(method = "onRibbon", at = @At("HEAD"), cancellable = true)
    private void stockAid$ribbon(CallbackInfoReturnable<Boolean> ci) { if (stockAid$extension != null) ci.setReturnValue(false); }
    @Redirect(method = "side", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book$Sheet;ribbon(Z)V"))
    private void stockAid$drawRibbon(@Coerce Object sheet, boolean lit) { if (stockAid$extension == null) NativeBookAccess.call(sheet, "ribbon", lit); }
    @Inject(method = "side", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V", remap = true))
    private void stockAid$actions(PoseStack pose, MultiBufferSource buffers, boolean left, float turn, float height, @Coerce Object leaf, boolean resting, CallbackInfo ci) { if (stockAid$extension != null) stockAid$extension.drawActions(pose, buffers, left, resting); }
    @Inject(method = "followCursor", at = @At("TAIL"))
    private void stockAid$cursor(StationView view, CallbackInfo ci) { if (stockAid$extension != null) stockAid$extension.cursor(view); }
    // Native take() still recognizes a deliberate resize. Only the idle corner hover cue is suppressed.
    @Redirect(method = "place", at = @At(value = "INVOKE", target = "Lcom/pockyl/diegesis/api/client/book/Book;corner(F)[I"))
    private int[] stockAid$quietCorner(Book target, float margin) { return stockAid$extension == null ? (int[])NativeBookAccess.call(target, "corner", margin) : null; }
    @Inject(method = "onNothing", at = @At("HEAD"), cancellable = true)
    private void stockAid$empty(CallbackInfoReturnable<Boolean> ci) { if (stockAid$extension != null && stockAid$extension.overAction()) ci.setReturnValue(false); }
    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private void stockAid$click(StationView view, int button, CallbackInfo ci) { if (stockAid$extension != null && stockAid$extension.click(view, button)) ci.cancel(); }
    @Inject(method = "frame", at = @At("TAIL"))
    private void stockAid$tooltip(StationView view, float dt, CallbackInfo ci) { if (stockAid$extension != null) stockAid$extension.frame(view); }
}
