package incari.port;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import incari.features.schematics.format.BlockSpec;
import incari.features.schematics.format.Schematic;
import incari.features.schematics.format.SchematicException;
import incari.features.schematics.format.SchematicFiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** Local translucent building guide. Only already-loaded blocks are compared. */
public final class ClientSchematic {
    record Ghost(BlockPos pos,BlockState wanted,boolean wrong,double distance) {}
    private static final int R=12, SIDE=R*2+1, VOLUME=SIDE*SIDE*SIDE, LIMIT=256;
    private static Schematic schematic;
    private static String fileKey;
    private static ClientLevel level;
    private static BlockPos origin;
    private static BlockState[] palette, transformed;
    private static final Rotation[] ROTATIONS=Rotation.values();
    private static final BlockPos.MutableBlockPos POS=new BlockPos.MutableBlockPos();
    private static long nextSlice;
    private static int materialCursor,materialUnavailable;
    private static boolean materialScanning,materialComplete;
    private static long materialRefresh;
    private static int turns;
    private static boolean mirrored,visible=true;
    private static int cursor=VOLUME,cx,cy,cz;
    private static long nextScan;
    private static final List<Ghost> pending=new ArrayList<>();
    private static List<Ghost> ghosts=List.of();
    private static SchematicGhostMesh mesh;
    private static net.minecraft.client.renderer.block.BlockStateModelSet meshModels;
    private ClientSchematic() {}
    public static boolean loaded() { return schematic!=null; }
    public static String name() { return loaded()?schematic.name():"None"; }
    public static boolean visible() { return visible; }
    public static void toggle() { visible=!visible; }
    public static void unload() { schematic=null; fileKey=null; ClientSchematicMaterials.clear(); palette=null; transformed=null; level=null; origin=null; invalidate(); }
    private static void invalidate() {
        materialCursor=materialUnavailable=0; materialScanning=materialComplete=false; materialRefresh=0;
        cursor=VOLUME; nextScan=0; pending.clear(); ghosts=List.of(); mesh=null; meshModels=null; }
    public static void load(String name,byte[] bytes,Minecraft mc) throws SchematicException {
        if (bytes==null || bytes.length>64*1024*1024) throw new SchematicException("File is too large");
        Schematic parsed=SchematicFiles.read(name,bytes);
        if (mc.level==null || mc.player==null) throw new SchematicException("Open a world first");
        BlockState[] states=new BlockState[parsed.palette().size()];
        for (int i=1;i<states.length;i++) {
            BlockSpec spec=SchematicPaletteUpgrade.upgrade(parsed.palette().get(i),parsed.dataVersion());
            if (spec.isNothing() || spec.isAir()) continue;
            Identifier id=Identifier.tryParse(spec.name());
            if (id==null) continue;
            Block block=BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            if (block==null) continue;
            BlockState state=block.defaultBlockState();
            for (Map.Entry<String,String> entry:spec.properties().entrySet()) {
                Property<?> property=block.getStateDefinition().getProperty(entry.getKey());
                if (property!=null) state=propertyValue(state,property,entry.getValue());
            }
            if (!state.isAir()) states[i]=state;
        }
        schematic=parsed; palette=states; fileKey=ClientSchematicPlacements.fingerprint(bytes);
        ClientSchematicMaterials.rebuild(parsed,states); level=mc.level; origin=mc.player.blockPosition();
        turns=0; mirrored=false; visible=true; transform(); invalidate();
    }
    private static <T extends Comparable<T>> BlockState propertyValue(BlockState s,Property<T> p,String value) {
        return p.getValue(value).map(v -> s.setValue(p,v)).orElse(s);
    }
    public static void here(Minecraft mc) {
        if (loaded() && mc.level==level && mc.player!=null) { origin=mc.player.blockPosition(); invalidate(); }
    }
    static List<ClientSchematicPlacements.Placement> placements() {
        return ClientSchematicPlacements.read(fileKey,level);
    }
    static boolean savePlacement(int slot,String name) {
        return loaded() && origin!=null && ClientSchematicPlacements.update(fileKey,level,slot,
            new ClientSchematicPlacements.Placement(name,origin,turns,mirrored));
    }
    static boolean deletePlacement(int slot) {
        return loaded() && ClientSchematicPlacements.update(fileKey,level,slot,null);
    }
    static boolean restorePlacement(int slot) {
        if (!loaded() || Minecraft.getInstance().level!=level || slot<0 || slot>=ClientSchematicPlacements.SLOTS) return false;
        ClientSchematicPlacements.Placement p=placements().get(slot);
        if (p==null) return false;
        origin=p.origin(); turns=p.turns(); mirrored=p.mirrored(); transform(); invalidate();
        return true;
    }
    private static void transform() {
        if (palette==null) return;
        transformed=new BlockState[palette.length];
        for (int i=0;i<palette.length;i++) {
            BlockState s=palette[i];
            if (s!=null) transformed[i]=(mirrored?s.mirror(Mirror.FRONT_BACK):s).rotate(ROTATIONS[turns]);
        }
    }
    public static int materialProgress() {
        return schematic==null?0:materialCursor;
    }
    public static int materialVolume() {
        return schematic==null?0:schematic.sizeX()*schematic.sizeY()*schematic.sizeZ();
    }
    public static int materialUnavailable() { return materialUnavailable; }
    public static boolean materialComplete() { return materialComplete; }
    /** Scan only loaded chunks, in bounded slices. Called while the materials screen is open. */
    public static void scanMaterials(Minecraft mc) {
        if (!loaded() || mc.level!=level || origin==null || transformed==null) return;
        long now=System.currentTimeMillis();
        if (materialComplete && now<materialRefresh) return;
        if (!materialScanning) {
            materialCursor=materialUnavailable=0; materialScanning=true; materialComplete=false;
            ClientSchematicMaterials.beginScan();
        }
        int total=materialVolume(), end=Math.min(total,materialCursor+2048);
        int width=schematic.sizeX(),depth=schematic.sizeZ();
        for (;materialCursor<end;materialCursor++) {
            int sx=materialCursor%width, sz=(materialCursor/width)%depth, sy=materialCursor/(width*depth);
            int index=schematic.at(sx,sy,sz);
            if (transformed[index]==null) continue;
            int mx=mirrored?-sx:sx,tx,tz;
            switch (turns) {
                case 1 -> { tx=-sz; tz=mx; }
                case 2 -> { tx=-mx; tz=-sz; }
                case 3 -> { tx=sz; tz=-mx; }
                default -> { tx=mx; tz=sz; }
            }
            int x=origin.getX()+tx,y=origin.getY()+sy,z=origin.getZ()+tz;
            if (x < -30000000 || x > 30000000 || z < -30000000 || z > 30000000 ||
                y<level.getMinY() || y>level.getMaxY()) { materialUnavailable++; continue; }
            var chunk=level.getChunkSource().getChunk(Math.floorDiv(x,16),Math.floorDiv(z,16),
                net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);
            if (chunk==null) { materialUnavailable++; continue; }
            POS.set(x,y,z);
            if (chunk.getBlockState(POS)==transformed[index]) ClientSchematicMaterials.matched(index);
        }
        if (materialCursor==total) {
            ClientSchematicMaterials.finishScan();
            materialScanning=false; materialComplete=true; materialRefresh=now+5000;
        }
    }
    public static void rotate() { turns=(turns+1)%4; transform(); invalidate(); }
    public static void mirror() { mirrored=!mirrored; transform(); invalidate(); }
    private static void scan(Minecraft mc) {
        if (cursor==VOLUME) {
            long now=System.currentTimeMillis();
            if (now<nextScan) return;
            cx=mc.player.getBlockX(); cy=mc.player.getBlockY(); cz=mc.player.getBlockZ();
            cursor=0; pending.clear();
        }
        long now=System.currentTimeMillis();
        if (now<nextSlice) return;
        nextSlice=now+16L;
        int end=Math.min(VOLUME,cursor+768);
        for (;cursor<end;cursor++) {
            int dx=cursor%SIDE-R, dz=(cursor/SIDE)%SIDE-R, dy=cursor/(SIDE*SIDE)-R;
            if (dx*dx+dy*dy+dz*dz>R*R) continue;
            int wx=cx+dx, wy=cy+dy, wz=cz+dz;
            if (wy<level.getMinY() || wy>level.getMaxY() || level.getChunkSource().getChunk(Math.floorDiv(wx,16),Math.floorDiv(wz,16),net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false)==null) continue;
            int tx=wx-origin.getX(), tz=wz-origin.getZ(), sy=wy-origin.getY();
            int sx,sz;
            switch (turns) {
                case 1 -> { sx=tz; sz=-tx; }
                case 2 -> { sx=-tx; sz=-tz; }
                case 3 -> { sx=-tz; sz=tx; }
                default -> { sx=tx; sz=tz; }
            }
            if (mirrored) sx=-sx;
            if (sx<0 || sy<0 || sz<0 || sx>=schematic.sizeX() || sy>=schematic.sizeY() || sz>=schematic.sizeZ()) continue;
            BlockState wanted=transformed[schematic.at(sx,sy,sz)];
            if (wanted==null) continue;
            POS.set(wx,wy,wz);
            BlockState actual=level.getBlockState(POS);
            if (actual!=wanted && pending.size()<4096) pending.add(new Ghost(POS.immutable(),wanted,!actual.isAir(),dx*dx+dy*dy+dz*dz));
        }
        if (cursor==VOLUME) {
            pending.sort(Comparator.comparingDouble(Ghost::distance));
            List<Ghost> updated=List.copyOf(pending.subList(0,Math.min(LIMIT,pending.size())));
            if (!updated.equals(ghosts)) { ghosts=updated; mesh=null; }
            nextScan=System.currentTimeMillis()+1500L;
        }
    }
    public static void submit(PoseStack pose,SubmitNodeCollector collector,Vec3 camera) {
        if (!loaded()) return;
        Minecraft mc=Minecraft.getInstance();
        if (mc.level!=level) { unload(); return; }
        if (!visible || mc.player==null) return;
        scan(mc);
        net.minecraft.client.renderer.block.BlockStateModelSet models=mc.getModelManager().getBlockStateModelSet();
        if (mesh==null || meshModels!=models) {
            mesh=SchematicGhostMesh.build(mc,level,ghosts,cx,cy,cz);
            meshModels=models;
        }
        mesh.submit(pose,collector,camera,ClientGhostSettings.opacity());
        {
            for (Ghost ghost:ghosts) {
                if (!ghost.wrong() && !ClientGhostSettings.outlines()) continue;
                BlockPos p=ghost.pos;
                pose.pushPose();
                pose.translate(p.getX()-camera.x,p.getY()-camera.y,p.getZ()-camera.z);
                collector.submitShapeOutline(pose,Shapes.block(),RenderTypes.lines(),ghost.wrong?0xCCFF5555:0xAA68B5FF,1.5F,true);
                pose.popPose();
            }
        }
    }
}
