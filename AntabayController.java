import java.time.LocalTime;
import javax.swing.SwingUtilities;

















public class AntabayController {

    
    private static final String STAFF_PIN      = "1234";  
    private static final int    HEADS_UP_SPOTS = 3;       
    private boolean enforceOfficeHours = false;           
                                                          

    
    private QueueManager        queue;
    private AnnouncementBoard   board;
    private NotificationManager notifier;
    private Schedule[]          schedules;

    private int    nextPatientId;
    private int    nextAppointmentId;
    private String lastQueueNumber;      

    
    public AntabayController() {
        
        schedules = new Schedule[] {
            new Schedule(ServiceType.GENERAL,     LocalTime.of(8, 0),  LocalTime.of(12, 0), 30),
            new Schedule(ServiceType.VACCINATION, LocalTime.of(8, 0),  LocalTime.of(12, 0), 20),
            new Schedule(ServiceType.MATERNAL,    LocalTime.of(13, 0), LocalTime.of(16, 0), 15)
        };
        initData();
    }

    
    
    private void initData() {
        
        SmsGateway keep = (notifier == null) ? new SimulatedGateway() : notifier.getGateway();

        queue             = new QueueManager();
        board             = new AnnouncementBoard();
        notifier          = new NotificationManager();
        notifier.setGateway(keep);
        nextPatientId     = 1;
        nextAppointmentId = 1;
        lastQueueNumber   = "";
    }

    
    
    
    public void start() {
        SwingUtilities.invokeLater(() -> new AntabayGUI(this));
    }

    
    
    

    
    
    
    public String bookAppointment(String name, String phoneText, ServiceType service) {

        if (!Validator.isValidName(name)) {
            return "Please enter a valid name.";
        }

        long phone;
        try {
            phone = Long.parseLong(phoneText.trim());     
        } catch (NumberFormatException e) {               
            return "Phone number must be numbers only.";
        }
        if (!Validator.isValidPhone(phone)) {
            return "Invalid number. Use 11 digits starting with 09 or 08.";
        }

        
        int duplicate = Searcher.linearSearchByPhone(queue, phone);
        if (duplicate != -1) {
            return "This phone number is already in the queue ("
                    + queue.get(duplicate).getQueueNumber() + ").";
        }

        Schedule schedule = findSchedule(service);
        if (enforceOfficeHours && !schedule.isOpen(LocalTime.now())) {
            return service.getName() + " is closed right now.\nHours: "
                    + schedule.getOpenTime() + " - " + schedule.getCloseTime();
        }
        if (slotsLeft(service) <= 0) {
            return "No more slots today for " + service.getName() + ".\nPlease come back tomorrow.";
        }

        Patient patient = new Patient(nextPatientId++, name.trim(), phone);
        String queueNumber = queue.generateQueueNumber(service);
        Appointment appointment = new Appointment(nextAppointmentId++, patient, service, queueNumber);
        queue.enqueue(appointment);
        lastQueueNumber = queueNumber;

        return "Your queue number: " + queueNumber
                + "\nPeople ahead of you: " + queue.getPatientsAheadCount(queueNumber)
                + "\nEstimated wait: " + queue.calculateEstimatedWaitTime(queueNumber) + " minutes";
    }

    
    public String checkStatus(String queueNumber) {
        String number = queueNumber.trim().toUpperCase();

        Appointment serving = queue.getCurrentlyServing();
        if (serving != null && serving.getQueueNumber().equals(number)) {
            return "It's your turn! Please go to the counter.";
        }

        int ahead = queue.getPatientsAheadCount(number);
        if (ahead == -1) {
            return "Queue number not found (already served or cancelled).";
        }
        return "People ahead of you: " + ahead
                + "\nEstimated wait: " + queue.calculateEstimatedWaitTime(number) + " minutes";
    }

    
    public String cancel(String queueNumber) {
        if (queue.cancel(queueNumber.trim().toUpperCase())) {
            return "Your queue number was cancelled.";
        }
        return "Queue number not found.";
    }

    
    
    

    
    public boolean staffLogin(String pin) {
        return STAFF_PIN.equals(pin);
    }

    
    public String callNext() {
        Appointment next = queue.callNext();
        if (next == null) {
            return "The queue is empty.";
        }
        notifyUpcoming();                                  
        return "Now serving " + next.getQueueNumber() + " - " + next.getPatient().getName();
    }

    public String skipCurrent() {
        Appointment skipped = queue.skipCurrent();
        if (skipped == null) {
            return "Nobody is being served right now.";
        }
        return skipped.getQueueNumber() + " was skipped (no-show). Press Call Next.";
    }

    
    
    private void notifyUpcoming() {
        Appointment next = queue.peek();                   
        if (next != null) {
            notifier.sendNextInLineSMS(next.getPatient(), next.getQueueNumber());
        }

        Appointment third = queue.get(HEADS_UP_SPOTS - 1); 
        if (third != null) {
            notifier.sendHeadsUpSMS(third.getPatient(), HEADS_UP_SPOTS,
                    queue.calculateEstimatedWaitTime(third.getQueueNumber()));
        }
    }

    
    public String postAnnouncement(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            return "Please enter a title.";
        }
        board.post(title.trim(), content.trim());
        return "Announcement posted.";
    }

    public String deleteAnnouncement(int index) {
        if (board.deleteAt(index)) {
            return "Announcement deleted.";
        }
        return "Select an announcement first.";
    }

    
    public String loadSample() {
        int loaded = SampleData.load(this);
        if (loaded == 0) {
            return "Sample patients are already loaded.";
        }
        return "Loaded " + loaded + " sample patients and 2 announcements.";
    }

    
    public String resetDemo() {
        initData();
        return "Demo reset. Everything is empty again.";
    }

    
    public String usePhoneGateway(String url, String username, String password) {
        if (url == null || url.trim().isEmpty()) {
            return "Enter the address shown in the SMS gateway app (example: http://192.168.1.20:8080).";
        }
        notifier.setGateway(new LocalPhoneGateway(url, username, password));
        return "Now using: " + notifier.getGatewayName() + "\nSend a test SMS to your own number first.";
    }

    
    public String useTextBeeGateway(String apiKey, String appName) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "Enter your TextBee API key.";
        }
        String name = (appName == null || appName.trim().isEmpty()) ? "Antabay" : appName.trim();
        notifier.setGateway(new TextBeeGateway(apiKey.trim(), name));
        return "Now using: " + notifier.getGatewayName() + "\nSend a test SMS to your own number first.";
    }

    
    public String useTelegramGateway(String token, String demoChatId) {
        if (token == null || token.trim().isEmpty()) {
            return "Enter the bot token from @BotFather.";
        }
        notifier.setGateway(new TelegramGateway(token.trim(), demoChatId));
        return "Now using: Telegram bot.\nAsk patients to send their phone number to the bot, "
                + "then press \"Check Telegram links\".";
    }

    
    public String checkTelegramLinks() {
        SmsGateway current = notifier.getGateway();
        if (!(current instanceof TelegramGateway)) {                 
            return "Telegram is not the active mode. Choose Telegram and press \"Use this mode\" first.";
        }
        TelegramGateway telegram = (TelegramGateway) current;        
        int created = telegram.refreshLinks();
        if (created < 0) {
            return "Could not reach Telegram. Check the bot token and the internet connection.";
        }
        String last = telegram.getLastChatId().isEmpty() ? ""
                : "\nLast chat that wrote to the bot: " + telegram.getLastChatId()
                  + " (you can use it as the Demo chat ID).";
        return created + " new patient(s) linked. Total linked: " + telegram.getLinkedCount() + last;
    }

    public String useSimulatedGateway() {
        notifier.setGateway(new SimulatedGateway());
        return "Now using the simulated SMS (safe demo mode).";
    }

    public String getGatewayName() { return notifier.getGatewayName(); }

    public String sendTestSms(String phoneText) {
        long phone;
        try {
            phone = Long.parseLong(phoneText.trim());
        } catch (NumberFormatException e) {
            return "Phone number must be numbers only.";
        }
        if (!Validator.isValidPhone(phone)) {
            return "Invalid number. Use 11 digits starting with 09.";
        }
        boolean ok = notifier.sendTest("0" + phone);
        if (!ok) {
            String hint = "Could not send. Check the settings and the network/internet connection.";
            if (notifier.getGatewayName().startsWith("Telegram")) {
                hint = "Could not send. For Telegram, that number must first be sent to the bot by the "
                        + "patient (then press \"Check Telegram links\"), or set a Demo chat ID.";
            }
            return hint;
        }
        if (notifier.getGatewayName().startsWith("Simulated")) {
            return "Test SMS \"sent\" (simulated, see the SMS log on the Staff Panel).";
        }
        return "Test SMS was accepted by the phone. Check the receiving number.";
    }

    
    
    

    
    
    public int slotsLeft(ServiceType service) {
        return findSchedule(service).getDailyCap() - queue.getIssuedToday(service);
    }

    public int getTotalSlotsLeft() {
        int total = 0;
        for (int i = 0; i < schedules.length; i++) {
            total = total + slotsLeft(schedules[i].getService());
        }
        return total;
    }

    private Schedule findSchedule(ServiceType service) {
        for (int i = 0; i < schedules.length; i++) {
            if (schedules[i].getService() == service) {
                return schedules[i];
            }
        }
        return null;
    }

    
    public String getLastQueueNumber()    { return lastQueueNumber; }
    public int    getWaitingCount()       { return queue.getSize(); }
    public int    getServedToday()        { return queue.getServedToday(); }
    public Appointment getWaitingAt(int position) { return queue.get(position); }
    public Appointment getCurrentAppointment()    { return queue.getCurrentlyServing(); }

    
    public String getNowServingNumber() {
        Appointment current = queue.getCurrentlyServing();
        return current == null ? "---" : current.getQueueNumber();
    }

    public String getLastFinishedNumber() {
        Appointment done = queue.getLastFinished();
        return done == null ? "---" : done.getQueueNumber();
    }

    public String getUpcomingNumber(int position) {
        Appointment a = queue.get(position);
        return a == null ? "---" : a.getQueueNumber();
    }

    
    public String getNowServing() {
        Appointment current = queue.getCurrentlyServing();
        if (current == null) {
            return "none";
        }
        return current.getQueueNumber() + " (" + current.getPatient().getName() + ")";
    }

    
    public boolean isBeingServed(String queueNumber) {
        Appointment serving = queue.getCurrentlyServing();
        return serving != null && serving.getQueueNumber().equalsIgnoreCase(queueNumber.trim());
    }

    public int getAheadOf(String queueNumber) {
        return queue.getPatientsAheadCount(queueNumber.trim().toUpperCase());     
    }

    public int getWaitMinutesOf(String queueNumber) {
        return queue.calculateEstimatedWaitTime(queueNumber.trim().toUpperCase());
    }

    
    public int      getScheduleCount()        { return schedules.length; }
    public Schedule getScheduleAt(int index)  { return schedules[index]; }

    public int          getAnnouncementCount()       { return board.getSize(); }
    public Announcement getAnnouncementAt(int index) { return board.get(index); }

    public String[] getSmsLog() { return notifier.getLog(); }

    
    public String[] getWaitingLines() {
        String[] lines = new String[queue.getSize()];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = (i + 1) + ". " + queue.get(i).toString();
        }
        return lines;
    }
}
