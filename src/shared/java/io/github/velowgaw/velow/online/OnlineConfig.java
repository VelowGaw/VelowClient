package io.github.velowgaw.velow.online;

import java.net.URI;
import java.util.Objects;

/** Explicit trusted configuration. Constructing configuration or clients performs no network I/O. */
public record OnlineConfig(URI service,URI issuer,String clientId,String audience,boolean allowLoopbackHttp) {
    public OnlineConfig {
        requireEndpoint(service,allowLoopbackHttp);requireEndpoint(issuer,allowLoopbackHttp);
        issuer=URI.create(trim(issuer.toString()));service=URI.create(trim(service.toString()));
        if(clientId==null || !clientId.matches("[A-Za-z0-9._-]{1,128}") || audience==null || !audience.matches("[A-Za-z0-9._:/-]{1,128}"))
            throw new IllegalArgumentException("Client ID and audience required");
    }
    public URI discovery() { return URI.create(issuer+"/.well-known/openid-configuration"); }
    public URI servicePath(String path) {
        if(!path.startsWith("/v1/"))throw new IllegalArgumentException("Unexpected API path");
        return URI.create(service+path);
    }
    public URI issuerEndpoint(String value) {
        URI endpoint=URI.create(value);
        if(endpoint.getFragment()!=null)throw new IllegalArgumentException("Endpoint fragment is not allowed");
        int query=value.indexOf('?');
        URI withoutQuery=URI.create(query<0?value:value.substring(0,query));requireEndpoint(withoutQuery,allowLoopbackHttp);
        if(!sameOrigin(issuer,endpoint))throw new IllegalArgumentException("Issuer endpoint changed origin");
        return endpoint;
    }
    public static void requireEndpoint(URI uri,boolean allowLoopbackHttp) {
        Objects.requireNonNull(uri);
        String host=uri.getHost();
        boolean local="127.0.0.1".equals(host) || "localhost".equals(host) || "[::1]".equals(host) || "::1".equals(host);
        if(host==null || uri.getUserInfo()!=null || uri.getQuery()!=null || uri.getFragment()!=null
                || !("https".equals(uri.getScheme()) || allowLoopbackHttp && local && "http".equals(uri.getScheme())))
            throw new IllegalArgumentException("Trusted HTTPS endpoint required");
    }
    private static boolean sameOrigin(URI a,URI b) {
        return a.getScheme().equalsIgnoreCase(b.getScheme()) && a.getHost().equalsIgnoreCase(b.getHost()) && port(a)==port(b);
    }
    private static int port(URI uri) { return uri.getPort()<0?("https".equals(uri.getScheme())?443:80):uri.getPort(); }
    private static String trim(String value) { return value.endsWith("/")?value.substring(0,value.length()-1):value; }
}
