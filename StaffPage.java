import javax.swing.*;
import java.awt.*;

public class StaffPage extends Page {

    
    private JPasswordField pinField;
    private RoundedButton loginButton;
    private RoundedButton logoutButton;
    private JLabel         loginStatus;
    private JLabel         servingLabel;
    private DefaultListModel<String> waitingModel;   
    private JTextArea                smsArea;        

    
    public StaffPage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Staff Panel", "Call patients, skip no-shows and watch the SMS alerts.");

        body.add(buildLoginCard(), BorderLayout.NORTH);

        JPanel lists = Ui.clear(new GridLayout(1, 2, 16, 0));
        waitingModel = new DefaultListModel<String>();
        lists.add(buildListCard("Waiting list", waitingModel));
        lists.add(buildSmsCard());
        body.add(lists, BorderLayout.CENTER);

        body.add(buildButtonCard(), BorderLayout.SOUTH);
    }

    
    private RoundedPanel buildLoginCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(14, 0));

        pinField = new JPasswordField(8);
        Ui.styleField(pinField);                      
        loginButton = Ui.primaryButton("Login");
        logoutButton = Ui.secondaryButton("Logout");
        logoutButton.setVisible(false);
        loginStatus  = Ui.label("Not logged in", 14, true, Palette.MUTED);
        servingLabel = Ui.label(" ", 16, true, Palette.GREEN);

        JPanel loginRow = Ui.clear(new FlowLayout(FlowLayout.LEFT, 10, 0));
        loginRow.add(Ui.label("Staff PIN:", 14, true, Palette.BLACK));
        loginRow.add(pinField);
        loginRow.add(loginButton);
        loginRow.add(logoutButton);
        loginRow.add(loginStatus);

        card.add(loginRow, BorderLayout.WEST);
        card.add(servingLabel, BorderLayout.EAST);

        loginButton.addActionListener(e -> {
            boolean ok = controller.staffLogin(new String(pinField.getPassword()));
            gui.setStaffLoggedIn(ok);
            pinField.setText("");
            gui.showMessage(ok ? "Staff login successful." : "Wrong PIN.");
        });
        logoutButton.addActionListener(e -> {
            gui.setStaffLoggedIn(false);
            gui.showMessage("Staff logged out.");
        });
        return card;
    }

    
    private RoundedPanel buildListCard(String title, DefaultListModel<String> model) {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Ui.label(title, 17, true, Palette.BLACK), BorderLayout.NORTH);

        JList<String> list = new JList<String>(model);
        list.setFont(Palette.font(Font.PLAIN, 14));
        list.setOpaque(false);
        list.setSelectionBackground(Palette.MINT);
        list.setSelectionForeground(Palette.BLACK);
        card.add(Ui.scroll(list), BorderLayout.CENTER);
        return card;
    }

    
    private RoundedPanel buildSmsCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Ui.label("SMS delivery log", 17, true, Palette.BLACK), BorderLayout.NORTH);

        smsArea = new JTextArea();
        smsArea.setEditable(false);
        smsArea.setLineWrap(true);          
        smsArea.setWrapStyleWord(true);     
        smsArea.setOpaque(false);
        smsArea.setFont(Palette.font(Font.PLAIN, 14));
        card.add(Ui.scroll(smsArea), BorderLayout.CENTER);
        return card;
    }

    
    private RoundedPanel buildButtonCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        RoundedButton callNext = Ui.primaryButton("Call Next");
        RoundedButton skip     = Ui.secondaryButton("Skip (No-show)");
        RoundedButton sample   = Ui.secondaryButton("Load Sample Data");
        RoundedButton reset    = Ui.secondaryButton("Reset Demo");
        RoundedButton board    = Ui.secondaryButton("Open Display Board");
        card.add(callNext);
        card.add(skip);
        card.add(sample);
        card.add(reset);
        card.add(board);

        
        callNext.addActionListener(e -> { if (gui.requireStaff()) { gui.showMessage(controller.callNext()); } });
        skip.addActionListener(e     -> { if (gui.requireStaff()) { gui.showMessage(controller.skipCurrent()); } });
        sample.addActionListener(e   -> { if (gui.requireStaff()) { gui.showMessage(controller.loadSample()); } });
        reset.addActionListener(e    -> { if (gui.requireStaff()) { gui.showMessage(controller.resetDemo()); } });
        board.addActionListener(e    -> gui.openDisplayBoard());
        return card;
    }

    
    @Override
    public void refresh() {
        servingLabel.setText("Now serving: " + controller.getNowServing());
        loginStatus.setText(gui.isStaffLoggedIn() ? "Logged in" : "Not logged in");
        loginStatus.setForeground(gui.isStaffLoggedIn() ? Palette.GREEN : Palette.MUTED);
        loginButton.setVisible(!gui.isStaffLoggedIn());
        logoutButton.setVisible(gui.isStaffLoggedIn());

        waitingModel.clear();
        String[] waiting = controller.getWaitingLines();
        for (int i = 0; i < waiting.length; i++) {
            waitingModel.addElement(waiting[i]);
        }

        String[] log = controller.getSmsLog();
        smsArea.setText(String.join("\n\n", log));      
        smsArea.setCaretPosition(0);                      
    }
}
