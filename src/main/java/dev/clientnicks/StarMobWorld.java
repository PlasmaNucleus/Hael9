package dev.clientnicks;

import java.awt.Color;
import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Pattern;

/** Standalone detection following Noamm's label/body offsets and NPC profile rules. */
public final class StarMobWorld {
    private static final boolean OPTIMIZED=true;
    private static final int STAR=1,FEL=2,BAT=4,MINI=8;
    private static final double RANGE_SQ=64*64;
    private static final Set<String> MINIBOSSES=Set.of("Shadow Assassin","Lost Adventurer","Diamond Guy","King Midas","Angry Archaeologist");
    private static final Set<Float> BAT_HEALTH=Set.of(100f,200f,400f,800f);
    private static final Pattern FORMATTING=Pattern.compile("(?i)§[0-9a-fk-or]");
    private static Object world;
    private static long lastTick=Long.MIN_VALUE;
    private static List<Tracked> cached=List.of();
    private static final Map<Integer,Tracked> known=new HashMap<>();
    private static boolean warned;
    private record Tracked(Object entity,int flags) {}
    private StarMobWorld() {}

    private record MethodKey(String name,List<Class<?>> parameters) {}
    private static final ClassValue<java.util.concurrent.ConcurrentMap<MethodKey,Method>> METHODS=new ClassValue<>() {
        protected java.util.concurrent.ConcurrentMap<MethodKey,Method> computeValue(Class<?> type){return new java.util.concurrent.ConcurrentHashMap<>();}
    };
    private static final ClassValue<java.util.concurrent.ConcurrentMap<String,java.lang.reflect.Field>> FIELDS=new ClassValue<>() {
        protected java.util.concurrent.ConcurrentMap<String,java.lang.reflect.Field> computeValue(Class<?> type){return new java.util.concurrent.ConcurrentHashMap<>();}
    };
    private static final ClassValue<Set<String>> TYPES=new ClassValue<>() {
        protected Set<String> computeValue(Class<?> type){Set<String> names=new HashSet<>();for(Class<?> c=type;c!=null;c=c.getSuperclass())names.add(c.getSimpleName());return Set.copyOf(names);}
    };
    private static Method method(Class<?> type,String name,Class<?>...parameters)throws ReflectiveOperationException {
        MethodKey key=new MethodKey(name,List.of(parameters));Method found=METHODS.get(type).get(key);
        if(found==null){found=type.getMethod(name,parameters);METHODS.get(type).put(key,found);}return found;
    }
    private static java.lang.reflect.Field member(Class<?> type,String name)throws ReflectiveOperationException {
        var found=FIELDS.get(type).get(name);if(found==null){found=type.getField(name);FIELDS.get(type).put(name,found);}return found;
    }
    private static Object call(Object obj,String name)throws ReflectiveOperationException {return method(obj.getClass(),name).invoke(obj);}

    private static Object client()throws ReflectiveOperationException{return method(Class.forName("net.minecraft.client.Minecraft"),"getInstance").invoke(null);}
    private static Object field(Object obj,String name)throws ReflectiveOperationException{return member(obj.getClass(),name).get(obj);}
    private static boolean type(Object obj,String simple){return TYPES.get(obj.getClass()).contains(simple);}
    private static int id(Object obj)throws ReflectiveOperationException{return ((Number)call(obj,"getId")).intValue();}
    private static String label(Object entity) {
        try {Object text=call(entity,"getCustomName");if(text==null)text=call(entity,"getName");return text==null?"":FORMATTING.matcher(String.valueOf(call(text,"getString"))).replaceAll("");}
        catch(ReflectiveOperationException e){return "";}
    }
    private static String profile(Object entity) {
        try {return String.valueOf(call(call(entity,"getGameProfile"),"name"));}catch(ReflectiveOperationException ignored){}
        try {
            Object connection=call(client(),"getConnection");
            Object info=method(connection.getClass(),"getPlayerInfo",UUID.class).invoke(connection,call(entity,"getUUID"));
            return info==null?"":String.valueOf(call(call(info,"getProfile"),"name"));
        }catch(ReflectiveOperationException ignored){return "";}
    }
    private static boolean alive(Object entity) {
        try {return type(entity,"LivingEntity")&&!type(entity,"ArmorStand")&&!type(entity,"WitherBoss")
            &&!Boolean.TRUE.equals(call(entity,"isRemoved"))&&Boolean.TRUE.equals(call(entity,"isAlive"))
            &&((Number)call(entity,"getHealth")).floatValue()>0&&((Number)field(entity,"deathTime")).intValue()==0;}
        catch(ReflectiveOperationException e){return false;}
    }
    private static boolean valid(Object entity,Object player) {
        if(entity==null||entity==player||!alive(entity))return false;
        if(type(entity,"Player")) {
            try {return !Boolean.TRUE.equals(call(entity,"isInvisible"))&&(((UUID)call(entity,"getUUID")).version()==2||MINIBOSSES.contains(profile(entity)));}
            catch(ReflectiveOperationException e){return false;}
        }
        return true;
    }
    private static double position(Object entity,String axis)throws ReflectiveOperationException{return ((Number)call(entity,"get"+axis)).doubleValue();}
    private static double distanceSq(Object a,Object b)throws ReflectiveOperationException {
        double x=position(a,"X")-position(b,"X"),y=position(a,"Y")-position(b,"Y"),z=position(a,"Z")-position(b,"Z");return x*x+y*y+z*z;
    }
    private static boolean starred(Object stand,String name) {
        if(name.matches(".*[✯✰✪⭐★✦✧].*"))return true;
        // Some servers send the gold star as a styled fallback question mark.
        try {
            Object text=call(stand,"getCustomName");
            if(text!=null)for(Object sibling:(Iterable<?>)call(text,"getSiblings")) {
                Object color=call(call(sibling,"getStyle"),"getColor");
                if(color!=null&&((Number)call(color,"getValue")).intValue()==0xFFAA00&&"?".equals(call(sibling,"getString")))return true;
            }
        }catch(ReflectiveOperationException ignored){}
        return false;
    }
    private static boolean minibossName(String name){for(String n:MINIBOSSES)if(name.contains(n))return true;return false;}
    private static int labelFlags(Object entity,String name) {
        int flags=starred(entity,name)?STAR:0;
        if(name.matches("(?i).*\\bFel\\b.*"))flags|=FEL;
        if(minibossName(name))flags|=MINI;
        return flags;
    }
    private static Object underlying(Object stand,Map<Integer,Object> entities,List<Object> bodies,Object player,String name)throws ReflectiveOperationException {
        int offset=name.toUpperCase(Locale.ROOT).contains("WITHERMANCER")?3:1;
        Object expected=entities.get(id(stand)-offset);
        if(valid(expected,player)&&distanceSq(stand,expected)<16)return expected;
        Object query=call(stand,"getBoundingBox");
        query=method(query.getClass(),"move",double.class,double.class,double.class).invoke(query,0d,-1d,0d);
        Object best=null;double bestDistance=Double.POSITIVE_INFINITY;
        for(Object entity:bodies) {
            if(!valid(entity,player))continue;
            Object box=call(entity,"getBoundingBox");
            if(!Boolean.TRUE.equals(method(query.getClass(),"intersects",query.getClass()).invoke(query,box)))continue;
            double d=distanceSq(stand,entity);if(d<bestDistance){bestDistance=d;best=entity;}
        }
        return best;
    }
    private static final class OptionalLocation {
        static final Class<?> TYPE=find();
        private static Class<?> find(){try{return Class.forName("com.github.noamm9.utils.location.LocationUtils");}catch(ClassNotFoundException e){return null;}}
    }
    private static boolean dungeon() {
        try {
            Class<?> location=OptionalLocation.TYPE;
            if(location==null)return SkyblockContext.isDungeon();
            return member(location,"inDungeon").getBoolean(null)&&!member(location,"inBoss").getBoolean(null);
        }catch(ReflectiveOperationException e){return SkyblockContext.isDungeon();}
    }
    public static synchronized void resetIfWorldChanged(Object level) {
        if(level!=world){world=level;known.clear();cached=List.of();lastTick=Long.MIN_VALUE;}
    }
    private static synchronized List<Tracked> collect(Object level,Object player)throws ReflectiveOperationException {
        resetIfWorldChanged(level);
        long tick=((Number)call(level,"getGameTime")).longValue();
        if(tick==lastTick)return cached;
        lastTick=tick;
        Map<Integer,Object> entities=new HashMap<>();List<Object> bodies=new ArrayList<>(),stands=new ArrayList<>();
        for(Object entity:(Iterable<?>)call(level,"entitiesForRendering")) {
            if(entity==player||distanceSq(entity,player)>RANGE_SQ)continue;
            entities.put(id(entity),entity);
            if(type(entity,"ArmorStand"))stands.add(entity);else if(valid(entity,player))bodies.add(entity);
        }
        known.entrySet().removeIf(e->entities.get(e.getKey())!=e.getValue().entity()||!valid(e.getValue().entity(),player));
        for(Object entity:bodies) {
            int flags=labelFlags(entity,label(entity));
            if(type(entity,"Player")&&MINIBOSSES.contains(profile(entity)))flags|=MINI;
            if(type(entity,"Bat")&&BAT_HEALTH.contains(((Number)call(entity,"getMaxHealth")).floatValue()))flags|=BAT;
            mark(entity,flags);
        }
        for(Object stand:stands) {
            String name=label(stand);int flags=labelFlags(stand,name);if(flags==0)continue;
            Object body=underlying(stand,entities,bodies,player,name);
            if(body!=null) {if(type(body,"Enderman"))flags|=FEL;mark(body,flags);}
        }
        cached=List.copyOf(known.values());return cached;
    }
    private static void mark(Object entity,int flags)throws ReflectiveOperationException {
        if(flags==0)return;int id=id(entity);Tracked prior=known.get(id);
        known.put(id,new Tracked(entity,flags|(prior!=null&&prior.entity()==entity?prior.flags():0)));
    }
    private static boolean enabled(Tracked mob) {
        int f=mob.flags();
        // Dedicated toggles win even if a miniboss/Fel also carries a star.
        if((f&MINI)!=0)return AddonOptions.yes("starMiniboss");
        if((f&FEL)!=0)return AddonOptions.yes("starFel");
        if((f&BAT)!=0)return AddonOptions.yes("starBat");
        return (f&STAR)!=0&&AddonOptions.yes("starStarred");
    }
    public static void onEntityPacket(Object packet) {
        if(packet!=null&&packet.getClass().getSimpleName().equals("ClientboundSetEntityDataPacket"))lastTick=Long.MIN_VALUE;
    }
    private static double opacity(){double value=AddonOptions.decimal("starOpacity",0.25);return Double.isFinite(value)?Math.max(0,Math.min(1,value)):0.25;}
    private static boolean visible(Object camera,Object box) {
        if(!OPTIMIZED)return true;
        try {
            Object frustum=field(camera,"cullFrustum");
            return frustum==null||Boolean.TRUE.equals(method(frustum.getClass(),"isVisible",box.getClass()).invoke(frustum,box));
        }catch(ReflectiveOperationException e){return true;}
    }
    public static void render(Object context) {
        if(context==null||NoammRoomBridge.nativeRenderAvailable())return;
        renderBoxes(context,false);
    }
    public static void renderNoamm(Object event) {
        if(event==null)return;
        try {renderBoxes(call(call(event,"getEvent"),"getCtx"),true);}catch(ReflectiveOperationException e){warn(e);}
    }
    private static void renderBoxes(Object context,boolean noamm) {
        if(!VisualSettings.get("starMobHighlight")||opacity()==0||!dungeon())return;
        try {
            Object mc=client(),level=field(mc,"level"),player=field(mc,"player");
            if(level==null||player==null){resetIfWorldChanged(null);return;}
            Object camera=noamm?call(context,"getCamera"):field(call(context,"levelState"),"cameraRenderState");
            int rgb=StarMobRules.color(),alpha=(int)Math.round(opacity()*255);
            float[] rgba={(rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,(float)opacity()};
            Class<?> boxType=Class.forName("net.minecraft.world.phys.AABB");
            Object renderer=null;Method draw;
            if(noamm) {
                Class<?> type=Class.forName("com.github.noamm9.utils.render.world.Render3D");renderer=type.getField("INSTANCE").get(null);
                draw=method(type,"renderBoxBounds",Class.forName("com.github.noamm9.utils.render.world.RenderContext"),boxType,Color.class,Color.class,boolean.class,boolean.class,boolean.class,Number.class);
            } else draw=method(Class.forName("dev.clientnicks.StandaloneBoxes"),"drawFilledBox",Class.forName("net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext"),boxType,float[].class,boolean.class);
            Color color=new Color(rgb>>16&255,rgb>>8&255,rgb&255,alpha);
            for(Tracked mob:collect(level,player)) {
                if(!enabled(mob)||!valid(mob.entity(),player))continue;
                Object box=call(mob.entity(),"getBoundingBox");box=method(boxType,"inflate",double.class).invoke(box,0.04d);
                if(!visible(camera,box))continue;
                if(noamm)draw.invoke(renderer,context,box,color,color,false,true,false,1.5d);
                else draw.invoke(null,context,box,rgba,true);
            }
        }catch(ReflectiveOperationException e){warn(e);}
    }
    private static void warn(Exception e){if(!warned){warned=true;System.err.println("[hael9] Star Mob Highlight: "+e);}}
}
