package dev.clientnicks;

import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Cached access also supports Minecraft's non-public slot implementations. */
final class Reflect {
    private record Key(String name,List<Class<?>> parameters) {}
    private static final ClassValue<Map<Key,Method>> METHODS=new ClassValue<>(){protected Map<Key,Method> computeValue(Class<?> c){return new ConcurrentHashMap<>();}};
    private static final ClassValue<Map<String,Field>> FIELDS=new ClassValue<>(){protected Map<String,Field> computeValue(Class<?> c){return new ConcurrentHashMap<>();}};
    private Reflect(){}
    static Object call(Object target,String name,Object...args)throws ReflectiveOperationException {
        Class<?>[] types=new Class<?>[args.length];for(int i=0;i<args.length;i++)types[i]=args[i]==null?Void.class:args[i].getClass();
        Key key=new Key(name,List.of(types));Method m=METHODS.get(target.getClass()).get(key);
        if(m==null){
            for(Method candidate:target.getClass().getMethods()) {
                if(!candidate.getName().equals(name)||candidate.getParameterCount()!=args.length)continue;
                Class<?>[] parameters=candidate.getParameterTypes();boolean fits=true;
                for(int i=0;i<args.length;i++)if(args[i]!=null&&!boxed(parameters[i]).isInstance(args[i])){fits=false;break;}
                if(fits){m=candidate;break;}
            }
            if(m==null)throw new NoSuchMethodException(target.getClass()+"."+name);
            m.setAccessible(true);METHODS.get(target.getClass()).put(key,m);
        }
        return m.invoke(target,args);
    }
    static Object field(Object target,String name)throws ReflectiveOperationException {
        Field f=FIELDS.get(target.getClass()).get(name);
        if(f==null){for(Class<?> c=target.getClass();c!=null;c=c.getSuperclass())try{f=c.getDeclaredField(name);break;}catch(NoSuchFieldException ignored){}
            if(f==null)throw new NoSuchFieldException(name);f.setAccessible(true);FIELDS.get(target.getClass()).put(name,f);}
        return f.get(target);
    }
    static int number(Object target,String name)throws ReflectiveOperationException{return ((Number)field(target,name)).intValue();}
    static Object client()throws ReflectiveOperationException{return Class.forName("net.minecraft.client.Minecraft").getMethod("getInstance").invoke(null);}
    static boolean type(Object target,String name){if(target==null)return false;for(Class<?> c=target.getClass();c!=null;c=c.getSuperclass())if(c.getSimpleName().equals(name))return true;return false;}
    private static Class<?> boxed(Class<?> t){if(!t.isPrimitive())return t;if(t==int.class)return Integer.class;if(t==double.class)return Double.class;if(t==float.class)return Float.class;if(t==boolean.class)return Boolean.class;if(t==long.class)return Long.class;return t;}
}
