package io.github.velowgaw.velow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

/** Hardware/runtime facts gathered once on an explicit recording action, never during a frame. */
public final class CaptureEnvironment {
    private final Map<String,String> text,mods;
    private final int processors;
    private final long heap;
    private final Long memory;

    CaptureEnvironment(Map<String,String> text,Map<String,String> mods,int processors,long heap,Long memory){
        if(processors<1 || heap<1 || memory!=null && memory<1)throw new IllegalArgumentException("Invalid runtime metadata");
        this.text=java.util.Collections.unmodifiableMap(new TreeMap<>(text));
        this.mods=Map.copyOf(new TreeMap<>(mods));
        this.processors=processors;this.heap=heap;this.memory=memory;
    }
    public static CaptureEnvironment capture(String vendor,String renderer,String glVersion,Map<String,String> mods,Path jar){
        var facts=new TreeMap<String,String>();
        facts.put("os_name",property("os.name"));facts.put("os_version",property("os.version"));
        facts.put("architecture",property("os.arch"));facts.put("java_runtime",property("java.runtime.version"));
        facts.put("java_vendor",property("java.vendor"));
        String cpu=field(Path.of("/proc/cpuinfo"),"model name");String cpuSource=cpu==null?null:"/proc/cpuinfo:model name";
        if(cpu==null){cpu=field(Path.of("/proc/cpuinfo"),"Hardware");if(cpu!=null)cpuSource="/proc/cpuinfo:Hardware";}
        if(cpu==null){try{cpu=System.getenv("PROCESSOR_IDENTIFIER");if(cpu!=null)cpuSource="PROCESSOR_IDENTIFIER";}catch(SecurityException ignored){}}
        facts.put("cpu_description",cpu);facts.put("cpu_description_source",cpuSource);
        Long memory=null;String value=field(Path.of("/proc/meminfo"),"MemTotal");
        if(value!=null){try{if(value.endsWith(" kB")){long bytes=Math.multiplyExact(Long.parseLong(value.substring(0,value.length()-3).trim()),1024L);if(bytes>0)memory=bytes;}}catch(NumberFormatException|ArithmeticException ignored){}}
        facts.put("os_reported_memory_source",memory==null?null:"/proc/meminfo:MemTotal");
        facts.put("gl_vendor",vendor);facts.put("gl_renderer",renderer);facts.put("gl_version",glVersion);
        facts.put("velow_sha256",sha256(jar));
        return new CaptureEnvironment(facts,mods,Runtime.getRuntime().availableProcessors(),Runtime.getRuntime().maxMemory(),memory);
    }
    private static String property(String name){try{return System.getProperty(name);}catch(SecurityException ignored){return null;}}
    private static String field(Path path,String key){
        try(var input=Files.newBufferedReader(path)){
            for(int i=0;i<256;i++){
                String line=input.readLine();if(line==null)break;
                int colon=line.indexOf(':');
                if(colon>=0 && line.substring(0,colon).trim().equals(key))return line.substring(colon+1).trim();
            }
        }catch(IOException|SecurityException ignored){}
        return null;
    }
    private static String sha256(Path path){
        if(path==null)return null;
        try{
            if(!Files.isRegularFile(path))return null;
            var digest=MessageDigest.getInstance("SHA-256");byte[] buffer=new byte[16384];
            try(var input=Files.newInputStream(path)){for(int size;(size=input.read(buffer))!=-1;)digest.update(buffer,0,size);}
            return HexFormat.of().formatHex(digest.digest());
        }catch(IOException|SecurityException|NoSuchAlgorithmException ignored){return null;}
    }
    String json(){
        var out=new StringBuilder("{");
        for(var entry:text.entrySet()){if(out.length()>1)out.append(',');quoted(out,entry.getKey());out.append(':');quoted(out,entry.getValue());}
        if(out.length()>1)out.append(',');
        out.append("\"available_processors\":").append(processors).append(",\"jvm_max_heap_bytes\":").append(heap)
                .append(",\"os_reported_memory_bytes\":").append(memory).append(",\"loaded_mods\":{");
        boolean first=true;
        for(var entry:new TreeMap<>(mods).entrySet()){if(!first)out.append(',');first=false;quoted(out,entry.getKey());out.append(':');quoted(out,entry.getValue());}
        return out.append("}}").toString();
    }
    private static void quoted(StringBuilder out,String value){
        if(value==null){out.append("null");return;}
        out.append('"');
        for(int i=0;i<value.length();i++){
            char c=value.charAt(i);
            if(c=='"' || c=='\\')out.append('\\').append(c);
            else if(c<32 || Character.isSurrogate(c)){out.append("\\u");for(int shift=12;shift>=0;shift-=4)out.append(Character.forDigit(c>>shift&15,16));}
            else out.append(c);
        }
        out.append('"');
    }
}
