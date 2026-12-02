import java.time.LocalTime;


                                         
                                                               
                                                                        
                                                                                 
                                                                                   
                                        
                                                                                    
                                                                               
                                                                     
 
public class NotificationManager {

    
    private String   senderName  = "ANTABAY";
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
        lastMessage = "To " + phone + ": " + message;
        System.out.println("[SMS from " + senderName + "] " + lastMessage);
        addToLog(LocalTime.now().withNano(0) + "  " + lastMessage);
        return true;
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
