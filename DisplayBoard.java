import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


                                                                           
                                                               
                                                                        
                                                                                   
                                                                                     
                                     
  
                                                                                     
 
public class DisplayBoard extends JFrame {

    
    private AntabayController controller;
    private JLabel servingLabel;
    private JLabel nameLabel;
    private JLabel next1, next2, next3;
    private JLabel newsLabel;
    private Timer  timer;

    
    public DisplayBoard(AntabayController controller) {
        this.controller = controller;

        setTitle("ANTABAY - Display Board");
        setSize(920, 620);
        setLocation(80, 60);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);   

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Palette.DARK);
        root.setBorder(BorderFactory.createEmptyBorder(26, 34, 26, 34));
        setContentPane(root);

        
        JPanel title = Ui.clear(new GridLayout(2, 1));
        title.add(Ui.label("ANTABAY", 34, true, Palette.WHITE));
        title.add(Ui.label("Digital Queue - Barangay Health Center", 15, false, Palette.MINT));
        root.add(title, BorderLayout.NORTH);

        
        RoundedPanel big = new RoundedPanel(Palette.GREEN, 36);
        big.setLayout(new GridLayout(3, 1, 0, 0));
        big.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        servingLabel = Ui.label("---", 120, true, Palette.WHITE);
        nameLabel    = Ui.label(" ", 22, false, Palette.WHITE);
        JLabel caption = Ui.label("NOW SERVING", 22, true, Palette.WHITE);
        caption.setHorizontalAlignment(SwingConstants.CENTER);
        servingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        big.add(caption);
        big.add(servingLabel);
        big.add(nameLabel);
        root.add(big, BorderLayout.CENTER);

        
        JPanel bottom = Ui.clear(new BorderLayout(0, 16));
        next1 = new JLabel();
        next2 = new JLabel();
        next3 = new JLabel();
        JPanel nextRow = Ui.clear(new GridLayout(1, 3, 16, 0));
        nextRow.add(nextBox("NEXT", next1));
        nextRow.add(nextBox("THEN", next2));
        nextRow.add(nextBox("AFTER", next3));
        bottom.add(nextRow, BorderLayout.CENTER);

        newsLabel = Ui.label(" ", 15, false, Palette.MINT);
        bottom.add(newsLabel, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        
        timer = new Timer(1000, e -> refresh());
        timer.start();

        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                timer.stop();
            }
        });

        refresh();
    }

    
    private RoundedPanel nextBox(String caption, JLabel valueLabel) {
        RoundedPanel box = new RoundedPanel(Palette.TEAL, 26);
        box.setLayout(new GridLayout(2, 1));
        box.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel captionLabel = Ui.label(caption, 14, true, Palette.WHITE);
        captionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(Palette.font(Font.BOLD, 40));
        valueLabel.setForeground(Palette.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        box.add(captionLabel);
        box.add(valueLabel);
        return box;
    }

    
    public void refresh() {
        servingLabel.setText(controller.getNowServingNumber());

        Appointment current = controller.getCurrentAppointment();
        nameLabel.setText(current == null ? "Please wait for your number" : current.getService().getName());

        next1.setText(controller.getUpcomingNumber(0));
        next2.setText(controller.getUpcomingNumber(1));
        next3.setText(controller.getUpcomingNumber(2));

        if (controller.getAnnouncementCount() > 0) {
            Announcement latest = controller.getAnnouncementAt(0);     
            newsLabel.setText("Announcement: " + latest.getTitle());
        } else {
            newsLabel.setText(" ");
        }
    }
}
