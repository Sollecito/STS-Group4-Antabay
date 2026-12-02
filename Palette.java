import java.awt.Color;
import java.awt.Font;


                                                   
                                                               
                                                                                   
                                                                 
                                                                                       
                                           
                                                                               
 
public class Palette {

    
    public static final Color WHITE = new Color(0xFFFFFF);
    public static final Color MINT  = new Color(0x9CCCBC);   
    public static final Color TEAL  = new Color(0x51988A);   
    public static final Color GREEN = new Color(0x29987F);   
    public static final Color BLACK = new Color(0x000000);   

    
    public static final Color DARK       = new Color(0x1E5A50);  
    public static final Color DARK_HOVER = new Color(0x2A6E62);  
    public static final Color BACKGROUND = new Color(0xF2F8F6);  
    public static final Color BORDER     = new Color(0xD5E6E0);  
    public static final Color MUTED      = new Color(0x5B6B67);  
    public static final Color WARNING    = new Color(0xF4D9A6);  
    public static final Color GRAY       = new Color(0xDDE5E2);  

    
    
    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);     
    }
}
