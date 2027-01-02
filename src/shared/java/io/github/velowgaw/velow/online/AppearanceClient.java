package io.github.velowgaw.velow.online;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.util.Objects;
import java.util.function.Supplier;

/** Explicit opt-in calls only. A temporary service handle never authenticates a Minecraft entity. */
public final class AppearanceClient {
    private final OnlineConfig config;
    private final HttpClient http;
    private final Supplier<String> accessToken;
    public AppearanceClient(OnlineConfig config,Supplier<String> accessToken) { this(config,accessToken,OnlineHttp.client()); }
    public AppearanceClient(OnlineConfig config,Supplier<String> accessToken,HttpClient http) {
        this.config=Objects.requireNonNull(config);this.accessToken=Objects.requireNonNull(accessToken);this.http=Objects.requireNonNull(http);
    }
    public AppearanceProtocol.Appearance own() throws IOException,InterruptedException {
        return AppearanceProtocol.read(send("GET","/v1/appearance",null,true,200));
    }
    public AppearanceProtocol.Appearance save(AppearanceProtocol.Appearance selection) throws IOException,InterruptedException {
        return AppearanceProtocol.read(send("PUT","/v1/appearance",AppearanceProtocol.JSON.toJson(selection),true,200));
    }
    public AppearanceProtocol.Handle publish() throws IOException,InterruptedException {
        return AppearanceProtocol.readHandle(send("POST","/v1/handles","",true,201));
    }
    public AppearanceProtocol.Presence resolve(String handle) throws IOException,InterruptedException {
        validHandle(handle);return AppearanceProtocol.readPresence(send("GET","/v1/handles/"+handle,null,false,200));
    }
    public void revoke(String handle) throws IOException,InterruptedException {
        validHandle(handle);send("DELETE","/v1/handles/"+handle,null,true,204);
    }
    /** Revoke temporary appearances, then call DeviceLogin.logout() to revoke issuer tokens. */
    public void logout() throws IOException,InterruptedException { send("POST","/v1/logout","",true,204); }
    private String send(String method,String path,String body,boolean authenticated,int expected) throws IOException,InterruptedException {
        var request=OnlineHttp.request(config.servicePath(path));
        if(authenticated) {
            String token=accessToken.get();
            if(token==null || token.isEmpty() || token.length()>8192 || token.indexOf('\r')>=0 || token.indexOf('\n')>=0)
                throw new IllegalStateException("Login required");
            request.header("Authorization","Bearer "+token);
        }
        if(body!=null)request.header("Content-Type","application/json");
        request.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body));
        var reply=OnlineHttp.send(http,request.build());
        if(reply.status()!=expected)throw new IOException("Appearance request failed: HTTP "+reply.status());
        return reply.body();
    }
    private static void validHandle(String handle) { new AppearanceProtocol.Handle(handle,1); }
}
