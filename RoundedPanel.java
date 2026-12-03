import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;









public class RoundedPanel extends JPanel {

    
    private Color fill;
    private Color borderColor = null;   
    private int   radius;               

    
    public RoundedPanel(Color fill, int radius) {
        this.fill   = fill;
        this.radius = radius;
        setOpaque(false);               
    }

    public void setFill(Color fill)        { this.fill = fill; repaint(); }
    public void setBorderColor(Color c)    { this.borderColor = c; repaint(); }

    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();                      
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);                   

        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }

        g2.dispose();                                                  
        super.paintComponent(g);
    }
}
