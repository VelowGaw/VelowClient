package io.github.velowgaw.velow.online;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Standalone opt-in service. OIDC authenticates accounts, never Minecraft entities. */
public final class AppearanceService implements AutoCloseable {
    public record Config(InetSocketAddress bind,Path data,URI issuer,String browserClientId,String audience,
                         String introspectionClientId,String introspectionSecret,boolean allowLoopbackHttp) {
        public Config {
            if(bind==null || data==null || issuer==null || browserClientId==null || audience==null
                    || introspectionClientId==null || introspectionClientId.isBlank() || introspectionClientId.indexOf(':')>=0
                    || introspectionSecret==null || introspectionSecret.isEmpty())throw new IllegalArgumentException("Complete trusted OIDC configuration required");
            new OnlineConfig(issuer,issuer,browserClientId,audience,allowLoopbackHttp);
        }
    }
    private record Identity(String owner,Set<String> scopes) {}
    private record Published(String owner,long expires) {}
    private final Config config;
    private final Clock clock;
    private final HttpClient http=OnlineHttp.client();
    private final URI introspection;
    private final Store store;
    private final HttpServer server;
    private final ThreadPoolExecutor executor;
    private final SecureRandom random=new SecureRandom();
    private final Map<String,Published> handles=new HashMap<>();
    private final Map<String,Bucket> rates=new HashMap<>();
    private static final int MAX_HANDLES=4096,MAX_RATE_KEYS=4096,HANDLE_SECONDS=300;
    private static final class Bucket { long window;int count;Bucket(long window){this.window=window;} }
    public AppearanceService(Config config) throws IOException,InterruptedException { this(config,Clock.systemUTC()); }
    public AppearanceService(Config config,Clock clock) throws IOException,InterruptedException {
        this.config=config;this.clock=clock;store=new Store(config.data());
        var trusted=new OnlineConfig(config.issuer(),config.issuer(),config.browserClientId(),config.audience(),config.allowLoopbackHttp());
        var discovery=OnlineHttp.send(http,OnlineHttp.request(trusted.discovery()).GET().build());
        if(discovery.status()!=200)throw new IOException("OIDC discovery unavailable");
        var metadata=AppearanceProtocol.object(discovery.body());
        if(!trusted.issuer().toString().equals(AppearanceProtocol.string(metadata,"issuer",2048)))throw new IOException("OIDC issuer mismatch");
        introspection=trusted.issuerEndpoint(AppearanceProtocol.string(metadata,"introspection_endpoint",2048));
        server=HttpServer.create(config.bind(),64);
        executor=new ThreadPoolExecutor(4,4,0,TimeUnit.SECONDS,new ArrayBlockingQueue<>(64),new ThreadPoolExecutor.AbortPolicy());
        server.setExecutor(executor);server.createContext("/",this::handle);
    }
    public void start() { server.start(); }
    public InetSocketAddress address() { return server.getAddress(); }
    @Override public void close() { server.stop(0);executor.shutdownNow(); }
    private void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("Cache-Control","no-store");
            exchange.getResponseHeaders().set("X-Content-Type-Options","nosniff");
            if(!rate(exchange.getRemoteAddress().getAddress().getHostAddress())) { error(exchange,429,"rate_limited");return; }
            if(exchange.getRequestURI().getRawQuery()!=null || exchange.getRequestURI().getRawPath().length()>96) { error(exchange,400,"invalid_request");return; }
            String path=exchange.getRequestURI().getRawPath(),method=exchange.getRequestMethod();
            if(path.equals("/v1/capabilities") && method.equals("GET")) { send(exchange,200,AppearanceProtocol.capabilities());return; }
            if(path.startsWith("/v1/handles/") && method.equals("GET")) {
                String handle=path.substring("/v1/handles/".length());validHandle(handle);
                Published presence;
                synchronized(handles) { prune();presence=handles.get(handle); }
                if(presence==null) { error(exchange,404,"handle_not_found");return; }
                send(exchange,200,new AppearanceProtocol.Presence(AppearanceProtocol.VERSION,handle,presence.expires(),store.get(presence.owner())));return;
            }
            if(!path.equals("/v1/appearance") && !path.equals("/v1/handles") && !path.equals("/v1/logout") && !path.startsWith("/v1/handles/")) {
                error(exchange,404,"not_found");return;
            }
            Identity identity=authenticate(exchange);
            if(identity==null) { error(exchange,401,"login_required");return; }
            String scope=method.equals("GET")?"appearance.read":"appearance.write";
            if(!identity.scopes().contains(scope)) { error(exchange,403,"scope_required");return; }
            if(path.equals("/v1/appearance")) {
                if(method.equals("GET")) { send(exchange,200,store.get(identity.owner()));return; }
                if(method.equals("PUT")) {
                    if(!"application/json".equals(exchange.getRequestHeaders().getFirst("Content-Type"))) { error(exchange,415,"json_required");return; }
                    var selection=AppearanceProtocol.read(readBody(exchange));
                    var saved=store.put(identity.owner(),selection);
                    if(saved==null)error(exchange,409,"revision_conflict");else send(exchange,200,saved);
                    return;
                }
            } else if(path.equals("/v1/handles") && method.equals("POST")) {
                requireEmpty(exchange);
                synchronized(handles) {
                    prune();
                    long owned=handles.values().stream().filter(p->p.owner().equals(identity.owner())).count();
                    if(handles.size()>=MAX_HANDLES || owned>=4) { error(exchange,429,"handle_limit");return; }
                    byte[] bytes=new byte[24];String handle;
                    do { random.nextBytes(bytes);handle=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }while(handles.containsKey(handle));
                    long expires=clock.instant().getEpochSecond()+HANDLE_SECONDS;
                    handles.put(handle,new Published(identity.owner(),expires));send(exchange,201,new AppearanceProtocol.Handle(handle,expires));return;
                }
            } else if(path.startsWith("/v1/handles/") && method.equals("DELETE")) {
                requireEmpty(exchange);String handle=path.substring("/v1/handles/".length());validHandle(handle);
                synchronized(handles) {
                    prune();var present=handles.get(handle);
                    if(present==null || !present.owner().equals(identity.owner())) { error(exchange,404,"handle_not_found");return; }
                    handles.remove(handle);
                }
                send(exchange,204,null);return;
            } else if(path.equals("/v1/logout") && method.equals("POST")) {
                requireEmpty(exchange);
                synchronized(handles) { handles.entrySet().removeIf(e->e.getValue().owner().equals(identity.owner())); }
                send(exchange,204,null);return;
            }
            error(exchange,405,"method_not_allowed");
        } catch(RuntimeException failure) {
            // Never echo malformed requests, bearer tokens, subject IDs or provider responses.
            safeError(exchange,400,"invalid_request");
        } catch(InterruptedException failure) {
            Thread.currentThread().interrupt();safeError(exchange,503,"temporarily_unavailable");
        } catch(IOException failure) { safeError(exchange,503,"temporarily_unavailable"); }
        finally { exchange.close(); }
    }
    private Identity authenticate(HttpExchange exchange) throws IOException,InterruptedException {
        String authorization=exchange.getRequestHeaders().getFirst("Authorization");
        if(authorization==null || !authorization.startsWith("Bearer ") || authorization.length()>8200)return null;
        String token=authorization.substring(7);
        if(token.isBlank())return null;
        String credentials=config.introspectionClientId()+":"+config.introspectionSecret();
        var response=OnlineHttp.send(http,OnlineHttp.request(introspection)
                .header("Authorization","Basic "+Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8)))
                .header("Content-Type","application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(OnlineHttp.form(Map.of("token",token,"token_type_hint","access_token")))).build());
        if(response.status()!=200)throw new IOException("OIDC introspection unavailable");
        JsonObject data=AppearanceProtocol.object(response.body());
        if(!data.has("active") || !data.get("active").isJsonPrimitive() || !data.get("active").getAsJsonPrimitive().isBoolean() || !data.get("active").getAsBoolean())return null;
        if(!config.issuer().toString().replaceAll("/$","").equals(AppearanceProtocol.string(data,"iss",2048))
                || !config.browserClientId().equals(AppearanceProtocol.string(data,"client_id",128))
                || !audience(data.get("aud"),config.audience()) || AppearanceProtocol.integer(data,"exp")<=clock.instant().getEpochSecond())return null;
        String subject=AppearanceProtocol.string(data,"sub",256),scope=AppearanceProtocol.string(data,"scope",1024);
        if(subject.isBlank())return null;
        return new Identity(digest(config.issuer()+"\n"+subject),Set.copyOf(java.util.List.of(scope.split(" +"))));
    }
    private static boolean audience(JsonElement value,String expected) {
        if(value==null)return false;
        if(value.isJsonPrimitive() && value.getAsJsonPrimitive().isString())return expected.equals(value.getAsString());
        if(value.isJsonArray() && value.getAsJsonArray().size()<=16) {
            for(JsonElement item:value.getAsJsonArray())if(item.isJsonPrimitive() && item.getAsJsonPrimitive().isString() && expected.equals(item.getAsString()))return true;
        }
        return false;
    }
    private synchronized boolean rate(String key) {
        long window=clock.instant().getEpochSecond()/60;
        rates.entrySet().removeIf(e->e.getValue().window!=window);
        Bucket bucket=rates.get(key);
        if(bucket==null) {
            if(rates.size()>=MAX_RATE_KEYS)return false;
            bucket=new Bucket(window);rates.put(key,bucket);
        }
        return ++bucket.count<=120;
    }
    private void prune() { long now=clock.instant().getEpochSecond();handles.entrySet().removeIf(e->e.getValue().expires()<=now); }
    private static void validHandle(String handle) { new AppearanceProtocol.Handle(handle,1); }
    private static String readBody(HttpExchange exchange) throws IOException {
        byte[] bytes=exchange.getRequestBody().readNBytes(AppearanceProtocol.MAX_BODY+1);
        if(bytes.length>AppearanceProtocol.MAX_BODY)throw new IllegalArgumentException("Body too large");
        return new String(bytes,StandardCharsets.UTF_8);
    }
    private static void requireEmpty(HttpExchange exchange) throws IOException {
        if(!readBody(exchange).isEmpty())throw new IllegalArgumentException("Empty request required");
    }
    private static void send(HttpExchange exchange,int status,Object body) throws IOException {
        if(status==204) { exchange.sendResponseHeaders(status,-1);return; }
        byte[] bytes=AppearanceProtocol.JSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
        exchange.sendResponseHeaders(status,bytes.length);exchange.getResponseBody().write(bytes);
    }
    private static void error(HttpExchange exchange,int status,String code) throws IOException { send(exchange,status,Map.of("error",code)); }
    private static void safeError(HttpExchange exchange,int status,String code) {
        if(exchange.getResponseCode()<0)try { error(exchange,status,code); }catch(IOException ignored) { }
        exchange.close();
    }
    private static String digest(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch(NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }
    private static final class Store {
        private final Path directory;
        private int accounts;
        Store(Path directory) throws IOException {
            this.directory=directory;Files.createDirectories(directory);
            try { Files.setPosixFilePermissions(directory,PosixFilePermissions.fromString("rwx------")); }catch(UnsupportedOperationException ignored) { }
            try(var files=Files.list(directory)) { accounts=Math.toIntExact(files.filter(p->p.getFileName().toString().matches("[a-f0-9]{64}[.]json")).count()); }
            if(accounts>10000)throw new IOException("Appearance account capacity exceeded");
        }
        synchronized AppearanceProtocol.Appearance get(String owner) throws IOException {
            Path file=directory.resolve(owner+".json");
            if(!Files.exists(file))return AppearanceProtocol.empty();
            if(Files.size(file)>AppearanceProtocol.MAX_BODY)throw new IOException("Invalid stored appearance");
            return AppearanceProtocol.read(Files.readString(file));
        }
        synchronized AppearanceProtocol.Appearance put(String owner,AppearanceProtocol.Appearance incoming) throws IOException {
            Path file=directory.resolve(owner+".json");boolean exists=Files.exists(file);
            var previous=get(owner);
            if(incoming.revision()!=previous.revision())return null;
            if(!exists && accounts>=10000)throw new IOException("Appearance account capacity reached");
            var saved=incoming.revision(Math.addExact(previous.revision(),1));
            Path temporary=Files.createTempFile(directory,"appearance-",".tmp");
            try {
                Files.writeString(temporary,AppearanceProtocol.JSON.toJson(saved));
                Files.move(temporary,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
                if(!exists)accounts++;
            } finally { Files.deleteIfExists(temporary); }
            return saved;
        }
    }
    public static void main(String[] args) throws Exception {
        var env=System.getenv();
        var config=new Config(new InetSocketAddress(env.getOrDefault("VELOW_BIND","127.0.0.1"),Integer.parseInt(env.getOrDefault("VELOW_PORT","8080"))),
                Path.of(env.getOrDefault("VELOW_DATA","./appearance-data")),URI.create(required(env,"OIDC_ISSUER")),required(env,"OIDC_BROWSER_CLIENT"),
                required(env,"OIDC_AUDIENCE"),required(env,"OIDC_INTROSPECTION_CLIENT"),required(env,"OIDC_INTROSPECTION_SECRET"),false);
        var service=new AppearanceService(config);Runtime.getRuntime().addShutdownHook(new Thread(service::close));service.start();
        System.out.println("Velow appearance service started; entity verification and public deployment remain separate");
    }
    private static String required(Map<String,String> env,String key) {
        String value=env.get(key);if(value==null || value.isBlank())throw new IllegalArgumentException("Missing configuration: "+key);return value;
    }
}
