import javax.swing.*;
import java.awt.*;














public class SmsSettingsPage extends Page {

    
    private static final String[] MODES = {
        "Simulated (safe demo)",
        "TextBee (live SMS to demo contact)"
    };

    private static final String[] HELP = {
        "Nothing real is sent. Queue alerts appear in the SMS delivery log on the Staff Panel and in the "
            + "console. This is the safe option for a demo or presentation.",

        "1. Set up your TextBee account and Android gateway with a SIM and internet access.<br>"
            + "2. Enter your TextBee API key.<br>"
            + "3. Press Use this mode. When staff press Call Next, ANTABAY sends the alert automatically.<br>"
            + "TextBee routes all messages to the configured demo contact. "
            + "Simulation instead logs the sample or entered patient number shown in the app.<br>"
            + "TextBee sends real SMS and may incur charges. Use only a number you control. "
            + "<b>The API key is kept in memory only. If it was shared, revoke it and create a new one.</b>"
    };

    
    private JLabel         modeLabel;
    private JComboBox<String> modeBox;
    private CardLayout     fieldCards;
    private JPanel         fieldPanel;
    private JLabel         helpLabel;

    private JPasswordField textBeeKeyField;
    private JTextField     testField;

    
    public SmsSettingsPage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "SMS Gateway", "Choose how Antabay sends its SMS alerts.");

        JPanel row = Ui.clear(new GridLayout(1, 2, 16, 0));
        row.add(buildSettingsCard());
        row.add(buildHelpCard());
        body.add(row, BorderLayout.NORTH);
    }

    
    private RoundedPanel buildSettingsCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        modeLabel = Ui.label(" ", 14, true, Palette.GREEN);
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(modeLabel);
        card.add(Box.createVerticalStrut(12));

        
        modeBox = new JComboBox<String>(MODES);
        modeBox.setFont(Palette.font(Font.PLAIN, 14));
        modeBox.setBackground(Palette.WHITE);
        Ui.addRow(card, "Mode", modeBox);

        
        fieldCards = new CardLayout();
        fieldPanel = Ui.clear(fieldCards);
        fieldPanel.add(buildSimulatedFields(), MODES[0]);
        fieldPanel.add(buildTextBeeFields(),   MODES[1]);
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(fieldPanel);

        
        RoundedButton useButton = Ui.primaryButton("Use this mode");
        useButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(useButton);
        card.add(Box.createVerticalStrut(18));

        testField = Ui.field();
        testField.setText("09171234567");
        Ui.addRow(card, "Test recipient (TextBee always uses the fixed demo contact)", testField);
        RoundedButton testButton = Ui.secondaryButton("Send test SMS");
        testButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(testButton);

        
        modeBox.addActionListener(e -> showMode());

        useButton.addActionListener(e -> {
            if (gui.requireStaff()) {
                gui.showMessage(applySelectedMode());
            }
        });
        testButton.addActionListener(e -> {
            if (gui.requireStaff()) {
                gui.showMessage(controller.sendTestSms(testField.getText()));
            }
        });
        return card;
    }

    
    private JPanel newFieldBox() {
        JPanel box = Ui.clear(null);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        return box;
    }

    private JPanel buildSimulatedFields() {
        JPanel box = newFieldBox();
        JLabel note = Ui.label("No settings needed.", 14, false, Palette.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(note);
        box.add(Box.createVerticalStrut(14));
        return box;
    }

    private JPanel buildTextBeeFields() {
        JPanel box = newFieldBox();
        textBeeKeyField = new JPasswordField();
        Ui.styleField(textBeeKeyField);
        String apiKey = System.getenv("ANTABAY_TEXTBEE_API_KEY");
        if (apiKey != null) {
            textBeeKeyField.setText(apiKey);
        }
        Ui.addRow(box, "TextBee API key (kept in memory only)", textBeeKeyField);
        return box;
    }

    
    private RoundedPanel buildHelpCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Ui.label("How to set it up", 18, true, Palette.BLACK), BorderLayout.NORTH);

        helpLabel = Ui.label(" ", 14, false, Palette.BLACK);
        helpLabel.setVerticalAlignment(SwingConstants.TOP);
        card.add(helpLabel, BorderLayout.CENTER);

        showMode();                                   
        return card;
    }

    
    private void showMode() {
        int index = modeBox.getSelectedIndex();
        fieldCards.show(fieldPanel, MODES[index]);
        helpLabel.setText("<html><body style='width:300px'>" + HELP[index] + "</body></html>");
    }

    
    private String applySelectedMode() {
        if (modeBox.getSelectedIndex() == 1) {
            return controller.useTextBeeGateway(new String(textBeeKeyField.getPassword()));
        }
        return controller.useSimulatedGateway();
    }

    
    @Override
    public void refresh() {
        modeLabel.setText("Current mode: " + controller.getGatewayName());
    }
}
