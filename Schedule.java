import java.time.LocalTime;


                          
                                                               
                                                                 
                                                                              
                                                               
                                                                          
                                                                
 
public class Schedule {

    
    private ServiceType service;
    private LocalTime   openTime;
    private LocalTime   closeTime;
    private int         dailyCap;      

    
    public Schedule(ServiceType service, LocalTime openTime, LocalTime closeTime, int dailyCap) {
        this.service   = service;
        this.openTime  = openTime;
        this.closeTime = closeTime;
        this.dailyCap  = dailyCap;
    }

    
    public ServiceType getService()   { return service; }
    public LocalTime   getOpenTime()  { return openTime; }
    public LocalTime   getCloseTime() { return closeTime; }
    public int         getDailyCap()  { return dailyCap; }

    
    
    public boolean isOpen(LocalTime now) {
        return !now.isBefore(openTime) && now.isBefore(closeTime);
    }

    
    public String toString() {
        return service.getName() + ": " + openTime + " - " + closeTime
                + " (max " + dailyCap + " per day)";
    }
}
