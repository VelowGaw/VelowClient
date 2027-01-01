package io.github.velowgaw.velow.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry;
import io.github.velowgaw.velow.modules.CosmeticAnimation;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import io.github.velowgaw.velow.modules.CosmeticPlayers;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.HashMap;
import java.util.Map;

/** Native 26.3 layer and deferred model submission; local, additive and endpoint-free. */
public final class CosmeticRenderer {
    private static boolean installed;
    private CosmeticRenderer() {}

    public static void init() {
        if(installed)return;
        installed=true;
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type,renderer,helper,context)->{
            if(renderer instanceof AvatarRenderer player)
                helper.register(new Layer(player,()->new PlayerModel(context.bakeLayer(ModelLayers.PLAYER),false)));
        });
    }

    private static final class Layer extends RenderLayer<AvatarRenderState,PlayerModel> {
        private final Map<String,Baked> models;
        Layer(RenderLayerParent<AvatarRenderState,PlayerModel> parent,java.util.function.Supplier<PlayerModel> pose) {
            super(parent);
            models=bakeAll(pose);
        }
        @Override public void submit(PoseStack matrices,SubmitNodeCollector queue,int light,AvatarRenderState state,
                                     float limbAngle,float limbDistance) {
            var client=Minecraft.getInstance();
            var player=client.player;
            boolean preview=CosmeticPreviewState.matches(state.id);
            var target=preview?null:(client.level==null?null:client.level.getEntity(state.id));
            var targetId=target==null?null:target.getUUID();
            var localId=player==null?null:player.getUUID();
            if((!preview && (player==null || target==null)) || state.isInvisible || state.isSpectator)return;
            if(!preview && client.getCameraEntity()==target && client.options.getCameraType().isFirstPerson())return;
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            boolean reducedMotion=preview?CosmeticPreviewState.reducedMotion():CosmeticPlayers.reducedMotion(targetId,localId,wardrobe);
            if(state.headEquipment.isEmpty())
                draw(preview?CosmeticPreviewState.selected(Slot.HEAD):CosmeticPlayers.selected(targetId,localId,Slot.HEAD,wardrobe),state,matrices,queue,light,reducedMotion);
            // This also protects Vanilla elytra and modded chest equipment.
            if(state.chestEquipment.isEmpty()) {
                draw(preview?CosmeticPreviewState.selected(Slot.BACK):CosmeticPlayers.selected(targetId,localId,Slot.BACK,wardrobe),state,matrices,queue,light,reducedMotion);
                draw(preview?CosmeticPreviewState.selected(Slot.WINGS):CosmeticPlayers.selected(targetId,localId,Slot.WINGS,wardrobe),state,matrices,queue,light,reducedMotion);
            }
        }
        private void draw(Item item,AvatarRenderState state,PoseStack matrices,SubmitNodeCollector queue,int light,boolean reducedMotion) {
            if(item==null)return;
            Baked baked=models.get(item.id());
            // The chosen cached model snapshots the preference; queued execution uses only its render state.
            if(baked!=null)queue.order(0).submitModel(reducedMotion?baked.reduced:baked.animated,state,matrices,baked.layer,light,OverlayTexture.NO_OVERLAY,0);
        }
    }

    private static Map<String,Baked> bakeAll(java.util.function.Supplier<PlayerModel> pose) {
        var result=new HashMap<String,Baked>();
        for(Item item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE) {
            var animated=new CosmeticModel(item,bake(item),pose.get(),false);
            var reduced=CosmeticAnimation.profile(item.id())==CosmeticAnimation.Profile.STATIC?animated:new CosmeticModel(item,bake(item),pose.get(),true);
            result.put(item.id(),new Baked(animated,reduced,RenderTypes.armorCutoutNoCull(Identifier.fromNamespaceAndPath("velowclient",item.texturePath()))));
        }
        return Map.copyOf(result);
    }

    private static ModelPart bake(Item item) {
        var mesh=new MeshDefinition();
        var builders=new java.util.EnumMap<CosmeticGeometry.Part,CubeListBuilder>(CosmeticGeometry.Part.class);
        for(var part:CosmeticGeometry.Part.values())builders.put(part,CubeListBuilder.create());
        float movingY=CosmeticGeometry.movingY(item.id()),movingZ=CosmeticGeometry.movingZ(item.id());
        float tipY=CosmeticGeometry.movingTipY(item.id());
        for(var box:item.boxes()) {
            float y=box.y(),z=box.z();
            if(box.part()==CosmeticGeometry.Part.MOVING){y-=movingY;z-=movingZ;}
            if(box.part()==CosmeticGeometry.Part.MOVING_TIP){y-=movingY+tipY;z-=movingZ;}
            builders.get(box.part()).texOffs(box.textureU(),box.textureV()).addBox(box.x(),y,z,box.width(),box.height(),box.depth());
        }
        var root=mesh.getRoot();
        root.addOrReplaceChild("fixed",builders.get(CosmeticGeometry.Part.FIXED),PartPose.ZERO);
        var left=root.addOrReplaceChild("left_wing",builders.get(CosmeticGeometry.Part.LEFT_WING),PartPose.offsetAndRotation(2,2,3,0,-.22f,0));
        var right=root.addOrReplaceChild("right_wing",builders.get(CosmeticGeometry.Part.RIGHT_WING),PartPose.offsetAndRotation(-2,2,3,0,.22f,0));
        left.addOrReplaceChild("left_tip",builders.get(CosmeticGeometry.Part.LEFT_TIP),PartPose.offset(6,0,0));
        right.addOrReplaceChild("right_tip",builders.get(CosmeticGeometry.Part.RIGHT_TIP),PartPose.offset(-6,0,0));
        var moving=root.addOrReplaceChild("moving",builders.get(CosmeticGeometry.Part.MOVING),PartPose.offset(0,movingY,movingZ));
        moving.addOrReplaceChild("moving_tip",builders.get(CosmeticGeometry.Part.MOVING_TIP),PartPose.offset(0,tipY,0));
        return LayerDefinition.create(mesh,64,64).bakeRoot();
    }
    /** Cached references and scratch pose are used only while this model executes its draw. */
    private static final class Rig {
        final ModelPart root,left,right,leftTip,rightTip,moving,movingTip;
        final CosmeticAnimation.Pose pose=new CosmeticAnimation.Pose();
        final CosmeticAnimation.Profile profile;
        Rig(Item item,ModelPart root) {
            this.root=root;profile=CosmeticAnimation.profile(item.id());
            left=root.getChild("left_wing");right=root.getChild("right_wing");
            leftTip=left.getChild("left_tip");rightTip=right.getChild("right_tip");
            moving=root.getChild("moving");movingTip=moving.getChild("moving_tip");
        }
        void animate(double ageInTicks,float movement,boolean flying,boolean reducedMotion) {
            if(profile==CosmeticAnimation.Profile.STATIC)return;
            CosmeticAnimation.sample(profile,CosmeticAnimation.time(ageInTicks),movement,flying,reducedMotion,pose);
            root.y+=pose.rootY;root.xRot+=pose.rootPitch;root.yRot+=pose.rootYaw;root.zRot+=pose.rootRoll;
            left.xRot=right.xRot=pose.wingPitch;left.yRot=-pose.wingYaw;right.yRot=pose.wingYaw;
            left.zRot=-pose.wingRoll;right.zRot=pose.wingRoll;
            leftTip.xRot=rightTip.xRot=pose.tipPitch;leftTip.yRot=-pose.tipYaw;rightTip.yRot=pose.tipYaw;
            leftTip.zRot=-pose.tipRoll;rightTip.zRot=pose.tipRoll;
            moving.xRot=pose.movingPitch;moving.yRot=pose.movingYaw;moving.zRot=pose.movingRoll;moving.yScale=pose.movingScaleY;
            movingTip.xRot=pose.movingTipPitch;movingTip.zRot=pose.movingTipRoll;
        }
    }
    /** Apply the captured entity pose and clock only when the queued command executes. */
    private static final class CosmeticModel extends EntityModel<AvatarRenderState> {
        private final boolean head,reducedMotion;
        private final PlayerModel pose;
        private final Rig rig;
        CosmeticModel(Item item,ModelPart root,PlayerModel pose,boolean reducedMotion) {
            super(root);head=item.slot()==Slot.HEAD;this.pose=pose;this.reducedMotion=reducedMotion;rig=new Rig(item,root);
        }
        @Override public void setupAnim(AvatarRenderState state) {
            resetPose();pose.resetPose();pose.setupAnim(state);
            ModelPart source=head?pose.head:pose.body;
            ModelPart target=root();
            target.x=source.x;target.y=source.y;target.z=source.z;
            target.xRot=source.xRot;target.yRot=source.yRot;target.zRot=source.zRot;
            target.xScale=source.xScale;target.yScale=source.yScale;target.zScale=source.zScale;
            rig.animate(state.ageInTicks,state.walkAnimationSpeed,state.isFallFlying,reducedMotion);
        }
    }
    private record Baked(CosmeticModel animated,CosmeticModel reduced,RenderType layer) {}
}

