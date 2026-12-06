package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Deterministic boundary inputs through the real nutrition drawer in an initialized client. */
final class NativeNutritionChecks {
    static void check(Map<String,Object> report) throws Exception {
        Class<?> display=Class.forName("design.inherent.cookery_stock_aid.client.NutritionDisplay");
        Class<?> values=Class.forName(display.getName()+"$Values");
        var constructor=values.getDeclaredConstructor(int.class,float.class);constructor.setAccessible(true);
        var draw=display.getDeclaredMethod("draw",PageCanvas.class,values,float.class,float.class,float.class,float.class);draw.setAccessible(true);
        List<Map<String,Object>> cases=new ArrayList<>();
        for(float[] input:new float[][]{{12,12},{3,.5f},{0,0},{24,22.25f},{0,Float.NaN}}) {
            int hunger=(int)input[0];float saturation=input[1];
            List<String> sprites=new ArrayList<>(), text=new ArrayList<>(),tips=new ArrayList<>();
            List<List<Float>> goldPixels=new ArrayList<>();List<Integer> depths=new ArrayList<>();
            PageCanvas canvas=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,method,args)->{
                switch(method.getName()) {
                    case "image" -> {
                        String sprite=args[0].toString();sprites.add(sprite);depths.add((Integer)args[12]);
                        require(Minecraft.getInstance().getResourceManager().getResource((net.minecraft.resources.ResourceLocation)args[0]).isPresent(),"HUD texture resolves in actual client");
                        float x=((Number)args[7]).floatValue(),w=((Number)args[9]).floatValue();require(x>=3 && x+w<=108,"Icon row stays within available width");return null;
                    }
                    case "rect" -> {
                        require((Integer)args[4]==0xFFFFD45C && (Integer)args[5]>1,"Gold contour above the hunger sprite");
                        float w=((Number)args[2]).floatValue(), h=((Number)args[3]).floatValue();
                        require(w>0 && w<=1 && h==1,"Saturation uses silhouette pixels, not square frames");
                        goldPixels.add(List.of(((Number)args[0]).floatValue(),((Number)args[1]).floatValue(),w,h));return null;
                    }
                    case "text", "wrapped" -> {text.add(((Component)args[0]).getString());return 9f;}
                    case "tooltip" -> {for(Object line:(List<?>)args[4])tips.add(((Component)line).getString());return null;}
                    default -> throw new IllegalStateException("Unexpected nutrition canvas call "+method.getName());
                }
            });
            draw.invoke(null,canvas,constructor.newInstance(hunger,saturation),3f,20f,105f,.52f);
            long full=sprites.stream().filter(s->s.endsWith("/food_full.png")).count(),half=sprites.stream().filter(s->s.endsWith("/food_half.png")).count(),empty=sprites.stream().filter(s->s.endsWith("/food_empty.png")).count();
            for(int i=0;i<sprites.size();i++)require(depths.get(i)==1,"Full/half hunger sprites have their own layer");
            if(hunger==12)require(full==6 && half==0 && empty==0 && !goldPixels.isEmpty() && tips.equals(List.of("Hunger: +12","Saturation: +12")),"Twelve points map to six symbols and exact tooltip");
            if(hunger==3)require(full==1 && half==1 && empty==0 && !goldPixels.isEmpty() && goldPixels.stream().allMatch(p->p.get(0)+p.get(2)<=5.25f) && tips.equals(List.of("Hunger: +3","Saturation: +0.5")),"Odd hunger and fractional saturation remain distinct");
            if(hunger==24)require(full==10 && empty==0 && text.equals(List.of("+")) && tips.equals(List.of("Hunger: +24","Saturation: +22.25")),"Visual limit discloses overflow and preserves uncapped values");
            if(hunger==0 && saturation==0)require(full==0 && half==0 && empty==0 && goldPixels.isEmpty() && tips.equals(List.of("Hunger: +0","Saturation: +0")),"Known zero draws no empty icons and keeps two explicit zeros");
            if(Float.isNaN(saturation))require(sprites.isEmpty() && text.equals(List.of("Nutrition unavailable")),"Invalid provider value is not a fake zero");
            cases.add(Map.of("hunger",hunger,"saturation",Float.toString(saturation),"full",full,"half",half,"empty",empty,"goldPixelCount",goldPixels.size(),"tooltip",tips,"text",text));
        }
        report.put("nutritionHudChecks",cases);
    }
    private static void require(boolean okay,String message){if(!okay)throw new IllegalStateException(message);}
    private NativeNutritionChecks(){}
}
