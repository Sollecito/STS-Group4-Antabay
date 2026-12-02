import javax.swing.*;
import java.awt.*;


                                                              
                                                               
                                                                            
 
public class AnnouncementsPage extends Page {

    private JPanel     rows;           
    private JTextField titleField;
    private JTextField messageField;

    public AnnouncementsPage(AntabayController controller, AntabayGUI gui) {
        super(controller, gui, "Announcements", "Updates from the health center.");

        
        rows = Ui.clear(new GridLayout(0, 1, 0, 12));
        JPanel top = Ui.clear(new BorderLayout());
        top.add(rows, BorderLayout.NORTH);
        body.add(Ui.scroll(top), BorderLayout.CENTER);

        
        body.add(buildForm(), BorderLayout.SOUTH);
    }

    private RoundedPanel buildForm() {
        RoundedPanel card = Ui.card();
        card.setLayout(new BorderLayout(12, 10));
        card.add(Ui.label("Post an announcement (staff only)", 16, true, Palette.BLACK), BorderLayout.NORTH);

        titleField   = Ui.field();
        messageField = Ui.field();
        RoundedButton postButton = Ui.primaryButton("Post");

        JPanel fields = Ui.clear(new GridLayout(1, 2, 12, 0));
        fields.add(titleField);
        fields.add(messageField);
        titleField.putClientProperty("JTextField.placeholderText", "Title");
        messageField.putClientProperty("JTextField.placeholderText", "Message");

        JPanel labels = Ui.clear(new GridLayout(1, 2, 12, 0));
        labels.add(Ui.label("Title", 12, true, Palette.MUTED));
        labels.add(Ui.label("Message", 12, true, Palette.MUTED));

        JPanel middle = Ui.clear(new BorderLayout(0, 4));
        middle.add(labels, BorderLayout.NORTH);
        middle.add(fields, BorderLayout.CENTER);

        card.add(middle, BorderLayout.CENTER);
        card.add(postButton, BorderLayout.EAST);

        postButton.addActionListener(e -> {
            if (gui.requireStaff()) {                       
                gui.showMessage(controller.postAnnouncement(titleField.getText(), messageField.getText()));
                titleField.setText("");
                messageField.setText("");
            }
        });
        return card;
    }

    @Override
    public void refresh() {
        rows.removeAll();

        if (controller.getAnnouncementCount() == 0) {
            rows.add(Ui.label("No announcements yet.", 14, false, Palette.MUTED));
        }

        for (int i = 0; i < controller.getAnnouncementCount(); i++) {
            Announcement a = controller.getAnnouncementAt(i);

            RoundedPanel card = Ui.card();
            card.setLayout(new BorderLayout(16, 0));

            JPanel text = Ui.clear(new GridLayout(3, 1, 0, 2));
            text.add(Ui.label(a.getTitle(), 17, true, Palette.BLACK));
            text.add(Ui.label(a.getContent(), 14, false, Palette.BLACK));
            text.add(Ui.label("Posted " + a.getDatePosted(), 12, false, Palette.MUTED));

            RoundedButton deleteButton = Ui.secondaryButton("Delete");

            
            final int index = i;
            deleteButton.addActionListener(e -> {
                if (gui.requireStaff()) {
                    gui.showMessage(controller.deleteAnnouncement(index));
                }
            });

            card.add(text, BorderLayout.CENTER);
            card.add(Ui.centered(deleteButton), BorderLayout.EAST);
            rows.add(card);
        }
        rows.revalidate();
        rows.repaint();
    }
}
