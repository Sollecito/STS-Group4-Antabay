import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;


                                        
                                                               
                                                                                    
                                                                                
                                                                                  
                                                           
 
public class RoundedButton extends JButton {

    
    private Color normal;
    private Color hover;

    
    public RoundedButton(String text, Color normal, Color hover, Color textColor) {
        super(text);
        this.normal = normal;
        this.hover  = hover;

        setForeground(textColor);
        setFont(Palette.font(java.awt.Font.BOLD, 14));
        setContentAreaFilled(false);      
        setFocusPainted(false);           
        setBorderPainted(false);          
        setOpaque(false);
        setRolloverEnabled(true);         
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));   
    }

    
    public void setColors(Color normal, Color hover, Color textColor) {
        this.normal = normal;
        this.hover  = hover;
        setForeground(textColor);
        repaint();
    }

    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(getModel().isRollover() ? hover : normal);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
        g2.dispose();

        super.paintComponent(g);          
    }
}
