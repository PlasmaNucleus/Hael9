package dev.clientnicks;

import java.util.Locale;

/** Completion notifications are transitions in the current room, never entry snapshots. */
public final class RoomNotice {
    private static volatile String message="";
    private static volatile int ticks;
    private static long expiresAt;
    private static String roomToken="", lastStatus="";
    private RoomNotice() {}
    private static String normalize(String state) {
        if(state==null)return "";
        String s=state.toUpperCase(Locale.ROOT);
        return s.equals("WHITE")?"CLEARED":s;
    }
    public static synchronized void enter(String room,String state) {
        roomToken=room==null?"":room;lastStatus=normalize(state);clearMessage();
    }
    public static synchronized void reset() {roomToken="";lastStatus="";clearMessage();}
    private static void clearMessage(){message="";ticks=0;expiresAt=0;}
    public static void onChat(String text) {
        // Chat, tab and action-bar snapshots do not prove a transition in this room.
    }
    public static synchronized void onRoomStatus(String room,String status,String secrets) {
        if(room==null||status==null)return;
        if(!room.equals(roomToken)||lastStatus.isEmpty()){enter(room,status);return;}
        transition(room,lastStatus,status,1);
    }
    public static synchronized void transition(String room,String oldState,String newState,int secrets) {
        String old=normalize(oldState), next=normalize(newState);
        if(!room.equals(roomToken)){enter(room,next);return;}
        String observed=lastStatus;lastStatus=next;
        if(!VisualSettings.get("roomAlerts")||next.equals(observed)||next.equals(old))return;
        // Discovery of an existing checkmark must not be treated as completion.
        if(!(old.equals("DISCOVERED")||old.equals("CLEARED")))return;
        if(next.equals("CLEARED")&&AddonOptions.yes("alertClear"))show("Cleared");
        else if(next.equals("GREEN")) {
            if(secrets>0&&AddonOptions.yes("alertGreen"))show("Secrets Done");
            else if(secrets==0&&AddonOptions.yes("alertClear"))show("Cleared");
        }
    }
    private static void show(String text){message=text;ticks=AddonOptions.num("alertDuration",10,1,1200);expiresAt=System.nanoTime()+ticks*50_000_000L;}
    public static synchronized void tick(){if(!VisualSettings.get("roomAlerts"))clearMessage();else if(ticks>0)ticks--;}
    public static String message(){return VisualSettings.get("roomAlerts")&&ticks>0&&System.nanoTime()<expiresAt?message:"";}
    public static boolean polychromatic(){return true;}
    public static int remaining(){return message().isEmpty()?0:ticks;}
}
