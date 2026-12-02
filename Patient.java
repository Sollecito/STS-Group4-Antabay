
                         
                                                               
                                                       
                                                                           
                                                                    
                                                                            
                                                                               
                                
                                                                                       
 
public class Patient {

    
    private int    id;
    private String name;
    private long   phone;      

    
    public Patient(int id, String name, long phone) {
        this.id    = id;
        this.name  = name;
        this.phone = phone;
    }

    
    public int    getId()    { return id; }
    public String getName()  { return name; }
    public long   getPhone() { return phone; }

    
    public String getPhoneDisplay() {
        return "0" + phone;
    }
}
