import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class TextBeeGateway implements SmsGateway {

    private static final String ENDPOINT = "https://api.textbee.dev/api/v1/gateway/send-sms";

    private final String apiKey;
    private final HttpClient client;
    private String lastError = "";

    public TextBeeGateway(String apiKey) {
        this.apiKey = apiKey;
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public String getName() {
        return "TextBee (live SMS to demo contact)";
    }

    @Override
    public String getRecipient(String phone) {
        return DemoConfig.CONTACT_NUMBER;
    }

    public boolean send(String phone, String message) {
        lastError = "";
        String recipient = getRecipient(phone);
        if (recipient.startsWith("09")) {
            recipient = "+63" + recipient.substring(1);
        }
        String jsonBody = "{\"recipients\": [\"" + recipient + "\"], \"message\": \""
                + escape(message) + "\"}";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("x-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            int code = response.statusCode();
            if (code < 200 || code >= 300) {
                lastError = "TextBee rejected the message (HTTP " + code + ").";
                return false;
            }
            return true;
        } catch (IOException e) {
            lastError = "Could not connect to TextBee: " + e.getClass().getSimpleName() + ".";
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            lastError = "TextBee request was interrupted.";
            return false;
        } catch (IllegalArgumentException e) {
            lastError = "Check the TextBee API key and connection settings.";
            return false;
        }
    }

    @Override
    public String getLastError() {
        return lastError;
    }

    private String escape(String text) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            switch (character) {
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.toString();
    }
}
