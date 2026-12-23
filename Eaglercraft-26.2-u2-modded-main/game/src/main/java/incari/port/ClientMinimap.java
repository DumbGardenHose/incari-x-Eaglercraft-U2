package incari.port;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.material.MapColor;

/** Small north-up map of already loaded local terrain. Updates are spread across frames. */
public final class ClientMinimap {
    private static final int SIZE=32;
    private static final int[] STEPS={1,2,4}, PIXELS={72,96,120};
    private static int zoom=1, size=1;
    private static boolean settingsLoaded;
    private static void loadSettings() {
        if (settingsLoaded) return;
        settingsLoaded=true;
        try {
            byte[] data=net.lax1dude.eaglercraft.v1_8.EagRuntime.getStorage("incari.port.minimap");
            if (data==null || data.length>16) return;
            String[] v=new String(data,java.nio.charset.StandardCharsets.UTF_8).split(",");
            int z=Integer.parseInt(v[0]),s=Integer.parseInt(v[1]);
            if (z>=0 && z<STEPS.length && s>=0 && s<PIXELS.length) { zoom=z; size=s; }
        } catch (RuntimeException ignored) {}
    }
    private static void saveSettings() {
        try {
            net.lax1dude.eaglercraft.v1_8.EagRuntime.setStorage("incari.port.minimap",
                (zoom+","+size).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (RuntimeException ignored) {}
    }
    public static int pixels() { loadSettings(); return PIXELS[size]; }
    public static int step() { loadSettings(); return STEPS[zoom]; }
    public static void nextZoom() { loadSettings(); zoom=(zoom+1)%STEPS.length; row=SIZE; dirty=true; nextRefresh=0; saveSettings(); }
    public static void nextSize() { loadSettings(); size=(size+1)%PIXELS.length; saveSettings(); }
    private static final Identifier ID=Identifier.fromNamespaceAndPath("incari","dynamic/minimap");
    private static DynamicTexture texture;
    private static ClientLevel level;
    private static int centerX,centerZ,row=SIZE;
    private static long nextSlice,nextRefresh;
    private static volatile boolean dirty=true;
    private static final LevelChunk[][] chunks=new LevelChunk[9][9];
    private static int chunkX0,chunkZ0;
    private static boolean pixelsChanged;
    private static final BlockPos.MutableBlockPos POS=new BlockPos.MutableBlockPos();
    private ClientMinimap() {}
    /** Called when local blocks or chunks change. Ignore changes outside the displayed area. */
    public static void changed(ClientLevel changedLevel,int x,int z,int radius) {
        if (level!=changedLevel) return;
        int extent=SIZE*step()/2;
        if (x+radius>=centerX-extent && x-radius<centerX+extent &&
            z+radius>=centerZ-extent && z-radius<centerZ+extent) dirty=true;
    }
    private static void prepareChunks() {
        chunkX0=Math.floorDiv(centerX-SIZE/2*step(),16);
        chunkZ0=Math.floorDiv(centerZ-SIZE/2*step(),16);
        int span=Math.floorDiv(centerX+(SIZE/2-1)*step(),16)-chunkX0+1;
        int depth=Math.floorDiv(centerZ+(SIZE/2-1)*step(),16)-chunkZ0+1;
        for (int z=0;z<depth;z++) for (int x=0;x<span;x++)
            chunks[z][x]=level.getChunkSource().getChunk(chunkX0+x,chunkZ0+z,ChunkStatus.FULL,false);
    }
    public static void draw(GuiGraphicsExtractor g,Minecraft mc,int x,int y) {
        if (mc.level==null || mc.player==null) return;
        if (texture==null) {
            texture=new DynamicTexture("Incari minimap",SIZE,SIZE,true);
            mc.getTextureManager().register(ID,texture);
            row=SIZE;
        }
        long now=System.currentTimeMillis();
        if (level!=mc.level) { level=mc.level; row=SIZE; nextSlice=nextRefresh=0; dirty=true; }
        int x0=Math.floorDiv(mc.player.getBlockX(),step())*step();
        int z0=Math.floorDiv(mc.player.getBlockZ(),step())*step();
        if (row==SIZE && (dirty || x0!=centerX || z0!=centerZ || now>=nextRefresh)) {
            centerX=x0; centerZ=z0; dirty=false;
            prepareChunks(); row=0; nextSlice=0; pixelsChanged=false;
        }
        if (row<SIZE && now>=nextSlice) {
            NativeImage pixels=texture.getPixels();
            int end=Math.min(SIZE,row+4);
            for (;row<end;row++) {
                int z=centerZ+(row-SIZE/2)*step();
                for (int col=0;col<SIZE;col++) {
                    int worldX=centerX+(col-SIZE/2)*step();
                    int color=0xFF202630;
                    LevelChunk chunk=chunks[Math.floorDiv(z,16)-chunkZ0][Math.floorDiv(worldX,16)-chunkX0];
                    if (chunk!=null) {
                        int top=chunk.getHeight(Heightmap.Types.WORLD_SURFACE,worldX&15,z&15);
                        if (top>=level.getMinY()) {
                            POS.set(worldX,top,z);
                            MapColor map=chunk.getBlockState(POS).getMapColor(level,POS);
                            int c=map.calculateARGBColor(MapColor.Brightness.NORMAL);
                            if (c!=0) color=c;
                        }
                    }
                    if (pixels.getPixel(col,row)!=color) { pixels.setPixel(col,row,color); pixelsChanged=true; }
                }
            }
            if (row==SIZE) { if (pixelsChanged) texture.upload(); nextRefresh=now+5000L; }
            else nextSlice=now+50L;
        }
        int pixels=pixels(),mid=pixels/2;
        g.fill(x-2,y-2,x+pixels+2,y+pixels+2,0xDD1B202B);
        g.blit(RenderPipelines.GUI_TEXTURED,ID,x,y,0,0,pixels,pixels,SIZE,SIZE,SIZE,SIZE);
        ClientWaypoints.drawMap(g,mc,x,y,centerX,centerZ,SIZE,step(),pixels);
        g.fill(x+mid-2,y+mid-2,x+mid+2,y+mid+2,ClientSettings.color());
        g.text(mc.font,"N",x+mid-4,y+2,0xFFFFFFFF,true);
    }
}
