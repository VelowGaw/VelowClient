package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.Map;
import java.util.UUID;

/** A new detached state per frame keeps the deferred GUI queue independent of later UI choices. */
final class WardrobePreview {
    private final int actorId=CosmeticPreviewState.newActorId();
    private static final SkinTextures SKIN=DefaultSkinHelper.getSkinTextures(new UUID(0,0));
    int actorId(){return actorId;}
    void render(DrawContext g,int x,int y,int width,int height,float yaw,Map<Slot,String> choices,boolean reduced,float age){
        CosmeticPreviewState.register(actorId,choices,reduced,age);
        var state=new PlayerEntityRenderState();
        state.entityType=EntityType.PLAYER;state.id=actorId;state.age=age;state.light=0xf000f0;
        state.bodyYaw=180-yaw;state.width=.6f;state.height=1.8f;state.standingEyeHeight=1.62f;
        state.baseScale=1;state.ageScale=1;state.limbAmplitudeInverse=1;state.pose=EntityPose.STANDING;
        state.mainArm=Arm.RIGHT;state.preferredArm=Arm.RIGHT;state.activeHand=Hand.MAIN_HAND;
        state.rightArmPose=BipedEntityModel.ArmPose.EMPTY;state.leftArmPose=BipedEntityModel.ArmPose.EMPTY;
        state.equippedHeadStack=ItemStack.EMPTY;state.equippedChestStack=ItemStack.EMPTY;
        state.equippedLegsStack=ItemStack.EMPTY;state.equippedFeetStack=ItemStack.EMPTY;
        state.hatVisible=true;state.jacketVisible=true;state.leftSleeveVisible=true;state.rightSleeveVisible=true;
        state.leftPantsLegVisible=true;state.rightPantsLegVisible=true;state.capeVisible=true;
        var cape=CosmeticCatalog.find(Slot.CAPE,choices.get(Slot.CAPE));
        var texture=cape==null?null:Identifier.of("velowclient",cape.texturePath());
        state.skinTextures=cape==null?SKIN:new SkinTextures(SKIN.body(),new AssetInfo.TextureAssetInfo(texture,texture),SKIN.elytra(),SKIN.model(),SKIN.secure());
        float scale=Math.min(width/2.8f,height/2.1f);
        var rotation=new Quaternionf().rotationZ((float)Math.PI);
        g.addEntity(state,scale,new Vector3f(0,.9f,0),rotation,new Quaternionf(),x,y,x+width,y+height);
    }
    void close(){CosmeticPreviewState.clear(actorId);}
}
