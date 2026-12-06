package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Loaded recipes through the real drawer at the exact native page dimensions. */
final class NativeDetailChecks {
    static void check(StationView view, Object source, Map<String,Object> report) throws Exception {
        BookSource book = (BookSource)source; int rows=0, shortages=0, bases=0; List<Object> examples=new ArrayList<>(); Map<String,Integer> categories=new TreeMap<>();
        for(var recipe:book.pages(view)) {
            List<Map<String,Object>> drawn=new ArrayList<>(); List<float[]> images=new ArrayList<>(); List<float[]> cells=new ArrayList<>(); List<String> labels=new ArrayList<>(); List<List<String>> tips=new ArrayList<>();
            int[] counts={0,0};
            PageCanvas c=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,m,a)->{
                switch(m.getName()) {
                    case "width":return 72f; case "height":return 96f;case "left":return 0f;case "middle":return 36f;case "time":return 0f;
                    case "live", "leftPage", "hovered":return false;
                    case "ink":return 0xFF202020;
                    case "measure":return Minecraft.getInstance().font.width((Component)a[0])*((Number)a[1]).floatValue();
                    case "rect", "item": {
                        float x=((Number)a[1-(m.getName().equals("rect")?1:0)]).floatValue();
                        if(m.getName().equals("item")) {bounds(((Number)a[1]).floatValue(),((Number)a[2]).floatValue(),((Number)a[3]).floatValue(),((Number)a[3]).floatValue());counts[0]++;}
                        else {bounds(((Number)a[0]).floatValue(),((Number)a[1]).floatValue(),((Number)a[2]).floatValue(),((Number)a[3]).floatValue());if((Integer)a[4]==0xFFB52F2F)counts[1]++;if((Integer)a[4]==0x282C241A)cells.add(new float[]{((Number)a[2]).floatValue(),((Number)a[3]).floatValue()});}
                        return null;
                    }
                    case "image": { float x=((Number)a[7]).floatValue(),y=((Number)a[8]).floatValue(),w=((Number)a[9]).floatValue(),h=((Number)a[10]).floatValue();bounds(x,y,w,h);images.add(new float[]{x,y,w,h});return null; }
                    case "tooltip":{if(a[4] instanceof List<?> lines)tips.add(lines.stream().map(line->((Component)line).getString()).toList());return null;}
                    case "text", "wrapped": {
                        Component text=(Component)a[0]; float x=((Number)a[1]).floatValue(),y=((Number)a[2]).floatValue(),scale=((Number)a[m.getName().equals("text")?3:4]).floatValue();
                        int lines=m.getName().equals("text")?1:Math.min(((Number)a[5]).intValue(),Minecraft.getInstance().font.split(text,Math.max(1,(int)(((Number)a[3]).floatValue()/scale))).size());
                        float height=lines*Minecraft.getInstance().font.lineHeight*scale;
                        bounds(x,y,m.getName().equals("text")?Minecraft.getInstance().font.width(text)*scale:((Number)a[3]).floatValue(),height);
                        labels.add(text.getString());drawn.add(Map.of("text",text.getString(),"x",x,"y",y,"height",height));
                        return m.getName().equals("text")?Minecraft.getInstance().font.width(text)*scale:height;
                    }
                    default:throw new IllegalStateException("Unexpected canvas "+m.getName());
                }
            });
            book.drawer(recipe).draw(c,recipe); if(labels.stream().anyMatch(s->s.startsWith("No ")||s.startsWith("Recipe unavailable")))continue;
            var match=((Map<?,?>)field(source,"matches").get(source)).get(recipe.key().toString());
            if(match instanceof design.inherent.cookery_stock_aid.RecipeCatalog.Match actual){categories.merge(actual.recipe().station() + (actual.recipe().flexible()?" flex":" normal"),1,Integer::sum);require(cells.size()==actual.recipe().ingredients().size(),"Every category uses only actual ingredient cells");for(float[] cell:cells)require(cell[0]==cell[1],"Compact input cells are square");}
            require(images.size()>=2,"Actual dish has visible nutrition icons");
            require(labels.stream().filter(s->s.matches("(?:\\+\\d+(?:\\.\\d)?|<0\\.1)")).count()==2,"Two visible rounded numeric amounts");
            require(labels.contains("Vessel:"),"Vessel label is separate");
            require(tips.stream().anyMatch(t->!t.isEmpty()&&t.getFirst().startsWith("Vessel: ")),"Full vessel value remains available on hover");
            for(String label:labels) require(!label.equals("Stock ready")&&!label.matches("Missing \\d+ types?")&&!label.startsWith("Base: "),"Removed summary and inline base");
            if(labels.contains("Base:")){require(tips.stream().anyMatch(t->t.size()==2&&t.getFirst().startsWith("Base: ")),"Full base value and native ID remain available on hover");bases++;}
            var vessel=drawn.stream().filter(r->r.get("text").equals("Vessel:")).findFirst().orElseThrow();
            for(float[] image:images)require(image[1]+image[3]<=((Number)vessel.get("y")).floatValue(),"Nutrition clears footer");
            require(field(source,"detailPages").getInt(source)==1,"Compact details fit one native page");
            shortages+=counts[1];rows++;
            if(examples.size()<4)examples.add(Map.of("recipe",recipe.key().toString(),"text",drawn,"items",counts[0],"shortages",counts[1]));
        }
        require(rows>0&&shortages>0&&bases>0,"Loaded recipes cover detail pages, shortages, and soup bases");
        NativeNutritionChecks.check(report);
        NativeBatchFamilyChecks.check(view,report);
        report.put("detailProjection",Map.of("canvas","72x96 native dimensions; recording commands, not pixels","recipes",rows,"shortages",shortages,"bases",bases,"examples",examples,"categories",categories));
    }
    private static void bounds(float x,float y,float w,float h){require(x>=-.01&&y>=-.01&&x+w<=72.01&&y+h<=96.01,"Detail bounds "+List.of(x,y,w,h));}
    private static Field field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
    private static void require(boolean b,String s){if(!b)throw new IllegalStateException(s);}
}
