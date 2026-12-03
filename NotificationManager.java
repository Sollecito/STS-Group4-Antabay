import java.time.LocalTime;











public class NotificationManager {

    
    private SmsGateway gateway   = new SimulatedGateway();   
    private String   lastMessage = "";
    private String[] log         = new String[8];   
    private int      logCount    = 0;

    
    public boolean sendNextInLineSMS(Patient patient, String queueNumber) {
        String message = "Queue " + queueNumber + ": You are NEXT in line. Please get ready.";
        return send(patient.getPhoneDisplay(), message);
    }

    public boolean sendHeadsUpSMS(Patient patient, int spotsAway, int estMinutes) {
        String message = "Heads up! You are " + spotsAway + " spots away (about "
                + estMinutes + " minutes).";
        return send(patient.getPhoneDisplay(), message);
    }

    
    
    private boolean send(String phone, String message) {
        boolean ok = gateway.send(phone, message);
        lastMessage = "To " + phone + ": " + message;
        addToLog(LocalTime.now().withNano(0) + "  " + (ok ? "" : "[NOT SENT] ") + lastMessage);
        return ok;
    }

    
    public void       setGateway(SmsGateway gateway) { this.gateway = gateway; }
    public SmsGateway getGateway()                   { return gateway; }
    public String     getGatewayName()               { return gateway.getName(); }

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
