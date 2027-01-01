package io.github.velowgaw.velow.cosmetics;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry;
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
    private static final PlayerEntityModel POSE=new PlayerEntityModel(TexturedModelData.of(PlayerEntityModel.getTexturedModelData(Dilation.NONE,false),64,64).createModel(),false);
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
            if(player==null || state.id!=player.getId() || state.invisible || state.spectator)return;
            if(client.getCameraEntity()==player && client.options.getPerspective().isFirstPerson())return;
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            if(state.equippedHeadStack.isEmpty())
                draw(wardrobe.selected(Slot.HEAD),state,matrices,queue,light);
            // Chest equipment includes elytra and modded chest items; never cover or replace it.
            if(state.equippedChestStack.isEmpty()) {
                draw(wardrobe.selected(Slot.BACK),state,matrices,queue,light);
                draw(wardrobe.selected(Slot.WINGS),state,matrices,queue,light);
            }
        }
    }

    private static void draw(Item item,PlayerEntityRenderState state,MatrixStack matrices,OrderedRenderCommandQueue queue,int light) {
        if(item==null)return;
        Baked baked=MODELS.get(item.id());
        if(baked!=null)queue.getBatchingQueue(0).submitModel(baked.model,state,matrices,baked.layer,light,OverlayTexture.DEFAULT_UV,0,null);
    }

    private static Map<String,Baked> bakeAll() {
        var result=new HashMap<String,Baked>();
        for(Item item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE)
            result.put(item.id(),new Baked(new CosmeticModel(item,bake(item)),RenderLayers.entityCutoutNoCull(Identifier.of("velowclient",item.texturePath()))));
        return Map.copyOf(result);
    }

    private static ModelPart bake(Item item) {
        var data=new ModelData();
        var fixed=ModelPartBuilder.create();
        var left=ModelPartBuilder.create();
        var right=ModelPartBuilder.create();
        for(var box:item.boxes()) {
            var target=switch(box.part()) {
                case FIXED -> fixed;
                case LEFT_WING -> left;
                case RIGHT_WING -> right;
            };
            target.uv(box.textureU(),box.textureV()).cuboid(box.x(),box.y(),box.z(),box.width(),box.height(),box.depth());
        }
        data.getRoot().addChild("fixed",fixed,ModelTransform.NONE);
        data.getRoot().addChild("left_wing",left,ModelTransform.of(2,2,3,0,-0.22f,0));
        data.getRoot().addChild("right_wing",right,ModelTransform.of(-2,2,3,0,0.22f,0));
        return TexturedModelData.of(data,64,64).createModel();
    }
    /** Pose at command execution time; parent renderer models may still hold another player's pose at submission. */
    private static final class CosmeticModel extends EntityModel<PlayerEntityRenderState> {
        private final boolean head;
        CosmeticModel(Item item,ModelPart root) { super(root); head=item.slot()==Slot.HEAD; }
        @Override public void setAngles(PlayerEntityRenderState state) {
            resetTransforms();
            POSE.resetTransforms();
            POSE.setAngles(state);
            ModelPart source=head?POSE.head:POSE.body;
            ModelPart target=getRootPart();
            target.originX=source.originX;target.originY=source.originY;target.originZ=source.originZ;
            target.pitch=source.pitch;target.yaw=source.yaw;target.roll=source.roll;
            target.xScale=source.xScale;target.yScale=source.yScale;target.zScale=source.zScale;
        }
    }
    private record Baked(CosmeticModel model,RenderLayer layer) {}
}
