package io.github.velowgaw.velow;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
class DecoratedNamesTest {
    @Test void stableNamesReuseTheExactDecoratedObjectAndChangesInvalidate(){
        var calls=new AtomicInteger();var c=new DecoratedNames<String>(2,(s,side)->{calls.incrementAndGet();return side+":"+s;});
        var id=new UUID(0,1);var first=c.get(id,"team name",0);
        assertSame(first,c.get(id,new String("team name"),0));assertEquals(1,calls.get());
        assertEquals("1:team name",c.get(id,"team name",1));assertEquals("1:updated",c.get(id,"updated",1));
        assertEquals(3,calls.get());
    }
    @Test void boundedAndClearedOnSessionReset(){
        var c=new DecoratedNames<String>(2,(s,side)->s+side);
        for(int i=0;i<100;i++)c.get(new UUID(0,i),"name",0);
        assertEquals(2,c.size());c.clear();assertEquals(0,c.size());
    }
}
