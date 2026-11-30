package dev.clientnicks;

import java.nio.file.*;
import java.io.*;
import java.util.*;

/** Noamm-style player-inventory pairs, extended to armor slots. */
public final class SlotBinding {
    private static final Map<Integer,Integer> PAIRS=new TreeMap<>();
    private static boolean loaded,capturing;
    private static int bindingKey=21; // Physical R (SDL scancode), same default as Noamm.
    private static Integer pending;
    private static Object owner;
    private static String notice="";
    private static long noticeUntil;
    private SlotBinding(){}
    private static Path path(){try{Class<?> loader=Class.forName("net.fabricmc.loader.api.FabricLoader");return ((Path)loader.getMethod("getConfigDir").invoke(loader.getMethod("getInstance").invoke(null))).resolve("hael9-slot-bindings.properties");}catch(ReflectiveOperationException e){return Path.of("config","hael9-slot-bindings.properties");}}
    private static synchronized void load(){
        if(loaded)return;loaded=true;Properties p=new Properties();
        if(Files.isRegularFile(path()))try(InputStream in=Files.newInputStream(path())){p.load(in);}catch(IOException e){status("Could not read slot bindings");}
        try{bindingKey=Integer.parseInt(p.getProperty("bindingKey","21"));}catch(NumberFormatException ignored){}
        if(bindingKey==0)bindingKey=21;
        for(String key:new TreeSet<>(p.stringPropertyNames()))if(key.startsWith("slot."))try{
            int a=Integer.parseInt(key.substring(5)),b=Integer.parseInt(p.getProperty(key));
            if(validIndex(a)&&validIndex(b)&&a!=b){
                if(!"2".equals(p.getProperty("formatVersion"))){
                    // Old pairs were saved sorted, without direction. Prefer the equipment/hotbar end as destination.
                    boolean aTarget=(a>=36&&a<=44)||(a>=5&&a<=8);
                    boolean bTarget=(b>=36&&b<=44)||(b>=5&&b<=8);
                    if(aTarget&&!bTarget){int swap=a;a=b;b=swap;}
                }
                if(!PAIRS.containsKey(b)&&!PAIRS.containsValue(a))PAIRS.put(a,b);
            }
        }catch(NumberFormatException ignored){}
    }
    private static synchronized void save(){
        Properties p=new Properties();p.setProperty("bindingKey",String.valueOf(bindingKey));p.setProperty("formatVersion","2");
        for(var e:PAIRS.entrySet())p.setProperty("slot."+e.getKey(),""+e.getValue());
        try{Path file=path();Files.createDirectories(file.getParent());Path tmp=file.resolveSibling(file.getFileName()+".tmp");try(OutputStream out=Files.newOutputStream(tmp)){p.store(out,"hael9 slot pairs: InventoryMenu indices 5-44");}try{Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}
        catch(IOException e){status("Could not save slot bindings");}
    }
    static boolean validIndex(int index){return index>=5&&index<=44;}
    public static String keyLabel(){load();return capturing?"Press a key...":bindingKey<0?"Mouse "+(-bindingKey):PeekKeyNames.label(bindingKey);}
    public static void beginCapture(){load();capturing=true;LbTickInput.cancel();}
    public static void cancelCapture(){capturing=false;}
    public static boolean captureKey(Object event){
        if(!capturing)return false;
        try{int logical=((Number)Reflect.call(event,"shortcutKey")).intValue();
            if(!UiTextInput.escape(logical)){int key=((Number)Reflect.call(event,"key")).intValue();if(key>0){bindingKey=key;save();}}
        }catch(ReflectiveOperationException e){status("Key could not be read");}
        capturing=false;return true;
    }
    public static boolean captureMouse(Object event){
        if(!capturing)return false;
        try{int button=((Number)Reflect.call(event,"button")).intValue();if(button>0){bindingKey=-button;save();}}
        catch(ReflectiveOperationException ignored){}capturing=false;return true;
    }
    private static boolean active(Object screen){return VisualSettings.get("slotBinding")&&Reflect.type(screen,"InventoryScreen");}
    private static boolean typing(Object screen){
        if(VisualSettings.get("inventorySearch")&&InventorySearch.focused())return true;
        try{return Boolean.TRUE.equals(Reflect.call(screen,"isInputCaptured"));}catch(ReflectiveOperationException e){return false;}
    }
    private static void attach(Object screen){if(owner!=screen){owner=screen;pending=null;}}
    private static Object hovered(Object screen)throws ReflectiveOperationException{return Reflect.field(screen,"hoveredSlot");}
    public static boolean key(Object screen,Object event){
        if(!active(screen)||typing(screen))return false;load();attach(screen);
        try{
            int logical=((Number)Reflect.call(event,"shortcutKey")).intValue();
            if(pending!=null&&UiTextInput.escape(logical)){pending=null;return true;}
            if(((Number)Reflect.call(event,"key")).intValue()!=bindingKey)return false;
            Object slot=hovered(screen);if(slot==null||!validIndex(Reflect.number(slot,"index")))return false;
            select(Reflect.number(slot,"index"));return true;
        }catch(ReflectiveOperationException e){status("Slot binding could not read this slot");return false;}
    }
    public static boolean mouse(Object screen,Object event){
        if(!active(screen)||typing(screen))return false;load();attach(screen);
        try{
            if(-((Number)Reflect.call(event,"button")).intValue()!=bindingKey)return false;
            Object slot=hovered(screen);if(slot==null||!validIndex(Reflect.number(slot,"index")))return false;
            select(Reflect.number(slot,"index"));return true;
        }catch(ReflectiveOperationException e){return false;}
    }
    private static int incoming(int destination){int count=0;for(int target:PAIRS.values())if(target==destination)count++;return count;}
    static synchronized void select(int index){
        load();if(!validIndex(index))return;
        if(pending!=null){
            int source=pending;pending=null;if(source==index)return;
            // An existing single pair can be reversed when its source is chosen as a new hub.
            Integer oldDestination=PAIRS.get(index);
            if(oldDestination!=null){
                if(incoming(oldDestination)!=1){status("Choose the shared destination, or unlink this source first");return;}
                PAIRS.remove(index);PAIRS.put(oldDestination,index);
            }
            if(PAIRS.containsKey(source)||PAIRS.containsValue(source)){status("Unlink the source slot first");return;}
            PAIRS.put(source,index);save();status("Slots linked");
        } else if(PAIRS.containsKey(index)){
            PAIRS.remove(index);save();status("Slot link removed");
        } else if(PAIRS.containsValue(index)){
            PAIRS.entrySet().removeIf(e->e.getValue()==index);save();status("Destination links removed");
        } else {pending=index;status("Hover the destination slot and press "+keyLabel());}
    }
    private static boolean empty(Object stack)throws ReflectiveOperationException{return Boolean.TRUE.equals(Reflect.call(stack,"isEmpty"));}
    private static boolean accepts(Object slot,Object stack)throws ReflectiveOperationException{
        return empty(stack)||(Boolean.TRUE.equals(Reflect.call(slot,"mayPlace",stack))&&((Number)Reflect.call(stack,"getCount")).intValue()<=((Number)Reflect.call(slot,"getMaxStackSize",stack)).intValue());
    }
    private static boolean usable(Object slot,Object player)throws ReflectiveOperationException{return Boolean.TRUE.equals(Reflect.call(slot,"isActive"))&&Boolean.TRUE.equals(Reflect.call(slot,"mayPickup",player));}
    private static Object slot(Object menu,int index)throws ReflectiveOperationException{return Reflect.call(menu,"getSlot",index);}
    /** Called only for vanilla QUICK_MOVE (Shift-click); all swaps use vanilla SWAP inputs. */
    public static boolean click(Object screen,Object clicked,int index,int button,Object input){
        if(!active(screen)||!"QUICK_MOVE".equals(String.valueOf(input))||clicked==null)return false;
        load();int sources=incoming(index);
        if(sources>1){status("Shared destination: Shift-click a source slot to swap");return true;}
        if(button!=0)return false;
        Integer partner=PAIRS.get(index);
        if(partner==null&&sources==1)for(var pair:PAIRS.entrySet())if(pair.getValue()==index){partner=pair.getKey();break;}
        if(partner==null)return false;
        try{
            Object mc=Reflect.client(),player=Reflect.field(mc,"player"),menu=Reflect.call(screen,"getMenu");
            if(player==null||Reflect.field(player,"containerMenu")!=menu)return true;
            if(!empty(Reflect.call(menu,"getCarried"))){status("Put down the cursor item before swapping");return true;}
            Object a=slot(menu,index),b=slot(menu,partner),stackA=Reflect.call(a,"getItem"),stackB=Reflect.call(b,"getItem");
            if(!usable(a,player)||!usable(b,player)||!accepts(a,stackB)||!accepts(b,stackA)){status("Those items cannot fit in the linked slots");return true;}
            if(empty(stackA)&&empty(stackB))return true;
            Object gameMode=Reflect.field(mc,"gameMode");int container=Reflect.number(menu,"containerId");
            Class<?> inputType=Class.forName("net.minecraft.world.inventory.ContainerInput");
            @SuppressWarnings({"unchecked","rawtypes"}) Object swap=Enum.valueOf((Class)inputType,"SWAP");
            if(index>=36&&index<=44)send(gameMode,container,partner,index-36,swap,player);
            else if(partner>=36&&partner<=44)send(gameMode,container,index,partner-36,swap,player);
            else {
                // Three vanilla hotbar swaps exchange arbitrary slots and restore the buffer.
                // Unlike PICKUP, this also swaps equal stackable items without merging them.
                int first=index,second=partner,buffer=-1;
                for(int hotbar=36;hotbar<=44;hotbar++){
                    Object h=slot(menu,hotbar);if(!usable(h,player))continue;Object held=Reflect.call(h,"getItem");
                    if(accepts(a,held)){buffer=hotbar-36;break;}
                    if(accepts(b,held)){first=partner;second=index;buffer=hotbar-36;break;}
                }
                if(buffer<0){status("No compatible hotbar slot is available for this swap");return true;}
                send(gameMode,container,first,buffer,swap,player);
                send(gameMode,container,second,buffer,swap,player);
                send(gameMode,container,first,buffer,swap,player);
            }
            pending=null;return true;
        }catch(ReflectiveOperationException e){status("Could not swap the linked slots");return true;}
    }
    private static void send(Object gameMode,int container,int slot,int hotbar,Object input,Object player)throws ReflectiveOperationException{Reflect.call(gameMode,"handleContainerInput",container,slot,hotbar,input,player);}
    public static void close(Object screen){if(owner==screen){owner=null;pending=null;notice="";}}
    private static void status(String text){notice=text;noticeUntil=System.nanoTime()+2_500_000_000L;}
    private static int[] center(Object screen,Object slot)throws ReflectiveOperationException{return new int[]{Reflect.number(screen,"leftPos")+Reflect.number(slot,"x")+8,Reflect.number(screen,"topPos")+Reflect.number(slot,"y")+8};}
    public static void draw(Object screen,Object graphics,int mouseX,int mouseY){
        if(!active(screen))return;load();attach(screen);
        try{
            Object menu=Reflect.call(screen,"getMenu"),hover=hovered(screen);int hovered=hover==null?-1:Reflect.number(hover,"index");
            int line=AddonOptions.color("slotLineColor",0xFFFFFFFF),border=AddonOptions.color("slotBorderColor",0xFFFFAFAF);
            if(AddonOptions.yes("slotShowBound"))for(var pair:PAIRS.entrySet()){
                int a=pair.getKey(),b=pair.getValue();
                if(AddonOptions.yes("slotHoverOnly")&&hovered!=a&&hovered!=b)continue;
                int[] p=center(screen,slot(menu,a)),q=center(screen,slot(menu,b));
                if(AddonOptions.yes("slotDrawLines"))line(graphics,p[0],p[1],q[0],q[1],line);
                if(AddonOptions.yes("slotDrawBorders")){border(graphics,p,border);border(graphics,q,border);}
            }
            if(pending!=null){int[] p=center(screen,slot(menu,pending));line(graphics,p[0],p[1],mouseX,mouseY,line);}
            if(System.nanoTime()<noticeUntil&&!notice.isEmpty())Reflect.call(graphics,"text",Reflect.field(Reflect.client(),"font"),notice,Reflect.number(screen,"leftPos"),Math.max(5,Reflect.number(screen,"topPos")-12),0xFFFFFFFF);
        }catch(ReflectiveOperationException ignored){}
    }
    private static void line(Object graphics,float x,float y,float x2,float y2,int color)throws ReflectiveOperationException{
        float dx=x2-x,dy=y2-y,length=(float)Math.sqrt(dx*dx+dy*dy);if(length==0)return;
        Object pose=Reflect.call(graphics,"pose");Reflect.call(pose,"pushMatrix");
        try{Reflect.call(pose,"translate",x,y);Reflect.call(pose,"rotate",(float)Math.atan2(dy,dx));Reflect.call(pose,"translate",0f,-0.5f);Reflect.call(pose,"scale",length,1f);Reflect.call(graphics,"fill",0,0,1,1,color);}finally{Reflect.call(pose,"popMatrix");}
    }
    private static void border(Object graphics,int[] p,int color)throws ReflectiveOperationException{
        int x=p[0]-8,y=p[1]-8;Reflect.call(graphics,"fill",x,y,x+16,y+1,color);Reflect.call(graphics,"fill",x,y+15,x+16,y+16,color);Reflect.call(graphics,"fill",x,y,x+1,y+16,color);Reflect.call(graphics,"fill",x+15,y,x+16,y+16,color);
    }
}
