import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;






















public class TelegramGateway implements SmsGateway {

    
    private static final String DEFAULT_API = "https://api.telegram.org";

    private String     token;
    private String     defaultChatId;       
    private String     apiUrl;
    private HttpClient client;

    private HashMap<String, String> links = new HashMap<String, String>();   
    private long   nextOffset = 0;          
    private String lastChatId = "";         

    
    public TelegramGateway(String token, String defaultChatId) {
        this(token, defaultChatId, DEFAULT_API);
    }

    
    public TelegramGateway(String token, String defaultChatId, String apiUrl) {
        this.token         = token;
        this.defaultChatId = (defaultChatId == null) ? "" : defaultChatId.trim();
        this.apiUrl        = apiUrl;
        this.client        = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public String getName() {
        return "Telegram bot (needs internet), " + links.size() + " linked"
                + (defaultChatId.isEmpty() ? "" : ", demo chat set");
    }

    public int    getLinkedCount() { return links.size(); }
    public String getLastChatId()  { return lastChatId; }

    
    
    

    
    public boolean send(String phone, String message) {
        String key    = normalize(phone);
        String chatId = (key == null) ? null : links.get(key);     

        if (chatId == null) {                                      
            refreshLinks();
            chatId = (key == null) ? null : links.get(key);
        }

        String text = message;
        if (chatId == null) {                                      
            chatId = defaultChatId;
            text   = "[for " + phone + "] " + message;             
        }

        if (chatId.isEmpty()) {
            System.out.println("[Telegram] no chat linked for " + phone);
            return false;
        }
        return sendToChat(chatId, text);
    }

    private boolean sendToChat(String chatId, String text) {
        String body = "{\"chat_id\":\"" + escape(chatId) + "\",\"text\":\"" + escape(text) + "\"}";
        String answer = call("sendMessage", body);
        return answer != null && answer.contains("\"ok\":true");
    }

    
    
    

    
    
    
    
    public int refreshLinks() {
        String answer = call("getUpdates", "{\"offset\":" + nextOffset + ",\"timeout\":0}");
        if (answer == null) {
            return -1;
        }

        int newLinks = 0;
        Pattern idPattern   = Pattern.compile("^\\s*(\\d+)");
        Pattern chatPattern = Pattern.compile("\"chat\":\\{\"id\":(-?\\d+)");
        Pattern textPattern = Pattern.compile("\"text\":\"((?:[^\"\\\\]|\\\\.)*)\"");

        
        String[] parts = answer.split("\"update_id\":");
        for (int i = 1; i < parts.length; i++) {                   
            String part = parts[i];

            Matcher id = idPattern.matcher(part);
            if (id.find()) {
                long updateId = Long.parseLong(id.group(1));
                if (updateId + 1 > nextOffset) {
                    nextOffset = updateId + 1;                     
                }
            }

            Matcher chat = chatPattern.matcher(part);
            Matcher text = textPattern.matcher(part);
            if (!chat.find() || !text.find()) {
                continue;                                          
            }

            String chatId = chat.group(1);
            lastChatId = chatId;

            String phone = normalize(text.group(1));
            if (phone != null) {
                links.put(phone, chatId);                          
                newLinks++;
                sendToChat(chatId, "Linked! You will get your Antabay queue alerts here (" + phone + ").");
            } else {
                sendToChat(chatId, "Welcome to Antabay. Please send your phone number (09XXXXXXXXX) "
                        + "to receive your queue alerts here.");
            }
        }
        return newLinks;
    }

    
    
    

    
    
    
    private String call(String method, String jsonBody) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "/bot" + token + "/" + method))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.out.println("[Telegram] " + method + " answered HTTP " + response.statusCode());
                return null;
            }
            return response.body();

        } catch (Exception e) {
            
            System.out.println("[Telegram error] " + e.getClass().getSimpleName());
            return null;
        }
    }

    
    
    
    private String normalize(String text) {
        String digits = text.replaceAll("[^0-9]", "");             
        if (digits.length() == 12 && digits.startsWith("63")) {
            digits = "0" + digits.substring(2);
        } else if (digits.length() == 10 && digits.startsWith("9")) {
            digits = "0" + digits;
        }
        if (digits.length() == 11 && digits.startsWith("09")) {
            return digits;
        }
        return null;
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r");
    }
}
