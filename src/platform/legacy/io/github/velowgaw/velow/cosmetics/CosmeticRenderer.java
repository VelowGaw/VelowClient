package io.github.velowgaw.velow.cosmetics;

import io.github.velowgaw.velow.ClientTools;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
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

    private static final class Layer extends FeatureRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
        Layer(FeatureRendererContext<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> context) { super(context); }
        @Override public void render(MatrixStack matrices,VertexConsumerProvider vertices,int light,AbstractClientPlayerEntity player,
                                     float limbAngle,float limbDistance,float tickDelta,float animationProgress,float headYaw,float headPitch) {
            var client=MinecraftClient.getInstance();
            if(player!=client.player || player.isInvisible() || player.isSpectator())return;
            if(client.getCameraEntity()==player && client.options.getPerspective().isFirstPerson())return;
            var wardrobe=ClientTools.OPTIONS.cosmetics();
            if(player.getEquippedStack(EquipmentSlot.HEAD).isEmpty())
                draw(wardrobe.selected(Slot.HEAD),getContextModel().head,matrices,vertices,light);
            // Chest equipment includes elytra and modded chest items; never cover or replace it.
            if(player.getEquippedStack(EquipmentSlot.CHEST).isEmpty()) {
                draw(wardrobe.selected(Slot.BACK),getContextModel().body,matrices,vertices,light);
                draw(wardrobe.selected(Slot.WINGS),getContextModel().body,matrices,vertices,light);
            }
        }
    }

    private static void draw(Item item,ModelPart anchor,MatrixStack matrices,VertexConsumerProvider vertices,int light) {
        if(item==null)return;
        Baked baked=MODELS.get(item.id());
        if(baked==null)return;
        matrices.push();
        try {
            anchor.rotate(matrices);
            baked.root.render(matrices,vertices.getBuffer(baked.layer),light,OverlayTexture.DEFAULT_UV);
        } finally { matrices.pop(); }
    }

    private static Map<String,Baked> bakeAll() {
        var result=new HashMap<String,Baked>();
        for(Item item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE)
            result.put(item.id(),new Baked(bake(item),RenderLayer.getEntityCutoutNoCull(Identifier.of("velowclient",item.texturePath()))));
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
    private record Baked(ModelPart root,RenderLayer layer) {}
}
