import javax.swing.*;
import java.awt.*;


                                                                                               
                                                               
                                                                                       
                              
                                                                                      
                                                                         
 
public class HomePage extends Page {

    
    private JLabel servingValue;
    private JLabel waitingValue;
    private JLabel servedValue;
    private JLabel slotsValue;
    private JLabel myNumberLabel;
    private JLabel myInfoLabel;
    private JPanel nextRows;          

    
    public HomePage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Overview", "Here is what's happening at the health center today.");

        
        JPanel stats = Ui.clear(new GridLayout(1, 4, 16, 0));
        servingValue = new JLabel();
        waitingValue = new JLabel();
        servedValue  = new JLabel();
        slotsValue   = new JLabel();
        stats.add(statCard("Now serving",  servingValue));
        stats.add(statCard("Waiting",      waitingValue));
        stats.add(statCard("Served today", servedValue));
        stats.add(statCard("Slots left",   slotsValue));
        body.add(stats, BorderLayout.NORTH);

        
        JPanel lower = Ui.clear(new GridLayout(1, 2, 16, 0));
        lower.add(buildNextCard());
        lower.add(buildRightColumn());
        body.add(lower, BorderLayout.CENTER);
    }

    
    private RoundedPanel statCard(String title, JLabel valueLabel) {
        RoundedPanel card = Ui.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));        

        JLabel titleLabel = Ui.label(title, 13, false, Palette.MUTED);
        valueLabel.setFont(Palette.font(Font.BOLD, 34));
        valueLabel.setForeground(Palette.BLACK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));                         
        card.add(valueLabel);
        return card;
    }

    
    private RoundedPanel buildNextCard() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Ui.label("Next in line", 18, true, Palette.BLACK), BorderLayout.NORTH);

        nextRows = Ui.clear(new GridLayout(0, 1, 0, 4));              
        JPanel top = Ui.clear(new BorderLayout());
        top.add(nextRows, BorderLayout.NORTH);                        
        card.add(Ui.scroll(top), BorderLayout.CENTER);
        return card;
    }

    
    private JPanel buildRightColumn() {
        JPanel column = Ui.clear(new GridLayout(2, 1, 0, 16));

        
        RoundedPanel mine = new RoundedPanel(Palette.GREEN, 24);
        mine.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        mine.setLayout(new BoxLayout(mine, BoxLayout.Y_AXIS));
        JLabel caption = Ui.label("YOUR QUEUE NUMBER", 13, true, Palette.WHITE);
        myNumberLabel = Ui.label("---", 46, true, Palette.WHITE);
        myInfoLabel   = Ui.label(" ", 14, false, Palette.WHITE);
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        myNumberLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        myInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mine.add(Box.createVerticalGlue());      
        mine.add(caption);
        mine.add(myNumberLabel);
        mine.add(myInfoLabel);
        mine.add(Box.createVerticalGlue());

        
        RoundedPanel actions = Ui.card();
        actions.setLayout(new GridLayout(4, 1, 0, 8));
        actions.add(Ui.label("Quick actions", 18, true, Palette.BLACK));

        RoundedButton bookButton   = Ui.secondaryButton("Book an appointment");
        RoundedButton statusButton = Ui.secondaryButton("View queue status");
        RoundedButton boardButton  = Ui.secondaryButton("Open display board");
        actions.add(bookButton);
        actions.add(statusButton);
        actions.add(boardButton);

        
        bookButton.addActionListener(e -> gui.showPage(AntabayGUI.BOOK));
        statusButton.addActionListener(e -> gui.showPage(AntabayGUI.STATUS));
        boardButton.addActionListener(e -> gui.openDisplayBoard());

        column.add(mine);
        column.add(actions);
        return column;
    }

    
    @Override
    public void refresh() {
        servingValue.setText(controller.getNowServingNumber());
        waitingValue.setText(String.valueOf(controller.getWaitingCount()));
        servedValue.setText(String.valueOf(controller.getServedToday()));
        slotsValue.setText(String.valueOf(controller.getTotalSlotsLeft()));

        String mine = controller.getLastQueueNumber();
        myNumberLabel.setText(mine.isEmpty() ? "---" : mine);
        myInfoLabel.setText(describeQueue(mine));

        
        nextRows.removeAll();
        Appointment current = controller.getCurrentAppointment();
        if (current != null) {
            nextRows.add(Ui.queueRow(current));
        }
        int shown = Math.min(controller.getWaitingCount(), 5);
        for (int i = 0; i < shown; i++) {
            nextRows.add(Ui.queueRow(controller.getWaitingAt(i)));
        }
        if (current == null && shown == 0) {
            nextRows.add(Ui.label("No one is in the queue yet.", 14, false, Palette.MUTED));
        }
        nextRows.revalidate();       
        nextRows.repaint();          
    }
}
