package incari.port;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Cached, textured model quads for a schematic preview. Coordinates are local to the mesh origin. */
public final class SchematicGhostMesh implements SubmitNodeCollector.CustomGeometryRenderer {
    private record Face(int x,int y,int z,BakedQuad quad,int rgb) {}
    private static final Direction[] DIRECTIONS=Direction.values();
    private static final int MAX_QUADS=32768;
    private final List<Face> faces;
    private final int ox,oy,oz;
    private final Vector3f position=new Vector3f(), normal=new Vector3f();
    private int alpha=100;

    private SchematicGhostMesh(List<Face> faces,int x,int y,int z) {
        this.faces=List.copyOf(faces); ox=x; oy=y; oz=z;
    }
    public static SchematicGhostMesh build(Minecraft mc,ClientLevel level,List<ClientSchematic.Ghost> ghosts,int ox,int oy,int oz) {
        BlockStateModelSet models=mc.getModelManager().getBlockStateModelSet();
        Map<BlockPos,BlockState> states=new HashMap<>();
        for (ClientSchematic.Ghost ghost:ghosts) states.put(ghost.pos(),ghost.wanted());
        List<Face> faces=new ArrayList<>();
        List<BlockStateModelPart> parts=new ArrayList<>();
        RandomSource random=RandomSource.create(0);
        BlockPos.MutableBlockPos neighbor=new BlockPos.MutableBlockPos();
        for (ClientSchematic.Ghost ghost:ghosts) {
            BlockPos pos=ghost.pos();
            BlockState state=ghost.wanted();
            // Block entities and fluids do not have a regular baked block model.
            boolean fallback=state.getRenderShape()!=RenderShape.MODEL;
            BlockState modelState=fallback?Blocks.GLASS.defaultBlockState():state;
            parts.clear();
            random.setSeed(modelState.getSeed(pos));
            models.get(modelState).collectParts(random,parts);
            for (BlockStateModelPart part:parts) {
                for (int d=0;d<=DIRECTIONS.length;d++) {
                    Direction direction=d==DIRECTIONS.length?null:DIRECTIONS[d];
                    for (BakedQuad quad:part.getQuads(direction)) {
                        if (faces.size()>=MAX_QUADS) return new SchematicGhostMesh(faces,ox,oy,oz);
                        Direction side=quad.direction();
                        if (quad.isFullBlockBoundaryFace()) {
                            neighbor.setWithOffset(pos,side);
                            BlockState adjacent=states.get(neighbor);
                            if (adjacent!=null && adjacent.isSolidRender()) continue;
                        }
                        int rgb=0xFFFFFF;
                        int tint=quad.materialInfo().tintIndex();
                        if (tint>=0 && !fallback) {
                            BlockTintSource source=mc.getBlockColors().getTintSource(state,tint);
                            if (source!=null) rgb=source.colorInWorld(state,level,pos)&0xFFFFFF;
                        }
                        if (ghost.wrong()) rgb=ARGB.multiply(0xFFFF7777,0xFF000000|rgb)&0xFFFFFF;
                        if (quad.materialInfo().shade()) {
                            float shade=switch(side) { case DOWN -> .55F; case UP -> 1F; case NORTH,SOUTH -> .8F; default -> .7F; };
                            rgb=ARGB.scaleRGB(rgb,shade)&0xFFFFFF;
                        }
                        faces.add(new Face(pos.getX()-ox,pos.getY()-oy,pos.getZ()-oz,quad,rgb));
                    }
                }
            }
        }
        return new SchematicGhostMesh(faces,ox,oy,oz);
    }
    public void submit(PoseStack pose,SubmitNodeCollector collector,Vec3 camera,int opacity) {
        if (faces.isEmpty()) return;
        alpha=Math.max(1,Math.min(255,opacity*255/100));
        pose.pushPose();
        pose.translate(ox-camera.x,oy-camera.y,oz-camera.z);
        collector.submitCustomGeometry(pose,RenderTypes.translucentMovingBlock(),this);
        pose.popPose();
    }
    @Override public void render(PoseStack.Pose pose,VertexConsumer buffer) {
        for (int index=faces.size()-1;index>=0;index--) {
            Face face=faces.get(index);
            BakedQuad quad=face.quad;
            pose.transformNormal(quad.direction().getUnitVec3f(),normal);
            int color=(alpha<<24)|face.rgb;
            for (int v=0;v<4;v++) {
                Vector3fc p=quad.position(v);
                pose.pose().transformPosition(p.x()+face.x,p.y()+face.y,p.z()+face.z,position);
                long uv=quad.packedUV(v);
                buffer.addVertex(position.x(),position.y(),position.z(),color,UVPair.unpackU(uv),UVPair.unpackV(uv),
                    OverlayTexture.NO_OVERLAY,LightCoordsUtil.FULL_BRIGHT,normal.x(),normal.y(),normal.z());
            }
        }
    }
}
