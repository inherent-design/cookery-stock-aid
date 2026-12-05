package design.inherent.cookery_stock_aid.nativetest;

import com.pockyl.diegesis.api.client.StationView;
import com.pockyl.diegesis.api.client.book.BookSource;
import com.pockyl.diegesis.api.client.book.PageCanvas;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Runs the original drawer over a recording canvas using the actual loaded recipe publication. */
final class NativeDetailChecks {
    static void check(StationView view, Object source, Map<String,Object> report) throws Exception {
        BookSource book = (BookSource)source;
        Field page = field(source,"detailPage"), pages = field(source,"detailPages");
        int savedPage=page.getInt(source), savedPages=pages.getInt(source), shortageCount=0, nutritionCount=0, vesselCount=0;
        List<Map<String,Object>> examples = new ArrayList<>();
        try {
            for (var recipe : book.pages(view)) {
                page.setInt(source,0);
                int at=0;
                do {
                    List<Map<String,Object>> drawn = new ArrayList<>();
                    PageCanvas canvas=(PageCanvas)Proxy.newProxyInstance(PageCanvas.class.getClassLoader(),new Class<?>[]{PageCanvas.class},(proxy,method,args)->{
                        return switch(method.getName()) {
                            case "width" -> 112f;
                            case "height" -> 150f;
                            case "left" -> 0f;
                            case "middle" -> 56f;
                            case "time" -> 0f;
                            case "live", "leftPage", "hovered" -> false;
                            case "ink" -> 0xFF202020;
                            case "item", "tooltip" -> null;
                            case "text", "wrapped" -> {
                                Component text=(Component)args[0];
                                float x=((Number)args[1]).floatValue(), y=((Number)args[2]).floatValue();
                                float scale=((Number)args[method.getName().equals("text")?3:4]).floatValue();
                                float height=Minecraft.getInstance().font.lineHeight*scale;
                                if(method.getName().equals("wrapped")) height*=Math.min(((Number)args[5]).intValue(),Minecraft.getInstance().font.split(text,Math.max(1,(int)(((Number)args[3]).floatValue()/scale))).size());
                                drawn.add(Map.of("text",text.getString(),"x",x,"y",y,"height",height,"color",text.getStyle().getColor()==null?0:text.getStyle().getColor().getValue()));
                                yield method.getName().equals("text")?Minecraft.getInstance().font.width(text)*scale:height;
                            }
                            default -> throw new IllegalStateException("Unexpected canvas call "+method.getName());
                        };
                    });
                    book.drawer(recipe).draw(canvas,recipe);
                    for(int i=0;i<drawn.size();i++) {
                        var row=drawn.get(i);String text=(String)row.get("text");
                        require(!text.contains(" · available")&&!text.contains(" · needed")&&!text.contains(" · need "),"Removed availability suffix: "+text);
                        if(text.matches("\\d+ missing")) {
                            require((Integer)row.get("color")==0xFF5555,"Shortage is red and textual");
                            require(i>0&&((String)drawn.get(i-1).get("text")).contains("×"),"Shortage follows ingredient name/quantity");
                            require(((Number)row.get("y")).floatValue()>=((Number)drawn.get(i-1).get("y")).floatValue()+((Number)drawn.get(i-1).get("height")).floatValue(),"Shortage has its own line");shortageCount++;
                        }
                        if(text.startsWith("Hunger +")) {require(text.contains(" · Saturation +"),"Both food values shown");nutritionCount++;}
                        if(text.equals("Vessel:")) {
                            require(i+1<drawn.size(),"Vessel value follows label");
                            var value=drawn.get(i+1);require(((Number)value.get("y")).floatValue()>((Number)row.get("y")).floatValue(),"Vessel value on next line");
                            for(int before=0;before<i;before++) {
                                var content=drawn.get(before);
                                require(((Number)content.get("y")).floatValue()+((Number)content.get("height")).floatValue()<=((Number)row.get("y")).floatValue(),"Ingredient/detail content clears footer");
                            }
                            vesselCount++;
                        }
                    }
                    if(examples.size()<3)examples.add(Map.of("recipe",recipe.key().toString(),"page",at,"drawn",drawn));
                    at++;page.setInt(source,at);
                } while(at<pages.getInt(source));
            }
        } finally {page.setInt(source,savedPage);pages.setInt(source,savedPages);}
        require(shortageCount>0&&nutritionCount>0&&vesselCount>0,"Loaded recipes cover shortages, nutrition and vessel rows");
        report.put("detailProjection",Map.of("canvas", "112x150 recording canvas; not a graphics/pixel assertion", "shortages",shortageCount,"nutritionRows",nutritionCount,"vessels",vesselCount,"examples",examples));
    }
    private static Field field(Object o,String name)throws Exception{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f;}
    private static void require(boolean okay,String message){if(!okay)throw new IllegalStateException(message);}
    private NativeDetailChecks(){}
}
