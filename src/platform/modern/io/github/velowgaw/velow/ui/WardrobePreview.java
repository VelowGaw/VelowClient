package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.mixin.PlayerPreviewAccess;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.EntityPose;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import java.util.Map;
import java.util.UUID;

/** Detached GUI state uses the actual registered player renderer and all its cosmetic features. */
final class WardrobePreview {
    private final int actorId=CosmeticPreviewState.newActorId();
    private static final SkinTextures SKIN=DefaultSkinHelper.getSkinTextures(new UUID(0,0));
    int actorId(){return actorId;}
    private PlayerEntityRenderState state(Map<Slot,String> choices,float age){
        var state=new PlayerEntityRenderState();
        state.id=actorId;state.age=age;state.width=.6f;state.height=1.8f;state.standingEyeHeight=1.62f;
        state.baseScale=1;state.ageScale=1;state.limbAmplitudeInverse=1;state.pose=EntityPose.STANDING;
        state.mainArm=Arm.RIGHT;state.preferredArm=Arm.RIGHT;state.activeHand=Hand.MAIN_HAND;
        state.rightArmPose=BipedEntityModel.ArmPose.EMPTY;state.leftArmPose=BipedEntityModel.ArmPose.EMPTY;
        state.equippedHeadStack=ItemStack.EMPTY;state.equippedChestStack=ItemStack.EMPTY;
        state.equippedLegsStack=ItemStack.EMPTY;state.equippedFeetStack=ItemStack.EMPTY;
        state.hatVisible=true;state.jacketVisible=true;state.leftSleeveVisible=true;state.rightSleeveVisible=true;
        state.leftPantsLegVisible=true;state.rightPantsLegVisible=true;state.capeVisible=true;
        var cape=CosmeticCatalog.find(Slot.CAPE,choices.get(Slot.CAPE));
        state.skinTextures=cape==null?SKIN:new SkinTextures(SKIN.texture(),SKIN.textureUrl(),
                Identifier.of("velowclient",cape.texturePath()),SKIN.elytraTexture(),SKIN.model(),SKIN.secure());
        return state;
    }
    void render(DrawContext g,int x,int y,int width,int height,float yaw,Map<Slot,String> choices,boolean reduced,float age){
        CosmeticPreviewState.register(actorId,choices,reduced,age);
        var state=state(choices,age);state.bodyYaw=yaw;
        var client=MinecraftClient.getInstance();
        var renderer=(PlayerEntityRenderer)((PlayerPreviewAccess)client.getEntityRenderDispatcher()).velow$playerRenderers().get(state.skinTextures.model());
        if(renderer==null)throw new IllegalStateException("Minecraft player renderer is unavailable");
        float scale=Math.min(width/2.8f,height/2.1f);
        var matrices=g.getMatrices();
        g.draw();g.enableScissor(x,y,x+width,y+height);DiffuseLighting.disableGuiDepthLighting();
        matrices.push();
        try{
            matrices.translate(x+width/2f,y+height/2f+scale*.88f,150);matrices.scale(scale,-scale,scale);
            var vertices=client.getBufferBuilders().getEntityVertexConsumers();
            renderer.render(state,matrices,vertices,0xf000f0);vertices.draw();
        }finally{
            matrices.pop();DiffuseLighting.enableGuiDepthLighting();g.disableScissor();
        }
    }
    void close(){CosmeticPreviewState.clear(actorId);}
}
