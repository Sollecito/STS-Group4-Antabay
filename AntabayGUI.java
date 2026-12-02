import javax.swing.*;
import java.awt.*;


                                                  
                                                               
                                             
                                                                                      
                                                                       
                                                                                   
                                                                                           
                                                                                         
                                                                                   
                                                                                                
  
                                                                                     
                                                                   
 
public class AntabayGUI extends JFrame {

    
    public static final int HOME = 0, BOOK = 1, STATUS = 2, SCHEDULE = 3, ANNOUNCEMENTS = 4, STAFF = 5;

    private static final String[] PAGE_NAMES = {
        "Overview", "Book Appointment", "Queue Status", "Schedule", "Announcements", "Staff Panel"
    };

    
    private AntabayController controller;
    private boolean           staffLoggedIn = false;

    private CardLayout    cards;
    private JPanel        content;           
    private Page[]        pages;
    private RoundedButton[] navButtons;
    private JLabel        staffLabel;
    private DisplayBoard  displayBoard = null;

    
    public AntabayGUI(AntabayController controller) {
        this.controller = controller;

        setTitle("ANTABAY - Digital Queue and SMS Alert System");
        setSize(1180, 740);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);    
        setLocationRelativeTo(null);                       
        setLayout(new BorderLayout());

        
        pages = new Page[] {
            new HomePage(controller, this),
            new BookPage(controller, this),
            new QueueStatusPage(controller, this),
            new SchedulePage(controller, this),
            new AnnouncementsPage(controller, this),
            new StaffPage(controller, this)
        };

        
        cards   = new CardLayout();
        content = new JPanel(cards);
        for (int i = 0; i < pages.length; i++) {
            content.add(pages[i], PAGE_NAMES[i]);
        }

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        showPage(HOME);
        setVisible(true);                                  
    }

    
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Palette.DARK);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(26, 16, 20, 16));

        
        JPanel logo = Ui.clear(new GridLayout(2, 1));
        logo.add(Ui.label("ANTABAY", 26, true, Palette.WHITE));
        logo.add(Ui.label("Digital Queue and SMS Alert", 12, false, Palette.MINT));
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 24, 0));

        
        JPanel nav = Ui.clear(new GridLayout(PAGE_NAMES.length, 1, 0, 6));
        navButtons = new RoundedButton[PAGE_NAMES.length];
        for (int i = 0; i < PAGE_NAMES.length; i++) {
            RoundedButton button = new RoundedButton(PAGE_NAMES[i],
                    Palette.DARK, Palette.DARK_HOVER, Palette.WHITE);
            button.setHorizontalAlignment(SwingConstants.LEFT);

            final int pageNumber = i;                      
            button.addActionListener(e -> showPage(pageNumber));

            navButtons[i] = button;
            nav.add(button);
        }
        JPanel navTop = Ui.clear(new BorderLayout());      
        navTop.add(nav, BorderLayout.NORTH);

        
        JPanel footer = Ui.clear(new GridLayout(3, 1));
        staffLabel = Ui.label("Staff: logged out", 12, true, Palette.MINT);
        footer.add(staffLabel);
        footer.add(Ui.label("DESKTOP PROTOTYPE", 11, true, Palette.WHITE));
        footer.add(Ui.label("Sample data only", 11, false, Palette.MINT));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        sidebar.add(logo, BorderLayout.NORTH);
        sidebar.add(navTop, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    
    
    

    
    public void showPage(int pageNumber) {
        cards.show(content, PAGE_NAMES[pageNumber]);       

        
        for (int i = 0; i < navButtons.length; i++) {
            if (i == pageNumber) {
                navButtons[i].setColors(Palette.GREEN, Palette.GREEN, Palette.WHITE);
            } else {
                navButtons[i].setColors(Palette.DARK, Palette.DARK_HOVER, Palette.WHITE);
            }
        }
        refreshAll();
    }

    
    
    public void refreshAll() {
        for (int i = 0; i < pages.length; i++) {
            pages[i].refresh();
        }
        if (displayBoard != null) {
            displayBoard.refresh();
        }
    }

    
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "ANTABAY", JOptionPane.INFORMATION_MESSAGE);
        refreshAll();
    }

    
    public boolean isStaffLoggedIn() { return staffLoggedIn; }

    public void setStaffLoggedIn(boolean loggedIn) {
        staffLoggedIn = loggedIn;
        staffLabel.setText(loggedIn ? "Staff: logged in" : "Staff: logged out");
    }

    
    public boolean requireStaff() {
        if (!staffLoggedIn) {
            JOptionPane.showMessageDialog(this,
                    "Staff only. Please log in first (Staff Panel, PIN 1234).",
                    "ANTABAY", JOptionPane.WARNING_MESSAGE);
        }
        return staffLoggedIn;
    }

    
    public void openDisplayBoard() {
        if (displayBoard == null || !displayBoard.isDisplayable()) {   
            displayBoard = new DisplayBoard(controller);
        }
        displayBoard.setVisible(true);
        displayBoard.toFront();
    }
}
