package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.cosmetics.CosmeticRenderer;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import java.util.Map;

/** Cached vanilla mannequin; works before a world or player exists and never edits a live entity. */
final class WardrobePreview {
    private final int actorId=CosmeticPreviewState.newActorId();
    private ModelPart root;
    private PlayerEntityModel<?> model;
    int actorId(){return actorId;}
    void render(DrawContext g,int x,int y,int width,int height,float yaw,Map<Slot,String> choices,boolean reduced,float age){
        CosmeticPreviewState.register(actorId,choices,reduced,age);
        if(model==null){
            root=TexturedModelData.of(PlayerEntityModel.getTexturedModelData(Dilation.NONE,false),64,64).createModel();
            model=new PlayerEntityModel<>(root,false);
            root.getChild("cloak").visible=false;root.getChild("ear").visible=false;
        }
        float scale=Math.min(width/2.8f,height/2.1f);
        var matrices=g.getMatrices();
        g.draw();g.enableScissor(x,y,x+width,y+height);DiffuseLighting.disableGuiDepthLighting();
        matrices.push();
        try{
            matrices.translate(x+width/2f,y+height/2f-scale*.65f,150);
            matrices.scale(scale,scale,-scale);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
            var vertices=MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
            root.render(matrices,vertices.getBuffer(RenderLayer.getEntityCutoutNoCull(DefaultSkinHelper.getTexture())),0xf000f0,OverlayTexture.DEFAULT_UV);
            var cape=CosmeticCatalog.find(Slot.CAPE,choices.get(Slot.CAPE));
            if(cape!=null){
                matrices.push();
                try{
                    matrices.translate(0,0,.125);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(6));
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180));
                    root.getChild("cloak").visible=true;
                    model.renderCape(matrices,vertices.getBuffer(RenderLayer.getEntitySolid(Identifier.of("velowclient",cape.texturePath()))),0xf000f0,OverlayTexture.DEFAULT_UV);
                }finally{root.getChild("cloak").visible=false;matrices.pop();}
            }
            CosmeticRenderer.drawPreview(model,matrices,vertices,0xf000f0,age,
                    CosmeticCatalog.find(Slot.HEAD,choices.get(Slot.HEAD)),
                    CosmeticCatalog.find(Slot.BACK,choices.get(Slot.BACK)),
                    CosmeticCatalog.find(Slot.WINGS,choices.get(Slot.WINGS)),reduced);
            vertices.draw();
        }finally{
            matrices.pop();DiffuseLighting.enableGuiDepthLighting();g.disableScissor();
        }
    }
    void close(){CosmeticPreviewState.clear(actorId);}
}
