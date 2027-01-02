package io.github.velowgaw.velow.online;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/** RFC 8628 browser/device login. Tokens remain in memory; no custom passwords or JWT validation. */
public final class DeviceLogin implements AutoCloseable {
    public enum State { IDLE,AWAITING_USER,PENDING,SLOW_DOWN,COMPLETE,DENIED,EXPIRED,CANCELLED,FAILED }
    public record Authorization(URI verificationUri,URI verificationUriComplete,String userCode,Instant expiresAt) {}
    public record Tokens(String accessToken,String refreshToken,Instant expiresAt) {
        public Tokens {
            if(accessToken==null || accessToken.isEmpty() || accessToken.length()>8192
                    || refreshToken!=null && refreshToken.length()>8192 || expiresAt==null)
                throw new IllegalArgumentException("Invalid token response");
        }
        @Override public String toString() { return "Tokens[redacted, expiresAt="+expiresAt+"]"; }
    }
    private final OnlineConfig config;
    private final HttpClient http;
    private final Clock clock;
    private State state=State.IDLE;
    private URI deviceEndpoint,tokenEndpoint,revocationEndpoint;
    private String deviceCode;
    private Authorization authorization;
    private Tokens tokens;
    private Instant nextPoll;
    private long interval;
    public DeviceLogin(OnlineConfig config) { this(config,OnlineHttp.client(),Clock.systemUTC()); }
    public DeviceLogin(OnlineConfig config,HttpClient http,Clock clock) {
        this.config=java.util.Objects.requireNonNull(config);this.http=java.util.Objects.requireNonNull(http);this.clock=java.util.Objects.requireNonNull(clock);
    }
    public synchronized State state() { return state; }
    public synchronized Authorization authorization() { return authorization; }
    public synchronized Tokens tokens() { return tokens; }
    public synchronized Authorization start() throws IOException,InterruptedException {
        cancel();state=State.IDLE;
        try {
            discover();
            var reply=post(deviceEndpoint,Map.of("client_id",config.clientId(),"scope","openid appearance.read appearance.write"));
            if(reply.status()!=200)throw new IOException("Device authorization failed: HTTP "+reply.status());
            var data=AppearanceProtocol.object(reply.body());
            deviceCode=nonempty(data,"device_code",4096);
            String userCode=nonempty(data,"user_code",128);
            URI verification=config.issuerEndpoint(nonempty(data,"verification_uri",2048));
            URI complete=data.has("verification_uri_complete")?config.issuerEndpoint(nonempty(data,"verification_uri_complete",4096)):null;
            long lifetime=positive(data,"expires_in",1800);
            interval=data.has("interval")?positive(data,"interval",120):5;
            authorization=new Authorization(verification,complete,userCode,clock.instant().plusSeconds(lifetime));
            nextPoll=clock.instant().plusSeconds(interval);state=State.AWAITING_USER;return authorization;
        } catch(IOException|InterruptedException|RuntimeException failure) { fail();throw failure; }
    }
    /** The UI may call often; the class enforces the issuer's polling interval and never sleeps. */
    public synchronized State poll() throws IOException,InterruptedException {
        if(state!=State.AWAITING_USER && state!=State.PENDING && state!=State.SLOW_DOWN)return state;
        if(!clock.instant().isBefore(authorization.expiresAt())) { deviceCode=null;return state=State.EXPIRED; }
        if(clock.instant().isBefore(nextPoll))return state;
        try {
            var reply=post(tokenEndpoint,Map.of("client_id",config.clientId(),"device_code",deviceCode,
                    "grant_type","urn:ietf:params:oauth:grant-type:device_code"));
            var data=AppearanceProtocol.object(reply.body());
            if(reply.status()==200) {
                tokens=readTokens(data,null);deviceCode=null;return state=State.COMPLETE;
            }
            String error=nonempty(data,"error",128);
            switch(error) {
                case "authorization_pending" -> state=State.PENDING;
                case "slow_down" -> { interval=Math.min(300,interval+5);state=State.SLOW_DOWN; }
                case "access_denied" -> { deviceCode=null;return state=State.DENIED; }
                case "expired_token" -> { deviceCode=null;return state=State.EXPIRED; }
                default -> throw new IOException("Device authorization rejected: "+error);
            }
            nextPoll=clock.instant().plusSeconds(interval);return state;
        } catch(IOException|RuntimeException failure) { fail();throw failure; }
        catch(InterruptedException failure) { Thread.currentThread().interrupt();fail();throw failure; }
    }
    public synchronized Tokens refresh() throws IOException,InterruptedException {
        if(tokens==null || tokens.refreshToken()==null)throw new IllegalStateException("No refresh token");
        var reply=post(tokenEndpoint,Map.of("client_id",config.clientId(),"grant_type","refresh_token","refresh_token",tokens.refreshToken()));
        if(reply.status()!=200) { fail();throw new IOException("Token refresh rejected"); }
        tokens=readTokens(AppearanceProtocol.object(reply.body()),tokens.refreshToken());state=State.COMPLETE;return tokens;
    }
    /** Revoke through the issuer's standard endpoint; memory is cleared even when offline. */
    public synchronized void logout() throws IOException,InterruptedException {
        Tokens previous=tokens;cancel();
        if(previous==null || revocationEndpoint==null)return;
        IOException failure=null;
        for(String token:new String[]{previous.refreshToken(),previous.accessToken()}) {
            if(token==null)continue;
            try {
                var reply=post(revocationEndpoint,Map.of("client_id",config.clientId(),"token",token));
                if(reply.status()!=200)throw new IOException("Issuer revocation rejected");
            } catch(IOException e) { failure=e; }
        }
        if(failure!=null)throw failure;
    }
    public synchronized void cancel() { deviceCode=null;authorization=null;tokens=null;nextPoll=null;state=State.CANCELLED; }
    @Override public void close() { cancel(); }
    private void fail() { deviceCode=null;tokens=null;state=State.FAILED; }
    private void discover() throws IOException,InterruptedException {
        var reply=OnlineHttp.send(http,OnlineHttp.request(config.discovery()).GET().build());
        if(reply.status()!=200)throw new IOException("OIDC discovery failed");
        var data=AppearanceProtocol.object(reply.body());
        if(!config.issuer().toString().equals(nonempty(data,"issuer",2048)))throw new IOException("OIDC issuer mismatch");
        deviceEndpoint=config.issuerEndpoint(nonempty(data,"device_authorization_endpoint",2048));
        tokenEndpoint=config.issuerEndpoint(nonempty(data,"token_endpoint",2048));
        revocationEndpoint=data.has("revocation_endpoint")?config.issuerEndpoint(nonempty(data,"revocation_endpoint",2048)):null;
    }
    private Tokens readTokens(JsonObject data,String previousRefresh) {
        if(!"Bearer".equalsIgnoreCase(nonempty(data,"token_type",32)))throw new IllegalArgumentException("Bearer token required");
        return new Tokens(nonempty(data,"access_token",8192),data.has("refresh_token")?nonempty(data,"refresh_token",8192):previousRefresh,
                clock.instant().plusSeconds(positive(data,"expires_in",86400)));
    }
    private OnlineHttp.Reply post(URI endpoint,Map<String,String> values) throws IOException,InterruptedException {
        return OnlineHttp.send(http,OnlineHttp.request(endpoint).header("Content-Type","application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(OnlineHttp.form(values))).build());
    }
    private static String nonempty(JsonObject data,String key,int max) {
        String value=AppearanceProtocol.string(data,key,max);
        if(value.isEmpty())throw new IllegalArgumentException("Missing "+key);
        return value;
    }
    private static long positive(JsonObject data,String key,long max) {
        long value=AppearanceProtocol.integer(data,key);
        if(value<1 || value>max)throw new IllegalArgumentException("Invalid "+key);
        return value;
    }
}
