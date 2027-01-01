package io.github.velowgaw.velow.online;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/** Bounded HTTP with redirects disabled; callers choose their explicit trusted endpoints. */
public final class OnlineHttp {
    public record Reply(int status,String body) {}
    private OnlineHttp() {}
    public static HttpClient client() {
        return HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NEVER).build();
    }
    public static HttpRequest.Builder request(URI uri) {
        return HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15)).header("Accept","application/json");
    }
    public static String form(Map<String,String> fields) {
        return fields.entrySet().stream().map(e->encode(e.getKey())+"="+encode(e.getValue())).collect(Collectors.joining("&"));
    }
    private static String encode(String value) { return URLEncoder.encode(value,StandardCharsets.UTF_8); }
    public static Reply send(HttpClient client,HttpRequest request) throws IOException,InterruptedException {
        var pending=client.sendAsync(request,info->new LimitedBody());
        try {
            var response=pending.get(15,TimeUnit.SECONDS);
            if(response.statusCode()>=300 && response.statusCode()<400)throw new IOException("Online redirects are not allowed");
            return new Reply(response.statusCode(),new String(response.body(),StandardCharsets.UTF_8));
        } catch(TimeoutException e) { pending.cancel(true);throw new IOException("Online response timed out",e); }
        catch(InterruptedException e) { pending.cancel(true);Thread.currentThread().interrupt();throw e; }
        catch(ExecutionException e) { throw new IOException("Online request failed",e.getCause()); }
    }
    private static final class LimitedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final CompletableFuture<byte[]> result=new CompletableFuture<>();
        private final ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        private Flow.Subscription subscription;
        public CompletionStage<byte[]> getBody() { return result; }
        public void onSubscribe(Flow.Subscription value) { subscription=value;value.request(1); }
        public void onNext(List<ByteBuffer> chunks) {
            for(ByteBuffer chunk:chunks) {
                if(chunk.remaining()>AppearanceProtocol.MAX_BODY-bytes.size()) {
                    subscription.cancel();result.completeExceptionally(new IOException("Online response too large"));return;
                }
                byte[] data=new byte[chunk.remaining()];chunk.get(data);bytes.writeBytes(data);
            }
            subscription.request(1);
        }
        public void onError(Throwable failure) { result.completeExceptionally(failure); }
        public void onComplete() { result.complete(bytes.toByteArray()); }
    }
}
