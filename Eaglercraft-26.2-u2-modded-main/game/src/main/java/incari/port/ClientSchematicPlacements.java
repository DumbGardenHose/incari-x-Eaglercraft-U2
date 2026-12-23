package incari.port;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.lax1dude.eaglercraft.v1_8.EagRuntime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Named, explicitly restored placements, scoped to file and dimension. */
final class ClientSchematicPlacements {
    static final int SLOTS=5;
    record Placement(String name,BlockPos origin,int turns,boolean mirrored) {}
    private ClientSchematicPlacements() {}
    static String fingerprint(byte[] bytes) {
        int a=0x811c9dc5,b=0x9747b28c;
        for (byte value:bytes) {
            a=(a^(value&255))*0x01000193;
            b=Integer.rotateLeft(b,5)^(value&255);
            b*=0x5bd1e995;
        }
        return Integer.toHexString(a)+"-"+Integer.toHexString(b)+"-"+bytes.length;
    }
    private static String key(String file,Level level) {
        return "incari.port.placement."+file+"."+level.dimension().identifier();
    }
    private static Placement parse(String name,String value,Level level) {
        try {
            String[] p=value.split(",");
            if (p.length!=5 || !(p[4].equals("true") || p[4].equals("false"))) return null;
            int x=Integer.parseInt(p[0]),y=Integer.parseInt(p[1]),z=Integer.parseInt(p[2]),t=Integer.parseInt(p[3]);
            if (x < -30000000 || x > 30000000 || z < -30000000 || z > 30000000 ||
                y<level.getMinY() || y>level.getMaxY() || t<0 || t>3) return null;
            return new Placement(clean(name),new BlockPos(x,y,z),t,Boolean.parseBoolean(p[4]));
        } catch (RuntimeException e) { return null; }
    }
    private static String clean(String name) {
        StringBuilder out=new StringBuilder();
        if (name!=null) for (int i=0;i<name.length() && out.length()<24;i++) {
            char c=name.charAt(i);
            if (Character.isLetterOrDigit(c) || c==' ' || c=='-' || c=='_') out.append(c);
        }
        String s=out.toString().trim();
        return s.isEmpty()?"Placement":s;
    }
    static List<Placement> read(String file,Level level) {
        List<Placement> slots=new ArrayList<>(java.util.Collections.nCopies(SLOTS,null));
        if (file==null || level==null) return slots;
        try {
            String key=key(file,level);
            byte[] data=EagRuntime.getStorage(key+".slots");
            if (data==null) {
                byte[] old=EagRuntime.getStorage(key);
                if (old!=null && old.length<=80) slots.set(0,parse("Placement 1",new String(old,StandardCharsets.UTF_8),level));
            } else if (data.length<=1024) {
                String[] lines=new String(data,StandardCharsets.UTF_8).split("\n",-1);
                for (int i=0;i<Math.min(SLOTS,lines.length);i++) {
                    String[] pair=lines[i].split("\\|",2);
                    if (pair.length==2) slots.set(i,parse(pair[0],pair[1],level));
                }
            }
        } catch (RuntimeException ignored) {}
        return slots;
    }
    static boolean update(String file,Level level,int slot,Placement value) {
        if (file==null || level==null || slot<0 || slot>=SLOTS) return false;
        try {
            List<Placement> slots=read(file,level); slots.set(slot,value);
            StringBuilder data=new StringBuilder();
            for (int i=0;i<SLOTS;i++) {
                if (i>0) data.append('\n');
                Placement p=slots.get(i);
                if (p!=null) {
                    BlockPos pos=p.origin();
                    data.append(clean(p.name())).append('|').append(pos.getX()).append(',').append(pos.getY())
                        .append(',').append(pos.getZ()).append(',').append(p.turns()).append(',').append(p.mirrored());
                }
            }
            EagRuntime.setStorage(key(file,level)+".slots",data.toString().getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (RuntimeException e) { return false; }
    }
}
