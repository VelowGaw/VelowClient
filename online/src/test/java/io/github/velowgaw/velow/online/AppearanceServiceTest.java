package io.github.velowgaw.velow.online;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.velowgaw.velow.modules.CosmeticCatalog.Slot;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AppearanceServiceTest {
    @TempDir Path data;
    final MutableClock clock=new MutableClock();
    StubOidc oidc;
    AppearanceService service;
    OnlineConfig config;
    final HttpClient http=OnlineHttp.client();
    @BeforeEach void start() throws Exception {
        oidc=new StubOidc(clock);oidc.start();startService();
    }
    void startService() throws Exception {
        service=new AppearanceService(new AppearanceService.Config(new InetSocketAddress("127.0.0.1",0),data,oidc.issuer(),"velow-client","velow-appearance","service","secret",true),clock);
        service.start();config=new OnlineConfig(URI.create("http://127.0.0.1:"+service.address().getPort()),oidc.issuer(),"velow-client","velow-appearance",true);
    }
    @AfterEach void stop() { if(service!=null)service.close();if(oidc!=null)oidc.close(); }
    AppearanceClient client(String token) { return new AppearanceClient(config,()->token); }
    @Test void atomicSelectionSurvivesRestartAndStaleWritesCannotOverwrite() throws Exception {
        var client=client("alice");var initial=client.own();var slots=new java.util.EnumMap<>(initial.slots());slots.put(Slot.CAPE,"aurora");
        var saved=client.save(new AppearanceProtocol.Appearance(AppearanceProtocol.VERSION,slots,initial.revision()));
        assertEquals(1,saved.revision());assertEquals(409,raw("PUT","/v1/appearance",AppearanceProtocol.JSON.toJson(initial),"alice").status());
        service.close();startService();
        assertEquals(saved,client("alice").own());assertEquals(AppearanceProtocol.empty(),client("bob").own());
        try(var files=Files.list(data)) { assertFalse(files.anyMatch(p->p.toString().endsWith(".tmp"))); }
    }
    @Test void invalidVersionSlotItemsExtraFieldsAndLargeBodiesDoNotChangeAppearance() throws Exception {
        String valid=AppearanceProtocol.JSON.toJson(AppearanceProtocol.empty());
        for(String body:new String[]{valid.replace("\"protocolVersion\":2","\"protocolVersion\":1"),valid.replace("\"CAPE\":\"\"","\"CAPE\":\"crown\""),
                valid.substring(0,valid.length()-1)+",\"playerName\":\"someone\"}","x".repeat(9000)})
            assertEquals(400,raw("PUT","/v1/appearance",body,"alice").status());
        assertEquals(AppearanceProtocol.empty(),client("alice").own());
    }
    @Test void capeOnlySchemaAdvertisesTenCapesAndRejectsRemovedSlotsAndMotion() throws Exception {
        var capabilities=AppearanceProtocol.JSON.toJsonTree(AppearanceProtocol.capabilities()).getAsJsonObject();
        assertEquals(2,capabilities.get("protocolVersion").getAsInt());
        assertEquals(java.util.Set.of("CAPE"),capabilities.getAsJsonObject("catalog").keySet());
        assertEquals(10,capabilities.getAsJsonObject("catalog").getAsJsonArray("CAPE").size());
        assertFalse(capabilities.has("motions"));
        String valid=AppearanceProtocol.JSON.toJson(AppearanceProtocol.empty());
        assertFalse(valid.contains("motion"));
        for(var cape:io.github.velowgaw.velow.modules.CosmeticCatalog.all()) {
            var appearance=new AppearanceProtocol.Appearance(AppearanceProtocol.VERSION,Map.of(Slot.CAPE,cape.id()),4);
            assertEquals(appearance,AppearanceProtocol.read(AppearanceProtocol.JSON.toJson(appearance)));
        }
        for(String removed:new String[]{"crown","halo","banner","phoenix"}) {
            var invalid=AppearanceProtocol.object(valid);invalid.getAsJsonObject("slots").addProperty("CAPE",removed);
            assertThrows(IllegalArgumentException.class,()->AppearanceProtocol.read(invalid.toString()));
            assertEquals(400,raw("PUT","/v1/appearance",invalid.toString(),"alice").status());
        }
        for(String removedSlot:new String[]{"HEAD","BACK","WINGS"}) {
            var invalid=AppearanceProtocol.object(valid);invalid.getAsJsonObject("slots").addProperty(removedSlot,"");
            assertThrows(IllegalArgumentException.class,()->AppearanceProtocol.read(invalid.toString()));
            assertEquals(400,raw("PUT","/v1/appearance",invalid.toString(),"alice").status());
        }
        var motion=AppearanceProtocol.object(valid);motion.addProperty("motion","FULL");
        assertThrows(IllegalArgumentException.class,()->AppearanceProtocol.read(motion.toString()));
        assertEquals(400,raw("PUT","/v1/appearance",motion.toString(),"alice").status());
        var legacy=AppearanceProtocol.object(valid);legacy.addProperty("protocolVersion",1);legacy.addProperty("motion","REDUCED");
        for(String removedSlot:new String[]{"HEAD","BACK","WINGS"})legacy.getAsJsonObject("slots").addProperty(removedSlot,"");
        assertThrows(IllegalArgumentException.class,()->AppearanceProtocol.read(legacy.toString()));
        assertEquals(400,raw("PUT","/v1/appearance",legacy.toString(),"alice").status());
        assertEquals(AppearanceProtocol.empty(),client("alice").own());
    }
    @Test void introspectionRequiresActiveCorrectIssuerAudienceClientExpiryAndScopes() throws Exception {
        for(String token:new String[]{"inactive","wrong-issuer","wrong-audience","wrong-client","expired"})
            assertEquals(401,raw("GET","/v1/appearance",null,token).status());
        assertEquals(403,raw("PUT","/v1/appearance",AppearanceProtocol.JSON.toJson(AppearanceProtocol.empty()),"read-only").status());
        assertEquals(200,raw("GET","/v1/appearance",null,"read-only").status());
        assertEquals(401,raw("GET","/v1/appearance",null,null).status());
        assertTrue(oidc.introspections>0);assertTrue(oidc.correctCredentials);
    }
    @Test void opaqueHandlesExpireRevokeAndNeverExposeAccountOrServerIdentity() throws Exception {
        var alice=client("alice");var handles=new ArrayList<AppearanceProtocol.Handle>();
        for(int i=0;i<4;i++)handles.add(alice.publish());
        assertEquals(429,raw("POST","/v1/handles","","alice").status());
        var handle=handles.get(0);var response=raw("GET","/v1/handles/"+handle.handle(),null,null);
        assertEquals(200,response.status());assertFalse(response.body().contains("alice"));assertFalse(response.body().contains("serverAddress"));
        var presence=AppearanceProtocol.readPresence(response.body());assertEquals(AppearanceProtocol.empty(),presence.appearance());
        assertEquals(404,raw("DELETE","/v1/handles/"+handle.handle(),null,"bob").status());
        alice.revoke(handle.handle());assertEquals(404,raw("GET","/v1/handles/"+handle.handle(),null,null).status());
        alice.logout();for(var item:handles)assertEquals(404,raw("GET","/v1/handles/"+item.handle(),null,null).status());
        handle=alice.publish();clock.advance(301);assertEquals(404,raw("GET","/v1/handles/"+handle.handle(),null,null).status());
    }
    @Test void deviceFlowEnforcesIntervalsSlowDownAndExplicitBrowserApproval() throws Exception {
        oidc.errors.add("authorization_pending");oidc.errors.add("slow_down");
        try(var login=new DeviceLogin(config,http,clock)) {
            int before=oidc.requests;assertEquals(DeviceLogin.State.IDLE,login.state());assertEquals(before,oidc.requests);
            var authorization=login.start();assertEquals("ABCD-EFGH",authorization.userCode());assertTrue(authorization.verificationUriComplete().getQuery().contains("user_code="));
            assertEquals(DeviceLogin.State.AWAITING_USER,login.poll());assertEquals(0,oidc.polls);
            clock.advance(1);assertEquals(DeviceLogin.State.PENDING,login.poll());
            clock.advance(1);assertEquals(DeviceLogin.State.SLOW_DOWN,login.poll());
            clock.advance(1);assertEquals(DeviceLogin.State.SLOW_DOWN,login.poll());assertEquals(2,oidc.polls);
            clock.advance(5);assertEquals(DeviceLogin.State.COMPLETE,login.poll());assertEquals("alice",login.tokens().accessToken());
            assertFalse(login.tokens().toString().contains("alice"));assertEquals("alice",login.refresh().accessToken());
            login.logout();assertNull(login.tokens());assertEquals(2,oidc.revocations);
        }
    }
    @Test void deviceFlowExpiresCancelsAndDeniesWithoutRetainingTokens() throws Exception {
        try(var login=new DeviceLogin(config,http,clock)) {
            login.start();clock.advance(301);assertEquals(DeviceLogin.State.EXPIRED,login.poll());assertEquals(0,oidc.polls);
            login.start();login.cancel();clock.advance(1);assertEquals(DeviceLogin.State.CANCELLED,login.poll());assertNull(login.tokens());
            oidc.errors.add("access_denied");login.start();clock.advance(1);assertEquals(DeviceLogin.State.DENIED,login.poll());assertNull(login.tokens());
        }
    }
    @Test void trustedIssuerAndBoundedResponsesFailClosed() throws Exception {
        oidc.wrongDiscoveryIssuer=true;
        try(var login=new DeviceLogin(config,http,clock)) { assertThrows(IOException.class,login::start);assertEquals(DeviceLogin.State.FAILED,login.state()); }
        assertThrows(IllegalArgumentException.class,()->new OnlineConfig(URI.create("http://example.invalid"),oidc.issuer(),"velow-client","velow-appearance",true));
        assertThrows(IOException.class,()->OnlineHttp.send(http,OnlineHttp.request(URI.create(oidc.origin()+"/oversized")).GET().build()));
        assertThrows(IOException.class,()->OnlineHttp.send(http,OnlineHttp.request(URI.create(oidc.origin()+"/redirect")).GET().build()));
    }
    @Test void publicEndpointIsRateBoundedAndRejectsQueries() throws Exception {
        assertEquals(400,raw("GET","/v1/capabilities?serverAddress=private",null,null).status());
        for(int i=0;i<119;i++)assertEquals(200,raw("GET","/v1/capabilities",null,null).status());
        assertEquals(429,raw("GET","/v1/capabilities",null,null).status());
    }
    OnlineHttp.Reply raw(String method,String path,String body,String token) throws Exception {
        var request=OnlineHttp.request(URI.create(config.service()+path));if(token!=null)request.header("Authorization","Bearer "+token);
        if(body!=null)request.header("Content-Type","application/json");
        return OnlineHttp.send(http,request.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build());
    }
    static final class MutableClock extends Clock {
        Instant now=Instant.parse("2027-01-02T00:00:00Z");
        void advance(long seconds) { now=now.plusSeconds(seconds); }
        public ZoneId getZone() { return ZoneId.of("UTC"); }
        public Clock withZone(ZoneId zone) { return this; }
        public Instant instant() { return now; }
    }
    static final class StubOidc implements AutoCloseable {
        final HttpServer server;final MutableClock clock;final Queue<String> errors=new ArrayDeque<>();
        volatile int requests,polls,revocations,introspections;volatile boolean correctCredentials=true,wrongDiscoveryIssuer;
        StubOidc(MutableClock clock) throws IOException { this.clock=clock;server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),8);server.createContext("/",this::handle); }
        void start() { server.start(); }
        String origin() { return "http://127.0.0.1:"+server.getAddress().getPort(); }
        URI issuer() { return URI.create(origin()+"/issuer"); }
        public void close() { server.stop(0); }
        void handle(HttpExchange exchange) throws IOException {
            try(exchange) {
                requests++;String path=exchange.getRequestURI().getPath();Object body;int status=200;
                if(path.endsWith("openid-configuration"))body=Map.of("issuer",wrongDiscoveryIssuer?origin()+"/other":issuer().toString(),"device_authorization_endpoint",issuer()+"/device",
                        "token_endpoint",issuer()+"/token","introspection_endpoint",issuer()+"/introspect","revocation_endpoint",issuer()+"/revoke");
                else if(path.equals("/issuer/device"))body=Map.of("device_code","private-device-code","user_code","ABCD-EFGH","verification_uri",origin()+"/verify",
                        "verification_uri_complete",origin()+"/verify?user_code=ABCD-EFGH","expires_in",300,"interval",1);
                else if(path.equals("/issuer/token")) {
                    var values=form(exchange);if(values.get("grant_type").equals("urn:ietf:params:oauth:grant-type:device_code"))polls++;
                    String error=errors.poll();if(error!=null) { status=400;body=Map.of("error",error); }
                    else body=Map.of("access_token","alice","token_type","Bearer","refresh_token","refresh-alice","expires_in",300);
                } else if(path.equals("/issuer/introspect")) {
                    introspections++;correctCredentials&="Basic c2VydmljZTpzZWNyZXQ=".equals(exchange.getRequestHeaders().getFirst("Authorization"));
                    String token=form(exchange).get("token");
                    body=Map.of("active",!token.equals("inactive"),"iss",token.equals("wrong-issuer")?origin()+"/wrong":issuer().toString(),
                            "aud",token.equals("wrong-audience")?"wrong":"velow-appearance","client_id",token.equals("wrong-client")?"wrong":"velow-client",
                            "exp",clock.instant().getEpochSecond()+(token.equals("expired")?-1:3600),"sub",token,
                            "scope",token.equals("read-only")?"openid appearance.read":"openid appearance.read appearance.write");
                } else if(path.equals("/issuer/revoke")) { revocations++;form(exchange);body=Map.of(); }
                else if(path.equals("/oversized"))body="x".repeat(9000);
                else if(path.equals("/redirect")) { exchange.getResponseHeaders().set("Location",origin()+"/issuer/token");status=302;body=Map.of(); }
                else { status=404;body=Map.of("error","not_found"); }
                byte[] bytes=AppearanceProtocol.JSON.toJson(body).getBytes(StandardCharsets.UTF_8);exchange.getResponseHeaders().set("Content-Type","application/json");
                exchange.sendResponseHeaders(status,bytes.length);exchange.getResponseBody().write(bytes);
            }
        }
        static Map<String,String> form(HttpExchange exchange) throws IOException {
            String body=new String(exchange.getRequestBody().readNBytes(8193),StandardCharsets.UTF_8);var values=new HashMap<String,String>();
            for(String pair:body.split("&")) { String[] part=pair.split("=",2);values.put(URLDecoder.decode(part[0],StandardCharsets.UTF_8),part.length==2?URLDecoder.decode(part[1],StandardCharsets.UTF_8):""); }
            return values;
        }
    }
}
