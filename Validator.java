
                              
                                                               
                                                                                 
                                                         
                                                                                  
 
public class Validator {

    
    public static boolean isValidChoice(int value, int min, int max) {
        return value >= min && value <= max;
    }

    
    public static boolean isValidPhone(long phone) {
        return phone >= 8000000000L && phone <= 9999999999L;
    }

    
    
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }
}
