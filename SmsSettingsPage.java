import javax.swing.*;
import java.awt.*;














public class SmsSettingsPage extends Page {

    
    private static final String[] MODES = {
        "Simulated (safe demo)",
        "Phone on LAN (Android gateway app)",
        "TextBee (third-party, needs internet)",
        "Telegram bot (free, needs internet)"
    };

    private static final String[] HELP = {
        "Nothing real is sent. Every alert appears in the SMS log on the Staff Panel, and in the "
            + "console. Best choice for the presentation: it always works.",

        "1. Android phone with a SIM that has load.<br>"
            + "2. Install the free open-source app \"SMS Gateway for Android\".<br>"
            + "3. In the app turn on Local Server and tap Offline to start it.<br>"
            + "4. Type the address, username and password the app shows.<br>"
            + "5. Phone and computer must be on the SAME network (router or hotspot; a plain switch has no Wi-Fi).<br>"
            + "6. Send a test SMS to your own number.",

        "1. Follow TextBee's own setup: install their app on an Android phone with a SIM and register it.<br>"
            + "2. Create an API key in your TextBee account and paste it here.<br>"
            + "3. Send a test SMS to your own number.<br>"
            + "The SMS goes through TextBee's servers, so the computer needs internet and TextBee is a "
            + "third party (check its limits and prices).<br>"
            + "<b>Never share or upload your API key.</b> If it was shared, create a new one.",

        "1. In Telegram open @BotFather, send /newbot and copy the bot token.<br>"
            + "2. Paste the token here and press Use this mode.<br>"
            + "3. Each patient opens your bot and sends their phone number (09XXXXXXXXX).<br>"
            + "4. Press Check Telegram links: Antabay learns who is who and replies \"Linked\".<br>"
            + "5. Alerts now reach the right patient.<br>"
            + "<b>Demo chat ID (optional):</b> alerts for numbers nobody linked go to this chat, so you can "
            + "still see them on a real phone while presenting with sample patients.<br>"
            + "Links are lost when the program closes. <b>Never share your bot token.</b>"
    };

    
    private JLabel         modeLabel;
    private JComboBox<String> modeBox;
    private CardLayout     fieldCards;
    private JPanel         fieldPanel;
    private JLabel         helpLabel;

    private JTextField     phoneUrlField, phoneUserField;
    private JPasswordField phonePasswordField;
    private JPasswordField textBeeKeyField;
    private JTextField     textBeeAppField;
    private JPasswordField telegramTokenField;
    private JTextField     telegramChatField;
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
        fieldPanel.add(buildPhoneFields(),     MODES[1]);
        fieldPanel.add(buildTextBeeFields(),   MODES[2]);
        fieldPanel.add(buildTelegramFields(),  MODES[3]);
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(fieldPanel);

        
        RoundedButton useButton = Ui.primaryButton("Use this mode");
        useButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(useButton);
        card.add(Box.createVerticalStrut(18));

        testField = Ui.field();
        Ui.addRow(card, "Send a test message to this number (09XXXXXXXXX)", testField);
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

    private JPanel buildPhoneFields() {
        JPanel box = newFieldBox();
        phoneUrlField      = Ui.field();
        phoneUserField     = Ui.field();
        phonePasswordField = new JPasswordField();
        Ui.styleField(phonePasswordField);
        Ui.addRow(box, "Phone address (example: http://192.168.1.20:8080)", phoneUrlField);
        Ui.addRow(box, "Username (shown in the app)", phoneUserField);
        Ui.addRow(box, "Password (shown in the app)", phonePasswordField);
        return box;
    }

    private JPanel buildTextBeeFields() {
        JPanel box = newFieldBox();
        textBeeKeyField = new JPasswordField();
        Ui.styleField(textBeeKeyField);
        textBeeAppField = Ui.field();
        textBeeAppField.setText("Antabay");
        Ui.addRow(box, "TextBee API key (kept in memory only)", textBeeKeyField);
        Ui.addRow(box, "App name (added at the start of each SMS)", textBeeAppField);
        return box;
    }

    private JPanel buildTelegramFields() {
        JPanel box = newFieldBox();
        telegramTokenField = new JPasswordField();
        Ui.styleField(telegramTokenField);
        telegramChatField = Ui.field();
        Ui.addRow(box, "Bot token from @BotFather (kept in memory only)", telegramTokenField);
        Ui.addRow(box, "Demo chat ID (optional)", telegramChatField);

        RoundedButton linkButton = Ui.secondaryButton("Check Telegram links");
        linkButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(linkButton);
        box.add(Box.createVerticalStrut(14));

        linkButton.addActionListener(e -> {
            if (gui.requireStaff()) {
                gui.showMessage(controller.checkTelegramLinks());
            }
        });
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
        switch (modeBox.getSelectedIndex()) {
            case 1:
                return controller.usePhoneGateway(phoneUrlField.getText(), phoneUserField.getText(),
                        new String(phonePasswordField.getPassword()));
            case 2:
                return controller.useTextBeeGateway(new String(textBeeKeyField.getPassword()),
                        textBeeAppField.getText());
            case 3:
                return controller.useTelegramGateway(new String(telegramTokenField.getPassword()),
                        telegramChatField.getText());
            default:
                return controller.useSimulatedGateway();
        }
    }

    
    @Override
    public void refresh() {
        modeLabel.setText("Current mode: " + controller.getGatewayName());
    }
}
