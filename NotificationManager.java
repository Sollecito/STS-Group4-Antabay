import java.time.LocalTime;


public class NotificationManager {

    private static final String TEXTBEE_CALL_NEXT_MESSAGE =
            "ANTABAY! Your queue turn is approaching. Kindly prepare for your scheduled service.";
    
    private SmsGateway gateway   = new SimulatedGateway();   
    private String   lastMessage = "";
    private String[] log         = new String[8];   
    private int      logCount    = 0;

    
    public boolean sendNextInLineSMS(Patient patient, String queueNumber) {
        String message = "Queue " + queueNumber + ": You are NEXT in line. Please get ready.";
        boolean logOnly = gateway instanceof TextBeeGateway;
        return send(patient.getPhoneDisplay(), message, message, !logOnly);
    }

    public boolean sendCalledSMS(Patient patient, String queueNumber) {
        String logMessage = "Queue " + queueNumber + ": You are being called now. Please go to the counter.";
        String outgoingMessage = gateway instanceof TextBeeGateway
                ? TEXTBEE_CALL_NEXT_MESSAGE : logMessage;
        return send(patient.getPhoneDisplay(), logMessage, outgoingMessage, true);
    }

    public boolean sendHeadsUpSMS(Patient patient, int spotsAway, int estMinutes) {
        String message = "Heads up! You are " + spotsAway + " spots away (about "
                + estMinutes + " minutes).";
        boolean logOnly = gateway instanceof TextBeeGateway;
        return send(patient.getPhoneDisplay(), message, message, !logOnly);
    }

   
    
    
    private boolean send(String phone, String message) {
        return send(phone, message, message, true);
    }

    private boolean send(String phone, String logMessage, String outgoingMessage, boolean deliver) {
        boolean ok = !deliver || gateway.send(phone, outgoingMessage);
        String status = !deliver ? "[LOG ONLY] "
                : (!ok ? "[NOT SENT] " : (gateway instanceof TextBeeGateway ? "[TEXTBEE SENT] " : ""));
        lastMessage = "To " + phone + ": " + logMessage;
        String error = deliver && !ok ? gateway.getLastError() : "";
        addToLog(LocalTime.now().withNano(0) + "  " + status + lastMessage
                + (error.isEmpty() ? "" : "\n" + error));
        return deliver && ok;
    }

    
    public void       setGateway(SmsGateway gateway) { this.gateway = gateway; }
    public SmsGateway getGateway()                   { return gateway; }
    public String     getGatewayName()               { return gateway.getName(); }
    public String     getLastError()                  { return gateway.getLastError(); }

    public boolean sendTest(String phone) {
        return send(phone, "Test message from ANTABAY.");
    }

    
    
    
    private void addToLog(String entry) {
        int last = Math.min(logCount, log.length - 1);
        for (int i = last; i > 0; i--) {
            log[i] = log[i - 1];
        }
        log[0] = entry;
        if (logCount < log.length) {
            logCount++;
        }
    }

    
    public String[] getLog() {
        String[] copy = new String[logCount];
        for (int i = 0; i < logCount; i++) {
            copy[i] = log[i];
        }
        return copy;
    }

    public String getLastMessage() { return lastMessage; }
}
