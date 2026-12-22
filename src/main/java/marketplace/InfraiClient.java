package marketplace;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class InfraiClient {
    public static final String BASE_URL = "https://api.infrai.cc";
    private final String apiKey;
    private final HttpClient http;

    public InfraiClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.apiKey = apiKey;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public String getValue(String flagKey, String userId) throws IOException, InterruptedException {
        return get("/v1/flags/get_value/" + encode(flagKey) + "?user_id=" + encode(userId));
    }

    public String getUser(String userId) throws IOException, InterruptedException {
        return get("/v1/auth/user/get/" + encode(userId));
    }

    private String get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();
        if (!body.contains("\"ok\":true")) {
            throw new IllegalStateException("Infrai request rejected: " + error(body));
        }
        if (response.statusCode() >= 500) throw new IOException("Infrai transport status " + response.statusCode());
        return body;
    }

    private static String error(String body) {
        int start = body.indexOf("\"error\"");
        return start >= 0 ? body.substring(start, Math.min(body.length(), start + 180)) : body;
    }

    private static String encode(String value) {
        return value.replace("%", "%25").replace(" ", "%20").replace("/", "%2F");
    }
}
