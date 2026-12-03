import javax.swing.*;
import java.awt.*;









public class Ui {

    
    public static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(Palette.font(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    
    
    public static JPanel clear(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    
    public static RoundedPanel card() {
        RoundedPanel card = new RoundedPanel(Palette.WHITE, 24);
        card.setBorderColor(Palette.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return card;
    }

    
    public static JPanel centered(Component c) {
        JPanel wrap = clear(new GridBagLayout());     
        wrap.add(c);
        return wrap;
    }

    
    public static JScrollPane scroll(Component c) {
        JScrollPane scroll = new JScrollPane(c);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    
    public static RoundedPanel badge(String text, Color background, Color textColor) {
        RoundedPanel badge = new RoundedPanel(background, 20);
        badge.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 3));
        badge.add(label(text, 12, true, textColor));
        return badge;
    }

    
    public static RoundedPanel statusBadge(String status) {
        if (status.equals(Appointment.SERVING))   { return badge(status, Palette.GREEN,   Palette.WHITE); }
        if (status.equals(Appointment.DONE))      { return badge(status, Palette.TEAL,    Palette.WHITE); }
        if (status.equals(Appointment.SKIPPED))   { return badge(status, Palette.WARNING, Palette.BLACK); }
        if (status.equals(Appointment.CANCELLED)) { return badge(status, Palette.GRAY,    Palette.BLACK); }
        return badge(status, Palette.MINT, Palette.BLACK);          
    }

    
    public static void styleField(JTextField field) {
        field.setFont(Palette.font(Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(            
                BorderFactory.createLineBorder(Palette.MINT, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static JTextField field() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    
    public static void addRow(JPanel card, String caption, JComponent input) {
        JLabel label = label(caption, 13, true, Palette.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));   
        card.add(label);
        card.add(Box.createVerticalStrut(4));
        card.add(input);
        card.add(Box.createVerticalStrut(14));
    }

    public static RoundedButton primaryButton(String text) {       
        return new RoundedButton(text, Palette.GREEN, Palette.TEAL, Palette.WHITE);
    }

    public static RoundedButton secondaryButton(String text) {     
        return new RoundedButton(text, Palette.BACKGROUND, Palette.MINT, Palette.BLACK);
    }

    
    
    public static JPanel queueRow(Appointment a) {
        JPanel row = clear(new BorderLayout(14, 0));
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Palette.BORDER),   
                BorderFactory.createEmptyBorder(6, 0, 8, 0)));

        JLabel number = label(a.getQueueNumber(), 20, true, Palette.GREEN);
        number.setPreferredSize(new Dimension(70, 20));

        JPanel info = clear(new GridLayout(2, 1));
        info.add(label(a.getPatient().getName(), 15, true, Palette.BLACK));
        info.add(label(a.getService().getName(), 12, false, Palette.MUTED));

        row.add(number, BorderLayout.WEST);
        row.add(info, BorderLayout.CENTER);
        row.add(centered(statusBadge(a.getStatus())), BorderLayout.EAST);
        return row;
    }
}
