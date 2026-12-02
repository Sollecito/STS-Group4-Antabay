import javax.swing.*;
import java.awt.*;


                                                          
                                                               
                                                                              
                                                                               
 
public class SchedulePage extends Page {

    private JPanel rows;     

    public SchedulePage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Schedule", "Services, opening hours and available slots (Monday to Friday).");

        rows = Ui.clear(new GridLayout(0, 1, 0, 12));
        JPanel top = Ui.clear(new BorderLayout());
        top.add(rows, BorderLayout.NORTH);
        body.add(Ui.scroll(top), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        rows.removeAll();

        
        for (int i = 0; i < controller.getScheduleCount(); i++) {
            Schedule schedule = controller.getScheduleAt(i);
            int left = controller.slotsLeft(schedule.getService());

            RoundedPanel card = Ui.card();
            card.setLayout(new BorderLayout(20, 0));

            
            JLabel hours = Ui.label(schedule.getOpenTime() + " - " + schedule.getCloseTime(),
                    20, true, Palette.GREEN);
            hours.setPreferredSize(new Dimension(150, 20));

            
            JPanel info = Ui.clear(new GridLayout(2, 1));
            info.add(Ui.label(schedule.getService().getName(), 18, true, Palette.BLACK));
            info.add(Ui.label("Maximum " + schedule.getDailyCap() + " patients per day",
                    13, false, Palette.MUTED));

            
            JProgressBar bar = new JProgressBar(0, schedule.getDailyCap());
            bar.setValue(left);
            bar.setForeground(Palette.GREEN);
            bar.setBackground(Palette.MINT);
            bar.setBorderPainted(false);
            bar.setPreferredSize(new Dimension(220, 12));

            JPanel slots = Ui.clear(new GridLayout(2, 1, 0, 6));
            slots.add(Ui.label("Slots left: " + left + " / " + schedule.getDailyCap(),
                    14, true, Palette.BLACK));
            slots.add(bar);

            card.add(hours, BorderLayout.WEST);
            card.add(info, BorderLayout.CENTER);
            card.add(Ui.centered(slots), BorderLayout.EAST);
            rows.add(card);
        }
        rows.revalidate();
        rows.repaint();
    }
}
