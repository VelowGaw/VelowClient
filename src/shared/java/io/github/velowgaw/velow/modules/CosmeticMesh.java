package io.github.velowgaw.velow.modules;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Box;
import io.github.velowgaw.velow.modules.CosmeticGeometry.Part;

/** Immutable, shared QUADS; generation/trigonometry run once, never in the render loop. */
public final class CosmeticMesh {
    public static final int MAX_VERTICES=4096;
    public record Vertex(float x,float y,float z,float u,float v,float nx,float ny,float nz) {
        public Vertex {
            if(!Float.isFinite(x)||!Float.isFinite(y)||!Float.isFinite(z)||!Float.isFinite(u)||!Float.isFinite(v)
                    ||!Float.isFinite(nx)||!Float.isFinite(ny)||!Float.isFinite(nz)||u<0||u>1||v<0||v>1
                    ||Math.abs(nx*nx+ny*ny+nz*nz-1)>.001f)
                throw new IllegalArgumentException("Invalid cosmetic vertex");
        }
    }
    public record Surface(Part part,List<Vertex> vertices) {
        public Surface {
            Objects.requireNonNull(part);vertices=List.copyOf(vertices);
            if(vertices.isEmpty() || vertices.size()%4!=0 || vertices.size()>MAX_VERTICES)
                throw new IllegalArgumentException("Invalid cosmetic quad surface");
        }
    }
    private record P(double x,double y,double z) {
        P plus(P p) { return new P(x+p.x,y+p.y,z+p.z); }
        P minus(P p) { return new P(x-p.x,y-p.y,z-p.z); }
        P times(double s) { return new P(x*s,y*s,z*s); }
        double dot(P p) { return x*p.x+y*p.y+z*p.z; }
        P cross(P p) { return new P(y*p.z-z*p.y,z*p.x-x*p.z,x*p.y-y*p.x); }
        P unit() { double n=Math.sqrt(dot(this));if(n<1e-15)throw new IllegalStateException("Degenerate cosmetic normal");return times(1/n); }
    }
    @FunctionalInterface private interface Patch { P at(double angle,double t); }
    private static final Map<String,List<Surface>> MODELS=create();
    private CosmeticMesh() {}
    public static List<Surface> parts(String id) { return MODELS.getOrDefault(id,List.of()); }
    private static Map<String,List<Surface>> create() {
        Map<String,List<Surface>> models=new LinkedHashMap<>();
        for(var item:CosmeticCatalog.all())if(item.slot()!=CosmeticCatalog.Slot.CAPE) {
            Map<Part,List<Vertex>> groups=new EnumMap<>(Part.class);int count=0;
            for(Box box:item.boxes()) {
                var target=groups.computeIfAbsent(box.part(),ignored->new ArrayList<>());
                float y=0,z=0;
                if(box.part()==Part.MOVING||box.part()==Part.MOVING_TIP) {
                    y=CosmeticGeometry.movingY(item.id());z=CosmeticGeometry.movingZ(item.id());
                    if(box.part()==Part.MOVING_TIP)y+=CosmeticGeometry.movingTipY(item.id());
                }
                for(Vertex v:shape(box)) { target.add(new Vertex(v.x,v.y-y,v.z-z,v.u,v.v,v.nx,v.ny,v.nz));count++; }
            }
            if(count>MAX_VERTICES)throw new IllegalStateException("Cosmetic mesh budget exceeded: "+item.id());
            List<Surface> surfaces=new ArrayList<>();
            groups.forEach((part,vertices)->surfaces.add(new Surface(part,vertices)));
            models.put(item.id(),List.copyOf(surfaces));
        }
        return Map.copyOf(models);
    }
    /** Package-visible for geometric invariant tests; production only calls this during static baking. */
    static List<Vertex> shape(Box box) {
        var out=new ArrayList<Vertex>();
        switch(box.shape()) {
            case BEVEL -> bevel(box,out);
            case ELLIPSOID -> curved(box,out,0,1);
            case FEATHER_LEFT -> curved(box,out,1,1);
            case FEATHER_RIGHT -> curved(box,out,1,-1);
            case HORN_LEFT -> curved(box,out,2,-1);
            case HORN_RIGHT -> curved(box,out,2,1);
            case CYLINDER_Y -> cylinder(box,out,1);
            case CYLINDER_X -> cylinder(box,out,0);
            case CYLINDER_Z -> cylinder(box,out,2);
            case RING_Y -> ring(box,out,1);
            case RING_Z -> ring(box,out,2);
            case GEM -> gem(box,out,.4);
            case EAR -> gem(box,out,.8);
            case BLADE_LEFT -> blade(box,out,1);
            case BLADE_RIGHT -> blade(box,out,-1);
        }
        return List.copyOf(out);
    }
    private static P p(double x,double y,double z) { return new P(x,y,z); }
    private static P center(Box b) { return p(b.x()+b.width()*.5,b.y()+b.height()*.5,b.z()+b.depth()*.5); }
    private static Vertex vertex(Box b,P p,P normal) {
        P n=normal.unit();
        double u=(p.x-b.x())/b.width()*.75+(p.z-b.z())/b.depth()*.25;
        double v=(p.y-b.y())/b.height();
        return new Vertex((float)p.x,(float)p.y,(float)p.z,(float)Math.max(0,Math.min(1,u)),
                (float)Math.max(0,Math.min(1,v)),(float)n.x,(float)n.y,(float)n.z);
    }
    private static void quad(List<Vertex> out,Vertex a,Vertex b,Vertex c,Vertex d) {
        P pa=p(a.x,a.y,a.z),pb=p(b.x,b.y,b.z),pc=p(c.x,c.y,c.z),pd=p(d.x,d.y,d.z);
        P cross=pb.minus(pa).cross(pc.minus(pa));
        if(cross.dot(cross)<1e-16)cross=pc.minus(pa).cross(pd.minus(pa));
        P normal=p(a.nx+b.nx+c.nx+d.nx,a.ny+b.ny+c.ny+d.ny,a.nz+b.nz+c.nz+d.nz);
        out.add(a);if(cross.dot(normal)>=0) { out.add(b);out.add(c);out.add(d); }
        else { out.add(d);out.add(c);out.add(b); }
    }
    private static void face(Box box,List<Vertex> out,P a,P b,P c,P d,P normal) {
        quad(out,vertex(box,a,normal),vertex(box,b,normal),vertex(box,c,normal),vertex(box,d,normal));
    }
    private static void flat(Box box,List<Vertex> out,P a,P b,P c,P d) {
        P n=b.minus(a).cross(c.minus(a));
        if(n.dot(n)<1e-16)n=c.minus(a).cross(d.minus(a));
        P radial=a.plus(b).plus(c).plus(d).times(.25).minus(center(box));
        if(n.dot(radial)<0)n=n.times(-1);
        face(box,out,a,b,c,d,n);
    }
    private static P absolute(Box box,double x,double y,double z) { return center(box).plus(p(x,y,z)); }
    private static void bevel(Box b,List<Vertex> out) {
        double x=b.width()*.5,y=b.height()*.5,z=b.depth()*.5;
        double cut=Math.min(x,Math.min(y,z))*.35,ix=x-cut,iy=y-cut,iz=z-cut;
        for(int sign:new int[]{-1,1}) {
            face(b,out,absolute(b,sign*x,-iy,-iz),absolute(b,sign*x,iy,-iz),absolute(b,sign*x,iy,iz),absolute(b,sign*x,-iy,iz),p(sign,0,0));
            face(b,out,absolute(b,-ix,sign*y,-iz),absolute(b,ix,sign*y,-iz),absolute(b,ix,sign*y,iz),absolute(b,-ix,sign*y,iz),p(0,sign,0));
            face(b,out,absolute(b,-ix,-iy,sign*z),absolute(b,ix,-iy,sign*z),absolute(b,ix,iy,sign*z),absolute(b,-ix,iy,sign*z),p(0,0,sign));
        }
        for(int a:new int[]{-1,1})for(int c:new int[]{-1,1}) {
            face(b,out,absolute(b,-ix,a*y,c*iz),absolute(b,ix,a*y,c*iz),absolute(b,ix,a*iy,c*z),absolute(b,-ix,a*iy,c*z),p(0,a,c));
            face(b,out,absolute(b,a*x,-iy,c*iz),absolute(b,a*x,iy,c*iz),absolute(b,a*ix,iy,c*z),absolute(b,a*ix,-iy,c*z),p(a,0,c));
            face(b,out,absolute(b,a*x,c*iy,-iz),absolute(b,a*x,c*iy,iz),absolute(b,a*ix,c*y,iz),absolute(b,a*ix,c*y,-iz),p(a,c,0));
        }
        for(int a:new int[]{-1,1})for(int c:new int[]{-1,1})for(int d:new int[]{-1,1}) {
            P first=absolute(b,a*x,c*iy,d*iz);
            face(b,out,first,absolute(b,a*ix,c*y,d*iz),absolute(b,a*ix,c*iy,d*z),first,p(a,c,d));
        }
    }
    private static double sine(double t) { return t<=0||t>=1?0:Math.sin(Math.PI*t); }
    private static P curvedPoint(Box b,double angle,double t,int kind,int sign) {
        double radius=kind==2?1-t:kind==1?Math.pow(sine(t),.7):sine(t);
        double cx=b.x()+b.width()*.5,cy=b.y()+b.height()*.5,cz=b.z()+b.depth()*.5;
        if(kind==2) {
            cx+=sign*b.width()*.32*(t*t-.5);cz+=b.depth()*.05*sine(t);
            return p(cx+b.width()*.32*radius*Math.cos(angle),b.y()+b.height()*(1-t),cz+b.depth()*.5*radius*Math.sin(angle));
        }
        if(kind==1)cx+=sign*b.width()*.14*sine(t);
        double rx=b.width()*(kind==1?.36:.5)*radius;
        return p(cx+rx*Math.cos(angle),kind==1?b.y()+b.height()*t:cy-b.height()*.5*Math.cos(Math.PI*t),
                cz+b.depth()*.5*radius*Math.sin(angle));
    }
    private static Vertex curvedVertex(Box b,double angle,double t,int kind,int sign) {
        double sample=Math.max(.0001,Math.min(.9999,t)),delta=.00001;
        Patch patch=(a,s)->curvedPoint(b,a,s,kind,sign);
        P da=patch.at(angle+delta,sample).minus(patch.at(angle-delta,sample));
        P dt=patch.at(angle,sample+delta).minus(patch.at(angle,sample-delta));
        P n=da.cross(dt),samplePoint=patch.at(angle,sample);
        double cx=b.x()+b.width()*.5;
        if(kind==2)cx+=sign*b.width()*.32*(sample*sample-.5);
        if(kind==1)cx+=sign*b.width()*.14*sine(sample);
        P radial=p(samplePoint.x-cx,kind==0?samplePoint.y-b.y()-b.height()*.5:0,samplePoint.z-b.z()-b.depth()*.5-(kind==2?b.depth()*.05*sine(sample):0));
        if(n.dot(radial)<0)n=n.times(-1);
        return vertex(b,patch.at(angle,t),n);
    }
    private static void curved(Box b,List<Vertex> out,int kind,int sign) {
        int sides=8,bands=4;
        for(int y=0;y<bands;y++)for(int x=0;x<sides;x++) {
            double a=x*Math.PI*2/sides,an=(x+1)*Math.PI*2/sides,t=y/(double)bands,tn=(y+1)/(double)bands;
            quad(out,curvedVertex(b,a,t,kind,sign),curvedVertex(b,an,t,kind,sign),curvedVertex(b,an,tn,kind,sign),curvedVertex(b,a,tn,kind,sign));
        }
        if(kind==2) {
            P middle=p(b.x()+b.width()*.5-sign*b.width()*.16,b.y()+b.height(),b.z()+b.depth()*.5);
            for(int i=0;i<sides;i++)face(b,out,middle,curvedPoint(b,i*Math.PI*2/sides,0,kind,sign),
                    curvedPoint(b,(i+1)*Math.PI*2/sides,0,kind,sign),middle,p(0,1,0));
        }
    }
    private static P axis(Box b,int axis,double radialA,double along,double radialB) {
        return switch(axis) {
            case 0 -> p(b.x()+b.width()*along,b.y()+b.height()*(.5+radialA),b.z()+b.depth()*(.5+radialB));
            case 1 -> p(b.x()+b.width()*(.5+radialA),b.y()+b.height()*along,b.z()+b.depth()*(.5+radialB));
            default -> p(b.x()+b.width()*(.5+radialA),b.y()+b.height()*(.5+radialB),b.z()+b.depth()*along);
        };
    }
    private static P axisNormal(Box b,int axis,double radialA,double along,double radialB) {
        return switch(axis) {
            case 0 -> p(along/b.width(),radialA/b.height(),radialB/b.depth());
            case 1 -> p(radialA/b.width(),along/b.height(),radialB/b.depth());
            default -> p(radialA/b.width(),radialB/b.height(),along/b.depth());
        };
    }
    private static void cylinder(Box b,List<Vertex> out,int axis) {
        int sides=12;
        for(int i=0;i<sides;i++) {
            double angle=i*Math.PI*2/sides,next=(i+1)*Math.PI*2/sides;
            double ca=Math.cos(angle)*.5,sa=Math.sin(angle)*.5,cn=Math.cos(next)*.5,sn=Math.sin(next)*.5;
            quad(out,vertex(b,axis(b,axis,ca,0,sa),axisNormal(b,axis,ca,0,sa)),
                    vertex(b,axis(b,axis,cn,0,sn),axisNormal(b,axis,cn,0,sn)),
                    vertex(b,axis(b,axis,cn,1,sn),axisNormal(b,axis,cn,0,sn)),
                    vertex(b,axis(b,axis,ca,1,sa),axisNormal(b,axis,ca,0,sa)));
            for(int side:new int[]{0,1}) {
                P middle=axis(b,axis,0,side,0);
                face(b,out,middle,axis(b,axis,ca,side,sa),axis(b,axis,cn,side,sn),middle,axisNormal(b,axis,0,side==0?-1:1,0));
            }
        }
    }
    private static Vertex ringVertex(Box b,int axis,double a,double t) {
        // An elliptical torus with a real open center. Tube diameter is 28% of the outer radii.
        double major=.36,tube=.14,cs=Math.cos(t),sn=Math.sin(t),ca=Math.cos(a),sa=Math.sin(a);
        P point=axis(b,axis,(major+tube*cs)*ca,.5+.5*sn,(major+tube*cs)*sa);
        // Apply the inverse scale of the parameterization to preserve a unit surface normal.
        P normal=axisNormal(b,axis,ca*cs/tube,sn/.5,sa*cs/tube);
        return vertex(b,point,normal);
    }
    private static void ring(Box b,List<Vertex> out,int axis) {
        int around=12,tube=8;
        for(int i=0;i<around;i++)for(int j=0;j<tube;j++) {
            double a=i*Math.PI*2/around,an=(i+1)*Math.PI*2/around,t=j*Math.PI*2/tube,tn=(j+1)*Math.PI*2/tube;
            quad(out,ringVertex(b,axis,a,t),ringVertex(b,axis,an,t),ringVertex(b,axis,an,tn),ringVertex(b,axis,a,tn));
        }
    }
    private static void gem(Box b,List<Vertex> out,double belt) {
        P top=p(b.x()+b.width()*.5,b.y(),b.z()+b.depth()*.5),bottom=p(top.x,b.y()+b.height(),top.z);
        for(int i=0;i<8;i++) {
            double a=i*Math.PI/4,an=(i+1)*Math.PI/4;
            P left=p(top.x+b.width()*.5*Math.cos(a),b.y()+b.height()*belt,top.z+b.depth()*.5*Math.sin(a));
            P right=p(top.x+b.width()*.5*Math.cos(an),b.y()+b.height()*belt,top.z+b.depth()*.5*Math.sin(an));
            flat(b,out,top,left,right,top);flat(b,out,bottom,left,right,bottom);
        }
    }
    private static void blade(Box b,List<Vertex> out,int sign) {
        double[][] outline={{.02,.02},{.24,.08},{.98,.82},{.82,.98},{.08,.24}};
        P front=p(b.x()+b.width()*(sign==1?.48:.52),b.y()+b.height()*.48,b.z()),back=p(front.x,front.y,b.z()+b.depth());
        for(int i=0;i<outline.length;i++) {
            double[] a=outline[i],next=outline[(i+1)%outline.length];
            double ax=sign==1?a[0]:1-a[0],nx=sign==1?next[0]:1-next[0];
            P af=p(b.x()+b.width()*ax,b.y()+b.height()*a[1],b.z()+b.depth()*.25);
            P bf=p(b.x()+b.width()*nx,b.y()+b.height()*next[1],af.z),ab=p(af.x,af.y,b.z()+b.depth()*.75),bb=p(bf.x,bf.y,ab.z);
            flat(b,out,front,af,bf,front);flat(b,out,back,ab,bb,back);flat(b,out,af,ab,bb,bf);
        }
    }
}
