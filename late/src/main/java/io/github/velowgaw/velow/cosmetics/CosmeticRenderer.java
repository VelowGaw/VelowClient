package io.github.velowgaw.velow.cosmetics;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry;
import io.github.velowgaw.velow.modules.CosmeticAnimation;
import io.github.velowgaw.velow.modules.CosmeticPreviewState;
import io.github.velowgaw.velow.modules.CosmeticPlayers;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Local, additive player cosmetics. Vanilla owns all player, armor and cape rendering. */
public final class CosmeticRenderer {
    private static final Map<String,Baked> MODELS=bakeAll();
    private static boolean installed;
    private CosmeticRenderer() {}

    public static void init() {
        if(installed)return;
        installed=true;
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type,renderer,helper,context)->{
            if(renderer instanceof PlayerEntityRenderer player)helper.register(new Layer(player));
        });
    }

    private static final class Layer extends FeatureRenderer<PlayerEntityRenderState,PlayerEntityModel> {
        Layer(FeatureRendererContext<PlayerEntityRenderState,PlayerEntityModel> context) { super(context); }
        @Override public void render(MatrixStack matrices,OrderedRenderCommandQueue queue,int light,PlayerEntityRenderState state,
                                     float limbAngle,float limbDistance) {
            var client=MinecraftClient.getInstance();
            var player=client.player;
            boolean preview=CosmeticPreviewState.matches(state.id);
            var target=preview?null:(client.world==null?null:client.world.getEntityById(state.id));
            var targetId=target==null?null:target.getUuid();
            var localId=player==null?null:player.getUuid();
            if((!preview && (player==null || target==null)) || state.invisible || state.spectator)return;
            if(!preview && client.getCameraEntity()==target && client.options.getPerspective().isFirstPerson())return;
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            boolean reducedMotion=preview?CosmeticPreviewState.reducedMotion():CosmeticPlayers.reducedMotion(targetId,localId,wardrobe);
            if(state.equippedHeadStack.isEmpty())
                draw(preview?CosmeticPreviewState.selected(Slot.HEAD):CosmeticPlayers.selected(targetId,localId,Slot.HEAD,wardrobe),state,matrices,queue,light,reducedMotion);
            // Chest equipment includes elytra and modded chest items; never cover or replace it.
            if(state.equippedChestStack.isEmpty()) {
                draw(preview?CosmeticPreviewState.selected(Slot.BACK):CosmeticPlayers.selected(targetId,localId,Slot.BACK,wardrobe),state,matrices,queue,light,reducedMotion);
                draw(preview?CosmeticPreviewState.selected(Slot.WINGS):CosmeticPlayers.selected(targetId,localId,Slot.WINGS,wardrobe),state,matrices,queue,light,reducedMotion);
            }
        }
    }

    private static void draw(Item item,PlayerEntityRenderState state,MatrixStack matrices,OrderedRenderCommandQueue queue,int light,boolean reducedMotion) {
        if(item==null)return;
        Baked baked=MODELS.get(item.id());
        // Selecting a cached immutable mode here snapshots reduced motion before deferred execution.
        if(baked!=null)queue.getBatchingQueue(0).submitModel(reducedMotion?baked.reduced:baked.animated,state,matrices,baked.layer,light,OverlayTexture.DEFAULT_UV,0,null);
    }

    private static Map<String,Baked> bakeAll() {
        var result=new HashMap<String,Baked>();
        for(Item item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE) {
            var animated=new CosmeticModel(item,bake(item),false);
            var reduced=CosmeticAnimation.profile(item.id())==CosmeticAnimation.Profile.STATIC?animated:new CosmeticModel(item,bake(item),true);
            result.put(item.id(),new Baked(animated,reduced,RenderLayers.entityCutoutNoCull(Identifier.of("velowclient",item.texturePath()))));
        }
        return Map.copyOf(result);
    }

    private static ModelPart bake(Item item) {
        var data=new ModelData();
        var builders=new java.util.EnumMap<CosmeticGeometry.Part,ModelPartBuilder>(CosmeticGeometry.Part.class);
        for(var part:CosmeticGeometry.Part.values())builders.put(part,ModelPartBuilder.create());
        float movingY=CosmeticGeometry.movingY(item.id()),movingZ=CosmeticGeometry.movingZ(item.id());
        float tipY=CosmeticGeometry.movingTipY(item.id());
        for(var box:item.boxes()) {
            float y=box.y(),z=box.z();
            if(box.part()==CosmeticGeometry.Part.MOVING){y-=movingY;z-=movingZ;}
            if(box.part()==CosmeticGeometry.Part.MOVING_TIP){y-=movingY+tipY;z-=movingZ;}
            builders.get(box.part()).uv(box.textureU(),box.textureV()).cuboid(box.x(),y,z,box.width(),box.height(),box.depth());
        }
        var root=data.getRoot();
        root.addChild("fixed",builders.get(CosmeticGeometry.Part.FIXED),ModelTransform.NONE);
        var left=root.addChild("left_wing",builders.get(CosmeticGeometry.Part.LEFT_WING),ModelTransform.of(2,2,3,0,-.22f,0));
        var right=root.addChild("right_wing",builders.get(CosmeticGeometry.Part.RIGHT_WING),ModelTransform.of(-2,2,3,0,.22f,0));
        left.addChild("left_tip",builders.get(CosmeticGeometry.Part.LEFT_TIP),ModelTransform.of(6,0,0,0,0,0));
        right.addChild("right_tip",builders.get(CosmeticGeometry.Part.RIGHT_TIP),ModelTransform.of(-6,0,0,0,0,0));
        var moving=root.addChild("moving",builders.get(CosmeticGeometry.Part.MOVING),ModelTransform.of(0,movingY,movingZ,0,0,0));
        moving.addChild("moving_tip",builders.get(CosmeticGeometry.Part.MOVING_TIP),ModelTransform.of(0,tipY,0,0,0,0));
        return TexturedModelData.of(data,64,64).createModel();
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
            root.originY+=pose.rootY;root.pitch+=pose.rootPitch;root.yaw+=pose.rootYaw;root.roll+=pose.rootRoll;
            left.pitch=right.pitch=pose.wingPitch;left.yaw=-pose.wingYaw;right.yaw=pose.wingYaw;
            left.roll=-pose.wingRoll;right.roll=pose.wingRoll;
            leftTip.pitch=rightTip.pitch=pose.tipPitch;leftTip.yaw=-pose.tipYaw;rightTip.yaw=pose.tipYaw;
            leftTip.roll=-pose.tipRoll;rightTip.roll=pose.tipRoll;
            moving.pitch=pose.movingPitch;moving.yaw=pose.movingYaw;moving.roll=pose.movingRoll;moving.yScale=pose.movingScaleY;
            movingTip.pitch=pose.movingTipPitch;movingTip.roll=pose.movingTipRoll;
        }
    }
    /** Each queued model owns its pose scratch; no static player model or live UI reads at execution. */
    private static final class CosmeticModel extends EntityModel<PlayerEntityRenderState> {
        private final boolean head,reducedMotion;
        private final Rig rig;
        private final PlayerEntityModel pose=new PlayerEntityModel(TexturedModelData.of(
                PlayerEntityModel.getTexturedModelData(Dilation.NONE,false),64,64).createModel(),false);
        CosmeticModel(Item item,ModelPart root,boolean reducedMotion) {
            super(root);head=item.slot()==Slot.HEAD;this.reducedMotion=reducedMotion;rig=new Rig(item,root);
        }
        @Override public void setAngles(PlayerEntityRenderState state) {
            resetTransforms();pose.resetTransforms();pose.setAngles(state);
            ModelPart source=head?pose.head:pose.body;
            ModelPart target=getRootPart();
            target.originX=source.originX;target.originY=source.originY;target.originZ=source.originZ;
            target.pitch=source.pitch;target.yaw=source.yaw;target.roll=source.roll;
            target.xScale=source.xScale;target.yScale=source.yScale;target.zScale=source.zScale;
            rig.animate(state.age,state.limbSwingAmplitude,state.isGliding,reducedMotion);
        }
    }
    private record Baked(CosmeticModel animated,CosmeticModel reduced,RenderLayer layer) {}
}

