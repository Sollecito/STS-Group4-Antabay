import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


















public class TextBeeGateway implements SmsGateway {

    
    private static final String DEFAULT_ENDPOINT = "https://api.textbee.dev/api/v1/gateway/send-sms";

    private String     apiKey;
    private String     appName;      
    private String     endpoint;
    private HttpClient client;

    
    public TextBeeGateway(String apiKey, String appName) {
        this(apiKey, appName, DEFAULT_ENDPOINT);       
    }

    
    public TextBeeGateway(String apiKey, String appName, String endpoint) {
        this.apiKey   = apiKey;
        this.appName  = appName;
        this.endpoint = endpoint;
        this.client   = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public String getName() {
        return "TextBee (third-party, needs internet)";
    }

    
    public boolean send(String phone, String message) {
        
        if (phone.startsWith("09")) {
            phone = "+63" + phone.substring(1);
        }

        
        String fullMessage = "[" + appName + "] " + message;

        String jsonBody = "{\"recipients\": [\"" + phone + "\"], \"message\": \""
                + escape(fullMessage) + "\"}";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("x-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            int code = response.statusCode();                   
            return code >= 200 && code < 300;

        } catch (Exception e) {
            
            System.out.println("[TextBee error] " + e.getClass().getSimpleName());
            return false;
        }
    }

    
    private String escape(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r");
    }
}
