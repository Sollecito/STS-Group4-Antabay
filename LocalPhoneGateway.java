import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;

















public class LocalPhoneGateway implements SmsGateway {

    
    private String     baseUrl;     
    private String     username;
    private String     password;
    private HttpClient client;

    
    public LocalPhoneGateway(String baseUrl, String username, String password) {
        String url = baseUrl.trim();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);        
        }
        this.baseUrl  = url;
        this.username = username;
        this.password = password;
        this.client   = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))       
                .build();
    }

    public String getName() {
        return "Phone gateway (" + baseUrl + ")";
    }

    
    public boolean send(String phone, String message) {
        try {
            String body = "{\"textMessage\":{\"text\":\"" + escape(message)
                    + "\"},\"phoneNumbers\":[\"" + toInternational(phone) + "\"]}";

            
            String login = username + ":" + password;
            String auth  = "Basic " + Base64.getEncoder()
                    .encodeToString(login.getBytes(StandardCharsets.UTF_8));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/message"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("Authorization", auth)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            int code = response.statusCode();                
            return code >= 200 && code < 300;

        } catch (Exception e) {                              
            System.out.println("[SMS gateway error] " + e.getMessage());
            return false;
        }
    }

    
    
    private String toInternational(String phone) {
        if (phone.startsWith("0")) {
            return "+63" + phone.substring(1);
        }
        return phone;
    }

    
    private String escape(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n");
    }
}
