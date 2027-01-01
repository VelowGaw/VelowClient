package io.github.velowgaw.velow.online;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.velowgaw.velow.modules.CosmeticCatalog;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Versioned, engine-independent selection data. Never accepts textures, geometry or player names. */
public final class AppearanceProtocol {
    public static final int VERSION=1,MAX_BODY=8192;
    public static final Gson JSON=new Gson();
    public enum Motion { FULL,REDUCED,OFF }
    public record Appearance(int protocolVersion,Map<Slot,String> slots,Motion motion,long revision) {
        public Appearance {
            if(protocolVersion!=VERSION || motion==null || revision<0 || slots==null || slots.size()!=Slot.values().length)
                throw new IllegalArgumentException("Unsupported appearance");
            var copy=new EnumMap<Slot,String>(Slot.class);
            for(Slot slot:Slot.values()) {
                String id=slots.get(slot);
                if(id==null || (!id.isEmpty() && CosmeticCatalog.find(slot,id)==null))
                    throw new IllegalArgumentException("Unknown item or wrong slot");
                copy.put(slot,id);
            }
            slots=Collections.unmodifiableMap(copy);
        }
        public Appearance revision(long value) { return new Appearance(protocolVersion,slots,motion,value); }
    }
    public record Handle(String handle,long expiresAtEpochSecond) {
        public Handle {
            if(handle==null || !handle.matches("[A-Za-z0-9_-]{32}") || expiresAtEpochSecond<=0)
                throw new IllegalArgumentException("Invalid temporary handle");
        }
    }
    /** Handle resolution is an association hint, never proof of ownership of a Minecraft entity. */
    public record Presence(int protocolVersion,String handle,long expiresAtEpochSecond,Appearance appearance) {
        public Presence {
            if(protocolVersion!=VERSION || appearance==null)throw new IllegalArgumentException("Invalid presence");
            new Handle(handle,expiresAtEpochSecond);
        }
    }
    private AppearanceProtocol() {}
    public static Appearance empty() {
        var slots=new EnumMap<Slot,String>(Slot.class);
        for(Slot slot:Slot.values())slots.put(slot,"");
        return new Appearance(VERSION,slots,Motion.FULL,0);
    }
    public static Appearance read(String body) {
        JsonObject data=object(body);
        keys(data,Set.of("protocolVersion","slots","motion","revision"));
        if(integer(data,"protocolVersion")!=VERSION)throw new IllegalArgumentException("Unsupported protocol");
        var raw=data.getAsJsonObject("slots");
        if(raw==null || raw.size()!=Slot.values().length)throw new IllegalArgumentException("Four slots required");
        var slots=new EnumMap<Slot,String>(Slot.class);
        for(Slot slot:Slot.values())slots.put(slot,string(raw,slot.name(),32));
        for(String key:raw.keySet())Slot.valueOf(key);
        return new Appearance(VERSION,slots,Motion.valueOf(string(data,"motion",16)),integer(data,"revision"));
    }
    public static Presence readPresence(String body) {
        var data=object(body);keys(data,Set.of("protocolVersion","handle","expiresAtEpochSecond","appearance"));
        return new Presence(Math.toIntExact(integer(data,"protocolVersion")),string(data,"handle",32),
                integer(data,"expiresAtEpochSecond"),read(data.get("appearance").toString()));
    }
    public static Handle readHandle(String body) {
        var data=object(body);keys(data,Set.of("handle","expiresAtEpochSecond"));
        return new Handle(string(data,"handle",32),integer(data,"expiresAtEpochSecond"));
    }
    public static JsonObject object(String body) {
        if(body==null || body.length()>MAX_BODY)throw new IllegalArgumentException("Body too large");
        JsonElement parsed=JsonParser.parseString(body);
        if(!parsed.isJsonObject())throw new IllegalArgumentException("Object required");
        return parsed.getAsJsonObject();
    }
    public static String string(JsonObject data,String name,int max) {
        JsonElement value=data.get(name);
        if(value==null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())
            throw new IllegalArgumentException("String required: "+name);
        String text=value.getAsString();
        if(text.length()>max)throw new IllegalArgumentException("String too long: "+name);
        return text;
    }
    public static long integer(JsonObject data,String name) {
        JsonElement value=data.get(name);
        if(value==null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()
                || !value.getAsString().matches("0|[1-9][0-9]{0,18}"))throw new IllegalArgumentException("Integer required: "+name);
        return Long.parseLong(value.getAsString());
    }
    public static void keys(JsonObject data,Set<String> expected) {
        if(!data.keySet().equals(expected))throw new IllegalArgumentException("Unexpected or missing fields");
    }
    public static Map<String,Object> capabilities() {
        var catalog=new LinkedHashMap<String,List<String>>();
        for(Slot slot:Slot.values())catalog.put(slot.name(),CosmeticCatalog.items(slot).stream().map(CosmeticCatalog.Item::id).toList());
        return Map.of("protocolVersion",VERSION,"catalog",catalog,"motions",Motion.values(),
                "entityBinding","Not provided: clients must verify a live association on their current connection");
    }
}
