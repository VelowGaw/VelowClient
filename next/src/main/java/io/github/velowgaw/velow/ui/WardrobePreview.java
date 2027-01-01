package io.github.velowgaw.velow.ui;

import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.Map;

/** Vanilla GUI entity submission works with no client world and no network-created mannequin. */
final class WardrobePreview {
    private static final Identifier STEVE=Identifier.fromNamespaceAndPath("minecraft","textures/entity/player/wide/steve.png");
    private static final ClientAsset.Texture BODY=new ClientAsset.ResourceTexture(STEVE,STEVE);
    private final int actorId=CosmeticPreviewState.newActorId();
    private String capeId;
    private PlayerSkin skin=PlayerSkin.insecure(BODY,null,null,PlayerModelType.WIDE);
    int actorId(){return actorId;}
    void render(GuiGraphicsExtractor g,int x,int y,int width,int height,float yaw,Map<Slot,String> choices,boolean reduced,float age){
        CosmeticPreviewState.register(actorId,choices,reduced,age);
        var cape=CosmeticCatalog.find(Slot.CAPE,choices.get(Slot.CAPE));
        String selected=cape==null?null:cape.id();
        if(!java.util.Objects.equals(capeId,selected)){
            var texture=cape==null?null:Identifier.fromNamespaceAndPath("velowclient",cape.texturePath());
            skin=PlayerSkin.insecure(BODY,texture==null?null:new ClientAsset.ResourceTexture(texture,texture),null,PlayerModelType.WIDE);
            capeId=selected;
        }
        var state=new AvatarRenderState();
        state.entityType=EntityType.PLAYER;state.id=actorId;state.ageInTicks=age;state.lightCoords=0xf000f0;
        state.boundingBoxWidth=.6f;state.boundingBoxHeight=1.8f;state.eyeHeight=1.62f;
        state.scale=1;state.ageScale=1;state.pose=Pose.STANDING;state.attackArm=HumanoidArm.RIGHT;
        state.bodyRot=180-yaw;state.yRot=0;state.xRot=0;
        state.showHat=true;state.showJacket=true;state.showLeftSleeve=true;state.showRightSleeve=true;
        state.showLeftPants=true;state.showRightPants=true;state.showCape=cape!=null;state.skin=skin;
        float scale=Math.min(width/2.8f,height/2.1f);
        g.entity(state,scale,new Vector3f(0,.9f,0),new Quaternionf().rotationZ((float)Math.PI),new Quaternionf(),x,y,x+width,y+height);
    }
    void close(){CosmeticPreviewState.clear(actorId);}
}
