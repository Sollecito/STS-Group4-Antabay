
                                  
                                                               
                                                        
                                                                                  
                                                                                
                                            
                                                                                
                                                                 
                                                             
 
public class ServiceType {

    
    
    public static final ServiceType GENERAL     = new ServiceType("General Consultation", 'A');
    public static final ServiceType VACCINATION = new ServiceType("Vaccination",          'B');
    public static final ServiceType MATERNAL    = new ServiceType("Maternal Care",        'C');

    
    public static final ServiceType[] ALL = { GENERAL, VACCINATION, MATERNAL };

    
    private String name;
    private char   code;

    
    private ServiceType(String name, char code) {
        this.name = name;
        this.code = code;
    }

    
    public String getName() { return name; }
    public char   getCode() { return code; }

    
    
    
    
    public String toString() { return name; }
}
