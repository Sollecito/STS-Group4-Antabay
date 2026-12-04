import java.awt.*;
import javax.swing.*;  

public class QueueStatusPage extends Page {

    
    private JLabel      numberLabel;
    private JLabel      messageLabel;
    private JTextField  trackField;
    private RoundedButton cancelButton;
    private String      trackedNumber = "";     
    private String      lastSeenBooked = "";    

    private JLabel doneValue, nowValue, nextValue, upcomingValue;

    
    public QueueStatusPage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Queue Status", "Follow your turn in real time.");

        body.add(buildMyCard(), BorderLayout.NORTH);
        body.add(buildProgressCard(), BorderLayout.CENTER);
    }

    
    private RoundedPanel buildMyCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(20, 0));

        
        JPanel left = Ui.clear(new GridLayout(3, 1, 0, 2));
        left.add(Ui.label("YOUR QUEUE NUMBER", 13, true, Palette.MUTED));
        numberLabel = Ui.label("---", 44, true, Palette.GREEN);
        left.add(numberLabel);
        messageLabel = Ui.label(" ", 15, true, Palette.BLACK);
        left.add(messageLabel);

        
        trackField = Ui.field();
        trackField.setColumns(10);
        RoundedButton trackButton = Ui.primaryButton("Track");
        cancelButton = Ui.secondaryButton("Cancel my booking");
        JPanel right = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(Ui.label("Track another number:", 13, false, Palette.MUTED));
        right.add(trackField);
        right.add(trackButton);

        JPanel actions = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.add(cancelButton);
        JPanel controls = Ui.clear(new GridLayout(2, 1, 0, 8));
        controls.add(right);
        controls.add(actions);

        trackButton.addActionListener(e -> {
            trackedNumber = trackField.getText().trim().toUpperCase();
            refresh();
        });
        cancelButton.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(gui,
                    "Cancel your latest waiting booking?", "Cancel booking",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                gui.showMessage(controller.cancelMyBooking());
            }
        });

        card.add(left, BorderLayout.CENTER);
        card.add(Ui.centered(controls), BorderLayout.EAST);
        return card;
    }

    
    private RoundedPanel buildProgressCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 14));
        card.add(Ui.label("Queue progress", 18, true, Palette.BLACK), BorderLayout.NORTH);

        doneValue     = new JLabel();
        nowValue      = new JLabel();
        nextValue     = new JLabel();
        upcomingValue = new JLabel();

        JPanel steps = Ui.clear(new GridLayout(1, 4, 14, 0));
        steps.add(step("Done",          doneValue,     false));
        steps.add(step("Now attending", nowValue,      true));      
        steps.add(step("Next",          nextValue,     false));
        steps.add(step("Upcoming",      upcomingValue, false));

        card.add(Ui.centered(steps), BorderLayout.CENTER);
        return card;
    }

    
    private RoundedPanel step(String caption, JLabel valueLabel, boolean highlighted) {
        Color background = highlighted ? Palette.GREEN : Palette.BACKGROUND;
        Color textColor  = highlighted ? Palette.WHITE : Palette.BLACK;

        RoundedPanel box = new RoundedPanel(background, 22);
        box.setLayout(new GridLayout(2, 1, 0, 4));
        box.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        box.setPreferredSize(new Dimension(170, 100));

        JLabel captionLabel = Ui.label(caption, 13, true, highlighted ? Palette.WHITE : Palette.MUTED);
        captionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(Palette.font(Font.BOLD, 30));
        valueLabel.setForeground(textColor);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        box.add(captionLabel);
        box.add(valueLabel);
        return box;
    }

    
    @Override
    public void refresh() {
        
        String booked = controller.getLastQueueNumber();
        if (!booked.equals(lastSeenBooked)) {
            lastSeenBooked = booked;
            trackedNumber = "";
            trackField.setText("");
        }

        String shown = trackedNumber.isEmpty() ? booked : trackedNumber;
        numberLabel.setText(shown.isEmpty() ? "---" : shown);
        messageLabel.setText(describeQueue(shown));
        cancelButton.setEnabled(controller.canCancelMyBooking());

        doneValue.setText(controller.getLastFinishedNumber());
        nowValue.setText(controller.getNowServingNumber());
        nextValue.setText(controller.getUpcomingNumber(0));
        upcomingValue.setText(controller.getUpcomingNumber(1));
    }
}
