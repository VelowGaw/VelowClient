package io.github.velowgaw.velow.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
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
                helper.register(new Layer(player,new PlayerModel(context.bakeLayer(ModelLayers.PLAYER),false)));
        });
    }

    private static final class Layer extends RenderLayer<AvatarRenderState,PlayerModel> {
        private final Map<String,Baked> models;
        Layer(RenderLayerParent<AvatarRenderState,PlayerModel> parent,PlayerModel pose) {
            super(parent);
            models=bakeAll(pose);
        }
        @Override public void submit(PoseStack matrices,SubmitNodeCollector queue,int light,AvatarRenderState state,
                                     float limbAngle,float limbDistance) {
            var client=Minecraft.getInstance();
            var player=client.player;
            if(player==null || state.id!=player.getId() || player.isInvisible() || player.isSpectator())return;
            if(client.getCameraEntity()==player && client.options.getCameraType().isFirstPerson())return;
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            if(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
                draw(wardrobe.selected(Slot.HEAD),state,matrices,queue,light);
            // This also protects Vanilla elytra and modded chest equipment.
            if(player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
                draw(wardrobe.selected(Slot.BACK),state,matrices,queue,light);
                draw(wardrobe.selected(Slot.WINGS),state,matrices,queue,light);
            }
        }
        private void draw(Item item,AvatarRenderState state,PoseStack matrices,SubmitNodeCollector queue,int light) {
            if(item==null)return;
            Baked baked=models.get(item.id());
            if(baked!=null)queue.order(0).submitModel(baked.model,state,matrices,baked.layer,light,OverlayTexture.NO_OVERLAY,0);
        }
    }

    private static Map<String,Baked> bakeAll(PlayerModel pose) {
        var result=new HashMap<String,Baked>();
        for(Item item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE)
            result.put(item.id(),new Baked(new CosmeticModel(item,bake(item),pose),RenderTypes.entityCutoutNoCull(Identifier.fromNamespaceAndPath("velowclient",item.texturePath()))));
        return Map.copyOf(result);
    }

    private static ModelPart bake(Item item) {
        var mesh=new MeshDefinition();
        var fixed=CubeListBuilder.create();
        var left=CubeListBuilder.create();
        var right=CubeListBuilder.create();
        for(var box:item.boxes()) {
            var target=switch(box.part()) {
                case FIXED -> fixed;
                case LEFT_WING -> left;
                case RIGHT_WING -> right;
            };
            target.texOffs(box.textureU(),box.textureV()).addBox(box.x(),box.y(),box.z(),box.width(),box.height(),box.depth());
        }
        mesh.getRoot().addOrReplaceChild("fixed",fixed,PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("left_wing",left,PartPose.offsetAndRotation(2,2,3,0,-0.22f,0));
        mesh.getRoot().addOrReplaceChild("right_wing",right,PartPose.offsetAndRotation(-2,2,3,0,0.22f,0));
        return LayerDefinition.create(mesh,64,64).bakeRoot();
    }

    /** Rebuild only the pose when the queued model executes; baked geometry and material stay cached. */
    private static final class CosmeticModel extends EntityModel<AvatarRenderState> {
        private final boolean head;
        private final PlayerModel pose;
        CosmeticModel(Item item,ModelPart root,PlayerModel pose) {
            super(root);
            head=item.slot()==Slot.HEAD;
            this.pose=pose;
        }
        @Override public void setupAnim(AvatarRenderState state) {
            resetPose();
            pose.resetPose();
            pose.setupAnim(state);
            ModelPart source=head?pose.head:pose.body;
            ModelPart target=root();
            target.x=source.x;target.y=source.y;target.z=source.z;
            target.xRot=source.xRot;target.yRot=source.yRot;target.zRot=source.zRot;
            target.xScale=source.xScale;target.yScale=source.yScale;target.zScale=source.zScale;
        }
    }
    private record Baked(CosmeticModel model,RenderType layer) {}
}
