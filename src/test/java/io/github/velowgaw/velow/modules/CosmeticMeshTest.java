package io.github.velowgaw.velow.modules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Box;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Part;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Shape;
import io.github.velowgaw.velow.modules.CosmeticMesh.Vertex;

class CosmeticMeshTest {
    private static String point(Vertex v) { return key(v.x(),v.y(),v.z()); }
    private static String key(float... values) {
        var result=new StringBuilder();for(float value:values)result.append(Math.round(value*10000)).append('/');return result.toString();
    }
    private static double volume(Vertex a,Vertex b,Vertex c) {
        return ((double)a.x()*(b.y()*c.z()-b.z()*c.y())+(double)a.y()*(b.z()*c.x()-b.x()*c.z())
                +(double)a.z()*(b.x()*c.y()-b.y()*c.x()))/6;
    }
    private static void checkSolid(List<Vertex> vertices,String id) {
        assertFalse(vertices.isEmpty(),id);assertEquals(0,vertices.size()%4,id);
        Map<String,Integer> edges=new HashMap<>();double signedVolume=0;
        for(int i=0;i<vertices.size();i+=4) {
            var polygon=new ArrayList<Vertex>();
            for(int j=0;j<4;j++) {
                Vertex v=vertices.get(i+j);
                assertTrue(Float.isFinite(v.x())&&Float.isFinite(v.y())&&Float.isFinite(v.z()),id);
                assertEquals(1,v.nx()*v.nx()+v.ny()*v.ny()+v.nz()*v.nz(),.00001,id);
                assertTrue(v.u()>=0&&v.u()<=1&&v.v()>=0&&v.v()<=1,id);
                if(polygon.isEmpty()||!point(v).equals(point(polygon.get(polygon.size()-1))))polygon.add(v);
            }
            if(polygon.size()>1&&point(polygon.get(0)).equals(point(polygon.get(polygon.size()-1))))polygon.remove(polygon.size()-1);
            assertTrue(polygon.size()>=3,id+" collapsed face");
            for(int j=0;j<polygon.size();j++) {
                String a=point(polygon.get(j)),b=point(polygon.get((j+1)%polygon.size()));
                String edge=a.compareTo(b)<0?a+":"+b:b+":"+a;edges.merge(edge,1,Integer::sum);
            }
            for(int j=1;j<polygon.size()-1;j++)signedVolume+=volume(polygon.get(0),polygon.get(j),polygon.get(j+1));
        }
        assertTrue(signedVolume>0,id+" outward winding/positive enclosed volume");
        for(var edge:edges.entrySet())assertEquals(2,edge.getValue().intValue(),id+" open or nonmanifold edge "+edge.getKey());
    }
    @Test void everyPrimitiveIsClosedOutwardWoundBoundedAndHasUnitNormals() {
        for(Shape shape:Shape.values()) {
            var box=new Box(1,2,3,8,10,6,0,0,Part.FIXED,shape);
            var mesh=CosmeticMesh.shape(box);checkSolid(mesh,shape.name());
            for(Vertex v:mesh) {
                assertTrue(v.x()>=box.x()-.0001&&v.x()<=box.x()+box.width()+.0001,shape.name());
                assertTrue(v.y()>=box.y()-.0001&&v.y()<=box.y()+box.height()+.0001,shape.name());
                assertTrue(v.z()>=box.z()-.0001&&v.z()<=box.z()+box.depth()+.0001,shape.name());
            }
        }
    }
    @Test void exactAccessoryCatalogHasCachedImmutableMeshesAndAHardBudget() {
        int total=0;
        for(var item:CosmeticCatalog.all()) {
            var parts=CosmeticMesh.parts(item.id());assertSame(parts,CosmeticMesh.parts(item.id()));
            assertThrows(UnsupportedOperationException.class,()->parts.clear());
            if(item.slot()==CosmeticCatalog.Slot.CAPE) { assertTrue(parts.isEmpty());continue; }
            assertFalse(parts.isEmpty(),item.id());assertTrue(parts.size()<=Part.values().length,item.id());
            Set<Part> seen=new HashSet<>();int count=0;
            for(var surface:parts) {
                assertTrue(seen.add(surface.part()),item.id());assertFalse(surface.vertices().isEmpty());
                assertSame(surface.vertices(),surface.vertices());
                assertThrows(UnsupportedOperationException.class,()->surface.vertices().clear());
                assertEquals(0,surface.vertices().size()%4);count+=surface.vertices().size();
            }
            assertTrue(count<=4096,item.id()+" vertices="+count);total++;
        }
        assertEquals(22,total);assertTrue(CosmeticMesh.parts("unknown").isEmpty());
    }
    @Test void allAccessoriesHaveRealDepthAndDistinctGeometry() {
        Set<String> geometry=new HashSet<>();
        for(var item:CosmeticCatalog.all())if(item.slot()!=CosmeticCatalog.Slot.CAPE) {
            double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
            for(var part:CosmeticMesh.parts(item.id()))for(Vertex v:part.vertices()) { min=Math.min(min,v.z());max=Math.max(max,v.z()); }
            assertTrue(max-min>=2.5,item.id()+" depth="+(max-min));
            assertTrue(geometry.add(CosmeticMesh.parts(item.id()).toString()),item.id());
            assertTrue(item.boxes().stream().anyMatch(box->box.shape()!=Shape.BEVEL),item.id());
        }
    }
    @Test void beveledEdgesAndCornersActuallyCloseAtEveryAspectRatio() {
        for(float[] size:new float[][]{{16,1,16},{1,16,1},{4,6,7},{.2f,.3f,.4f}}) {
            var box=new Box(0,0,0,size[0],size[1],size[2],0,0,Part.FIXED,Shape.BEVEL);
            checkSolid(CosmeticMesh.shape(box),java.util.Arrays.toString(size));
        }
    }
    @Test void wingsMirrorPositionsNormalsAndOuterHinges() {
        for(var item:CosmeticCatalog.items(CosmeticCatalog.Slot.WINGS)) {
            Set<String> left=new HashSet<>(),right=new HashSet<>();
            for(var surface:CosmeticMesh.parts(item.id()))for(Vertex v:surface.vertices()) {
                boolean tip=surface.part()==Part.LEFT_TIP||surface.part()==Part.RIGHT_TIP;
                String prefix=tip?"tip:":"root:";
                if(surface.part()==Part.LEFT_WING||surface.part()==Part.LEFT_TIP)
                    left.add(prefix+key(v.x()+(tip?6:0),v.y(),v.z(),v.nx(),v.ny(),v.nz()));
                else right.add(prefix+key(-v.x()+(tip?6:0),v.y(),v.z(),-v.nx(),v.ny(),v.nz()));
            }
            assertFalse(left.isEmpty(),item.id());assertEquals(left,right,item.id());
        }
    }
    @Test void movingDecorationsUseTheirAnchorLocalCoordinatesWithoutChangingTheSolid() {
        for(String id:new String[]{"antennae","crystal","jetpack","clockwork","banner"}) {
            Map<Part,List<Vertex>> expected=new HashMap<>();
            for(var box:CosmeticGeometry.boxes(id)) {
                float dy=0,dz=0;
                if(box.part()==Part.MOVING||box.part()==Part.MOVING_TIP) {
                    dy=CosmeticGeometry.movingY(id);dz=CosmeticGeometry.movingZ(id);
                    if(box.part()==Part.MOVING_TIP)dy+=CosmeticGeometry.movingTipY(id);
                }
                var target=expected.computeIfAbsent(box.part(),ignored->new ArrayList<>());
                for(var v:CosmeticMesh.shape(box))target.add(new Vertex(v.x(),v.y()-dy,v.z()-dz,v.u(),v.v(),v.nx(),v.ny(),v.nz()));
            }
            for(var surface:CosmeticMesh.parts(id))assertEquals(expected.get(surface.part()),surface.vertices(),id+"/"+surface.part());
        }
    }
    @Test void invalidGeometryAndVerticesFailClosed() {
        assertThrows(IllegalArgumentException.class,()->new Vertex(0,0,0,0,0,0,0,0));
        assertThrows(IllegalArgumentException.class,()->new Vertex(Float.NaN,0,0,0,0,1,0,0));
        assertThrows(IllegalArgumentException.class,()->new Vertex(0,0,0,2,0,1,0,0));
        assertThrows(IllegalArgumentException.class,()->new CosmeticMesh.Surface(Part.FIXED,List.of()));
        assertThrows(NullPointerException.class,()->new Box(0,0,0,1,1,1,0,0,Part.FIXED,null));
        assertEquals(Shape.BEVEL,new Box(0,0,0,1,1,1,0,0,Part.FIXED).shape());
    }
}
