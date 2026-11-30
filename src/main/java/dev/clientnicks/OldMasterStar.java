package dev.clientnicks;

import java.util.*;

/** Recreates the legacy five-star appearance without altering item data. */
public final class OldMasterStar {
    private static final IdentityHashMap<Object,Object> CACHE=new IdentityHashMap<>();
    private OldMasterStar() {}
    public static synchronized Object transform(Object name) {
        if(name==null||!VisualSettings.get("oldMasterStar"))return name;
        Object cached=CACHE.get(name);if(cached!=null)return cached;
        Object result=name;
        try {
            List<?> parts=(List<?>)Reflect.call(name,"getSiblings");
            int end=parts.size(), shiny=0;
            if(end>=1&&text(parts.get(end-1)).strip().equals("✦")){shiny=1;end--;}
            if(end<2)return name;
            Object master=parts.get(end-1),regular=parts.get(end-2);
            String marker=text(master).strip();
            int count="➊➋➌➍➎".indexOf(marker)+1;
            if(marker.length()!=1||count<1||count>5||!text(regular).strip().equals("✪✪✪✪✪"))return name;
            Class<?> mutable=Class.forName("net.minecraft.network.chat.MutableComponent");
            Class<?> contents=Class.forName("net.minecraft.network.chat.ComponentContents");
            Object root=mutable.getMethod("create",contents).invoke(null,Reflect.call(name,"getContents"));
            Reflect.call(root,"setStyle",Reflect.call(name,"getStyle"));
            @SuppressWarnings("unchecked") List<Object> output=(List<Object>)Reflect.call(root,"getSiblings");
            output.addAll(parts.subList(0,end-2));
            output.add(literal("✪".repeat(count),Reflect.call(master,"getStyle")));
            if(count<5)output.add(literal("✪".repeat(5-count),Reflect.call(regular,"getStyle")));
            if(shiny>0){output.add(literal(" ",null));output.addAll(parts.subList(end,parts.size()));}
            result=root;
        }catch(ReflectiveOperationException|RuntimeException e){return name;}
        if(CACHE.size()>=128)CACHE.clear();CACHE.put(name,result);return result;
    }
    private static String text(Object component)throws ReflectiveOperationException{return String.valueOf(Reflect.call(component,"getString"));}
    private static Object literal(String text,Object style)throws ReflectiveOperationException {
        Object c=Class.forName("net.minecraft.network.chat.Component").getMethod("literal",String.class).invoke(null,text);
        if(style!=null)Reflect.call(c,"setStyle",style);return c;
    }
}
