package io.github.velowgaw.velow.cosmetics;

import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Item;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import io.github.velowgaw.velow.modules.CosmeticGeometry;
import io.github.velowgaw.velow.modules.CosmeticMesh;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/** Cached quad meshes use ordinary model traversal, including deferred model submissions. */
final class CosmeticMeshPart {
    private static final Map<String,List<Section>> MESHES=meshes();
    private CosmeticMeshPart() {}

    static ModelPart bake(Item item) {
        var parts=new EnumMap<CosmeticGeometry.Part,List<ModelPart.Cuboid>>(CosmeticGeometry.Part.class);
        for(var part:CosmeticGeometry.Part.values())parts.put(part,new ArrayList<>());
        for(var section:MESHES.getOrDefault(item.id(),List.of()))
            parts.get(section.part).add(new MeshCuboid(section));
        var leftTip=part(parts.get(CosmeticGeometry.Part.LEFT_TIP),Map.of(),ModelTransform.of(6,0,0,0,0,0));
        var rightTip=part(parts.get(CosmeticGeometry.Part.RIGHT_TIP),Map.of(),ModelTransform.of(-6,0,0,0,0,0));
        var left=part(parts.get(CosmeticGeometry.Part.LEFT_WING),Map.of("left_tip",leftTip),ModelTransform.of(2,2,3,0,-.22f,0));
        var right=part(parts.get(CosmeticGeometry.Part.RIGHT_WING),Map.of("right_tip",rightTip),ModelTransform.of(-2,2,3,0,.22f,0));
        var movingTip=part(parts.get(CosmeticGeometry.Part.MOVING_TIP),Map.of(),ModelTransform.of(0,CosmeticGeometry.movingTipY(item.id()),0,0,0,0));
        var moving=part(parts.get(CosmeticGeometry.Part.MOVING),Map.of("moving_tip",movingTip),
                ModelTransform.of(0,CosmeticGeometry.movingY(item.id()),CosmeticGeometry.movingZ(item.id()),0,0,0));
        var fixed=part(parts.get(CosmeticGeometry.Part.FIXED),Map.of(),ModelTransform.NONE);
        return part(List.of(),Map.of("fixed",fixed,"left_wing",left,"right_wing",right,"moving",moving),ModelTransform.NONE);
    }

    private static ModelPart part(List<ModelPart.Cuboid> cubes,Map<String,ModelPart> children,ModelTransform transform) {
        var part=new ModelPart(List.copyOf(cubes),children);
        part.setDefaultTransform(transform);
        part.setTransform(transform);
        return part;
    }

    /** Bounds remain available to vanilla GUI/extents visitors; only drawing emits the actual mesh. */
    private static final class MeshCuboid extends ModelPart.Cuboid {
        private final float[] mesh;
        private final Vector3f normal=new Vector3f();
        MeshCuboid(Section section) { this(section.mesh,section.bounds); }
        private MeshCuboid(float[] mesh,Bounds bounds) {
            super(0,0,bounds.x,bounds.y,bounds.z,bounds.width,bounds.height,bounds.depth,
                    0,0,0,false,256,256,EnumSet.allOf(Direction.class));
            this.mesh=mesh;
        }
        @Override public void renderCuboid(MatrixStack.Entry entry,VertexConsumer consumer,int light,int overlay,float red,float green,float blue,float alpha) {
            var position=entry.getPositionMatrix();
            for(int index=0;index<mesh.length;index+=8) {
                float x=mesh[index],y=mesh[index+1],z=mesh[index+2];
                float px=position.m00()*x+position.m10()*y+position.m20()*z+position.m30();
                float py=position.m01()*x+position.m11()*y+position.m21()*z+position.m31();
                float pz=position.m02()*x+position.m12()*y+position.m22()*z+position.m32();
                entry.getNormalMatrix().transform(mesh[index+5],mesh[index+6],mesh[index+7],normal).normalize();
                consumer.vertex(px,py,pz,red,green,blue,alpha,mesh[index+3],mesh[index+4],overlay,light,normal.x,normal.y,normal.z);
            }
        }
    }

    /** Full/reduced models share immutable coordinates; only their pose and normal scratch differ. */
    private static Map<String,List<Section>> meshes() {
        var result=new HashMap<String,List<Section>>();
        for(var item:CosmeticCatalog.all())if(item.slot()!=Slot.CAPE) {
            var sections=new ArrayList<Section>();
            for(var surface:CosmeticMesh.parts(item.id()))if(!surface.vertices().isEmpty())
                sections.add(new Section(surface.part(),flatten(surface),bounds(surface)));
            result.put(item.id(),List.copyOf(sections));
        }
        return Map.copyOf(result);
    }
    private static float[] flatten(CosmeticMesh.Surface surface) {
        var vertices=surface.vertices();
        var result=new float[vertices.size()*8];
        for(int index=0;index<vertices.size();index++) {
            var vertex=vertices.get(index);int offset=index*8;
            result[offset]=vertex.x()/16;result[offset+1]=vertex.y()/16;result[offset+2]=vertex.z()/16;
            result[offset+3]=vertex.u();result[offset+4]=vertex.v();
            result[offset+5]=vertex.nx();result[offset+6]=vertex.ny();result[offset+7]=vertex.nz();
        }
        return result;
    }
    private static Bounds bounds(CosmeticMesh.Surface surface) {
        float x=Float.POSITIVE_INFINITY,y=x,z=x,maxX=Float.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
        for(var vertex:surface.vertices()) {
            x=Math.min(x,vertex.x());y=Math.min(y,vertex.y());z=Math.min(z,vertex.z());
            maxX=Math.max(maxX,vertex.x());maxY=Math.max(maxY,vertex.y());maxZ=Math.max(maxZ,vertex.z());
        }
        return new Bounds(x,y,z,maxX-x,maxY-y,maxZ-z);
    }
    private record Section(CosmeticGeometry.Part part,float[] mesh,Bounds bounds) {}
    private record Bounds(float x,float y,float z,float width,float height,float depth) {}
}
