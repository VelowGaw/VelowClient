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
    private static float cross2(float ax,float ay,float bx,float by,float px,float py) {
        return (bx-ax)*(py-ay)-(by-ay)*(px-ax);
    }
    private static void footprint(boolean[][] pixels,Vertex a,Vertex b,Vertex c,float hinge) {
        float ax=a.x()+hinge,bx=b.x()+hinge,cx=c.x()+hinge,ay=a.y(),by=b.y(),cy=c.y();
        float area=cross2(ax,ay,bx,by,cx,cy);if(Math.abs(area)<.000001f)return;
        int x0=Math.max(0,(int)Math.floor((Math.min(ax,Math.min(bx,cx))+2)*4));
        int x1=Math.min(pixels[0].length-1,(int)Math.ceil((Math.max(ax,Math.max(bx,cx))+2)*4));
        int y0=Math.max(0,(int)Math.floor((Math.min(ay,Math.min(by,cy))+20)*4));
        int y1=Math.min(pixels.length-1,(int)Math.ceil((Math.max(ay,Math.max(by,cy))+20)*4));
        for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++) {
            float px=(x+.5f)/4-2,py=(y+.5f)/4-20;
            float ab=cross2(ax,ay,bx,by,px,py),bc=cross2(bx,by,cx,cy,px,py),ca=cross2(cx,cy,ax,ay,px,py);
            if(area>0?ab>=-.00001&&bc>=-.00001&&ca>=-.00001:ab<=.00001&&bc<=.00001&&ca<=.00001)pixels[y][x]=true;
        }
    }
    @Test void everyWingHasAConnectedSilhouetteWithAnOverlappingRootAndTip() {
        // Quarter-model-pixel rasterization of actual baked triangles, independent of box overlap.
        // Detached ellipsoids/vertical spindles from the earlier design leave multiple components.
        for(var item:CosmeticCatalog.items(CosmeticCatalog.Slot.WINGS)) {
            boolean[][] pixels=new boolean[128][96];
            for(var surface:CosmeticMesh.parts(item.id())) {
                if(surface.part()!=Part.LEFT_WING&&surface.part()!=Part.LEFT_TIP)continue;
                float hinge=surface.part()==Part.LEFT_TIP?6:0;var vertices=surface.vertices();
                for(int i=0;i<vertices.size();i+=4) {
                    footprint(pixels,vertices.get(i),vertices.get(i+1),vertices.get(i+2),hinge);
                    footprint(pixels,vertices.get(i),vertices.get(i+2),vertices.get(i+3),hinge);
                }
            }
            int total=0,start=-1;
            for(int y=0;y<pixels.length;y++)for(int x=0;x<pixels[y].length;x++)if(pixels[y][x]) { total++;start=y*96+x; }
            assertTrue(total>65*16,item.id()+" must have a substantial connected wing surface");
            var queue=new java.util.ArrayDeque<Integer>();boolean[][] seen=new boolean[128][96];
            queue.add(start);seen[start/96][start%96]=true;int connected=0;
            while(!queue.isEmpty()) {
                int pos=queue.removeFirst(),x=pos%96,y=pos/96;connected++;
                for(int[] d:new int[][]{{-1,0},{1,0},{0,-1},{0,1}}) {
                    int nx=x+d[0],ny=y+d[1];
                    if(nx>=0&&nx<96&&ny>=0&&ny<128&&pixels[ny][nx]&&!seen[ny][nx]) {
                        seen[ny][nx]=true;queue.add(ny*96+nx);
                    }
                }
            }
            assertEquals(total,connected,item.id()+" detached wing ornament");
            int acrossHinge=0;
            for(int y=0;y<pixels.length;y++)if(pixels[y][31]&&pixels[y][32])acrossHinge++;
            assertTrue(acrossHinge>=8,item.id()+" hinge must join over at least two model pixels");
        }
    }
    @Test void wingPanelsHaveCamberedFacesAndSweptRaisedFeathers() {
        for(Shape shape:List.of(Shape.WING_ROOT_LEFT,Shape.WING_FEATHER_LEFT,Shape.WING_DRAGON_LEFT,
                Shape.WING_BUTTERFLY_LEFT,Shape.WING_MECHANICAL_LEFT,Shape.WING_CRYSTAL_LEFT,Shape.WING_PHOENIX_LEFT,
                Shape.VANE_LEFT,Shape.SHARD_LEFT)) {
            var b=new Box(0,0,0,10,10,4,0,0,Part.FIXED,shape);var vertices=CosmeticMesh.shape(b);
            checkSolid(vertices,shape.name());
            var zs=new HashSet<Integer>();for(var v:vertices)zs.add(Math.round(v.z()*1000));
            assertTrue(zs.size()>=6,shape+" needs camber and a closed rim, not a two-sided flat polygon");
            assertTrue(vertices.stream().anyMatch(v->v.z()==0),shape.name());
            assertTrue(vertices.stream().anyMatch(v->v.z()==4),shape.name());
        }
        var vane=CosmeticMesh.shape(new Box(0,0,0,10,10,3,0,0,Part.FIXED,Shape.VANE_LEFT));
        double rootY=vane.stream().filter(v->v.x()<1).mapToDouble(Vertex::y).average().orElseThrow();
        double tipY=vane.stream().filter(v->v.x()>9).mapToDouble(Vertex::y).average().orElseThrow();
        assertTrue(rootY-tipY>3,"raised feathers must sweep outward and upward instead of forming vertical spindles");
    }
    @Test void catEarsHaveAFullTriangularBaseAndANarrowApexInsteadOfConicalGems() {
        var vertices=CosmeticMesh.shape(new Box(0,0,0,6,8,4,0,0,Part.FIXED,Shape.EAR));
        for(var v:vertices)if(v.y()<.01)assertEquals(3,v.x(),.0001);
        double baseWidth=vertices.stream().filter(v->v.y()>7.99).mapToDouble(Vertex::x).max().orElseThrow()
                -vertices.stream().filter(v->v.y()>7.99).mapToDouble(Vertex::x).min().orElseThrow();
        assertEquals(6,baseWidth,.0001);
        assertTrue(vertices.stream().anyMatch(v->v.y()>7.99&&v.x()<.01&&v.z()<1));
        assertTrue(vertices.stream().anyMatch(v->v.y()>7.99&&v.x()>5.99&&v.z()>3));
    }
    @Test void headphoneArchLeavesTheFaceOpenAndJoinsBothEarCups() {
        var box=CosmeticGeometry.boxes("headphones").stream().filter(b->b.shape()==Shape.ARCH_Z).findFirst().orElseThrow();
        var vertices=CosmeticMesh.shape(box);checkSolid(vertices,"headphone band");
        assertTrue(box.height()>box.depth()*2,"band must rise vertically instead of forming a horizontal disc");
        assertTrue(vertices.stream().filter(v->Math.abs(v.x())<2).allMatch(v->v.y()<-10),"leave face and skull cavity open");
        for(int side:new int[]{-1,1})assertTrue(vertices.stream().anyMatch(v->v.x()*side>5&&v.y()>-7),"band must reach ear cup "+side);
    }
    @Test void bannerFabricHasNoMissingHorizontalStripAndSharesItsMovingHinge() {
        var upper=CosmeticGeometry.boxes("banner").stream().filter(b->b.part()==Part.MOVING).findFirst().orElseThrow();
        var lower=CosmeticGeometry.boxes("banner").stream().filter(b->b.part()==Part.MOVING_TIP).findFirst().orElseThrow();
        assertTrue(upper.y()+upper.height()>lower.y(),"fabric must overlap around the bend");
        assertEquals(upper.x(),lower.x());assertEquals(upper.width(),lower.width());
        assertEquals(upper.z(),lower.z());assertEquals(upper.depth(),lower.depth());
        assertEquals(lower.y(),CosmeticGeometry.movingY("banner")+CosmeticGeometry.movingTipY("banner"));
        for(var box:List.of(upper,lower)) {
            var vertices=CosmeticMesh.shape(box);checkSolid(vertices,box.shape().name());
            var top=vertices.stream().filter(v->Math.abs(v.y()-box.y())<.0001).toList();
            assertEquals(box.x(),top.stream().mapToDouble(Vertex::x).min().orElseThrow(),.0001);
            assertEquals(box.x()+box.width(),top.stream().mapToDouble(Vertex::x).max().orElseThrow(),.0001);
            var levels=new HashSet<Integer>();for(var v:vertices)levels.add(Math.round(v.z()*1000));
            assertTrue(levels.size()>4,"cloth needs a closed thick surface with folds");
        }
        var last=CosmeticMesh.shape(lower);
        var bottom=last.stream().filter(v->v.y()>lower.y()+lower.height()-.001).toList();
        assertTrue(bottom.stream().allMatch(v->Math.abs(v.x()-(lower.x()+lower.width()/2))<.001),"hem must end in a joined center point");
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
