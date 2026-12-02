import java.time.LocalDate;
import java.time.LocalTime;


                             
                                                               
                                                                                        
                                                                                
                                                                        
                                                                          
                                                                           
 
public class Appointment {

    
    
    
    public static final String WAITING   = "Waiting";
    public static final String SERVING   = "Serving";
    public static final String DONE      = "Done";
    public static final String SKIPPED   = "Skipped";
    public static final String CANCELLED = "Cancelled";

    
    private int         id;
    private Patient     patient;       
    private ServiceType service;       
    private String      queueNumber;   
    private String      status;
    private LocalDate   date;          
    private LocalTime   time;

    
    
    public Appointment(int id, Patient patient, ServiceType service, String queueNumber) {
        this.id          = id;
        this.patient     = patient;
        this.service     = service;
        this.queueNumber = queueNumber;
        this.status      = WAITING;
        this.date        = LocalDate.now();
        this.time        = LocalTime.now().withNano(0);
    }

    
    public int         getId()          { return id; }
    public Patient     getPatient()     { return patient; }
    public ServiceType getService()     { return service; }
    public String      getQueueNumber() { return queueNumber; }
    public String      getStatus()      { return status; }
    public LocalDate   getDate()        { return date; }
    public LocalTime   getTime()        { return time; }

    
    public void setStatus(String status) { this.status = status; }

    
    public String toString() {
        return queueNumber + " | " + patient.getName() + " | " + service.getName() + " | " + status;
    }
}
