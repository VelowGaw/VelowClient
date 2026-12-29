package io.github.velowgaw.velow;

import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;

/** Bounded display cache; only the session roster decides membership, never a name or cosmetic. */
public final class DecoratedNames<T> {
    private record Entry<T>(T original,int side,T decorated) {}
    private final LinkedHashMap<UUID,Entry<T>> names=new LinkedHashMap<>();
    private final BiFunction<T,Integer,T> decorate;
    private final int capacity;
    public DecoratedNames(int capacity,BiFunction<T,Integer,T> decorate) {
        if(capacity<1)throw new IllegalArgumentException("Positive capacity required");
        this.capacity=capacity;this.decorate=Objects.requireNonNull(decorate);
    }
    public T get(UUID id,T original,int side) {
        var old=names.get(id);
        if(old!=null && old.side==side && Objects.equals(old.original,original))return old.decorated;
        T result=decorate.apply(original,side);
        if(old==null && names.size()>=capacity){var i=names.keySet().iterator();i.next();i.remove();}
        names.put(id,new Entry<>(original,side,result));return result;
    }
    public int size(){return names.size();}
    public void clear(){names.clear();}
}
