import javax.swing.*;
import java.awt.*;


                                           
                                                               
                                                                                     
                                                                                    
 
public class BookPage extends Page {

    
    private JTextField nameField;
    private JTextField phoneField;
    private JComboBox<ServiceType> serviceBox;   
    private JLabel slotsLabel;

    
    public BookPage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Book Appointment", "Get your queue number without waiting in line.");

        JPanel row = Ui.clear(new GridLayout(1, 2, 16, 0));
        row.add(buildForm());
        row.add(buildInfoCard());
        body.add(row, BorderLayout.NORTH);      
    }

    
    private RoundedPanel buildForm() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        nameField  = Ui.field();
        phoneField = Ui.field();
        serviceBox = new JComboBox<ServiceType>(ServiceType.ALL);    
        serviceBox.setFont(Palette.font(Font.PLAIN, 14));
        serviceBox.setBackground(Palette.WHITE);
        slotsLabel = Ui.label(" ", 13, true, Palette.GREEN);

        RoundedButton bookButton = Ui.primaryButton("Get Queue Number");

        addRow(card, "Full name", nameField);
        addRow(card, "Phone number (09XXXXXXXXX)", phoneField);
        addRow(card, "Service", serviceBox);
        slotsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(slotsLabel);
        card.add(Box.createVerticalStrut(16));
        bookButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(bookButton);

        
        serviceBox.addActionListener(e -> refresh());

        
        bookButton.addActionListener(e -> {
            String result = controller.bookAppointment(
                    nameField.getText(),
                    phoneField.getText(),
                    (ServiceType) serviceBox.getSelectedItem());   
            gui.showMessage(result);

            if (result.startsWith("Your queue number")) {          
                nameField.setText("");
                phoneField.setText("");
                gui.showPage(AntabayGUI.STATUS);
            }
        });
        return card;
    }

    
    private void addRow(JPanel card, String caption, JComponent input) {
        JLabel label = Ui.label(caption, 13, true, Palette.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));   
        card.add(label);
        card.add(Box.createVerticalStrut(4));
        card.add(input);
        card.add(Box.createVerticalStrut(14));
    }

    
    private RoundedPanel buildInfoCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = Ui.label("Good to know", 18, true, Palette.BLACK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        String[] tips = {
            "You get an SMS when you are next in line (simulated in this demo).",
            "Slots are limited each day for every service.",
            "Use your queue number to check your status any time.",
            "You can cancel your queue number if you cannot come."
        };
        for (int i = 0; i < tips.length; i++) {
            
            JLabel tip = Ui.label("<html><body style='width:260px'>\u2022 " + tips[i] + "</body></html>",
                    14, false, Palette.BLACK);
            tip.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(tip);
            card.add(Box.createVerticalStrut(10));
        }
        return card;
    }

    
    @Override
    public void refresh() {
        ServiceType chosen = (ServiceType) serviceBox.getSelectedItem();
        slotsLabel.setText("Slots left today for " + chosen.getName() + ": "
                + controller.slotsLeft(chosen));
    }
}
