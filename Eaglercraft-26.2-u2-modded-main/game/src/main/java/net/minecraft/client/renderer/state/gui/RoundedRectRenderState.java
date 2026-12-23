package net.minecraft.client.renderer.state.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/** A rounded rectangle submitted as one GUI element with several nonoverlapping quads. */
public record RoundedRectRenderState(Matrix3x2fc pose,int x,int y,int width,int height,int radius,int color,
    @Nullable ScreenRectangle scissorArea,@Nullable ScreenRectangle bounds) implements GuiElementRenderState {
    private static final int[][] INSETS=new int[9][];
    static {
        for (int r=1;r<INSETS.length;r++) {
            INSETS[r]=new int[r];
            for (int i=0;i<r;i++) INSETS[r][i]=r-(int)Math.round(Math.sqrt((double)r*r-(double)(r-i)*(r-i)));
        }
    }
    public static RoundedRectRenderState create(Matrix3x2fc pose,int x,int y,int w,int h,int radius,int color,
                                                 @Nullable ScreenRectangle scissor) {
        int r=Math.max(0,Math.min(Math.min(radius,8),Math.min(w,h)/2));
        ScreenRectangle bounds=new ScreenRectangle(x,y,w,h).transformMaxBounds(pose);
        if (scissor!=null) bounds=scissor.intersection(bounds);
        return new RoundedRectRenderState(pose,x,y,w,h,r,color,scissor,bounds);
    }
    @Override public RenderPipeline pipeline() { return RenderPipelines.GUI; }
    @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
    private void quad(VertexConsumer v,int left,int top,int right,int bottom) {
        if (left>=right || top>=bottom) return;
        v.addVertexWith2DPose(pose,right,bottom).setColor(color);
        v.addVertexWith2DPose(pose,right,top).setColor(color);
        v.addVertexWith2DPose(pose,left,top).setColor(color);
        v.addVertexWith2DPose(pose,left,bottom).setColor(color);
    }
    @Override public void buildVertices(VertexConsumer v) {
        if (radius==0) { quad(v,x,y,x+width,y+height); return; }
        quad(v,x,y+radius,x+width,y+height-radius);
        for (int i=0;i<radius;i++) {
            int inset=INSETS[radius][i];
            quad(v,x+inset,y+i,x+width-inset,y+i+1);
            quad(v,x+inset,y+height-i-1,x+width-inset,y+height-i);
        }
    }
}
