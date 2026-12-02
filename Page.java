import javax.swing.*;
import java.awt.*;


                                                                
                                                               
                                                                                        
                                                                                   
                                                                    
                                                                                      
                                                         
                                                                                   
                                                                                      
 
public abstract class Page extends JPanel {

    
    protected AntabayController controller;   
    protected AntabayGUI        gui;
    protected JPanel            body;         

    
    public Page(AntabayController controller, AntabayGUI gui, String title, String subtitle) {
        this.controller = controller;
        this.gui        = gui;

        setLayout(new BorderLayout(0, 18));
        setBackground(Palette.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel header = Ui.clear(new GridLayout(2, 1, 0, 2));
        header.add(Ui.label(title, 28, true, Palette.BLACK));
        header.add(Ui.label(subtitle, 14, false, Palette.MUTED));
        add(header, BorderLayout.NORTH);

        body = Ui.clear(new BorderLayout(0, 18));
        add(body, BorderLayout.CENTER);
    }

    
    public abstract void refresh();

    
    
    protected String describeQueue(String queueNumber) {
        if (queueNumber.isEmpty()) {
            return "Book an appointment to get your queue number.";
        }
        if (controller.isBeingServed(queueNumber)) {
            return "It's your turn! Please go to the counter.";
        }
        int ahead = controller.getAheadOf(queueNumber);
        if (ahead == -1) {
            return "Not in the queue anymore (served, skipped or cancelled).";
        }
        if (ahead == 0) {
            return "Your turn is near! Please prepare. (about "
                    + controller.getWaitMinutesOf(queueNumber) + " min)";
        }
        return ahead + " ahead of you, about " + controller.getWaitMinutesOf(queueNumber) + " min";
    }
}
