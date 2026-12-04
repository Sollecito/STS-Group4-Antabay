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

    public boolean canCancelMyBooking() {
        return !lastQueueNumber.isEmpty()
                && !isBeingServed(lastQueueNumber)
                && queue.getPatientsAheadCount(lastQueueNumber) >= 0;
    }

    public String cancelMyBooking() {
        if (lastQueueNumber.isEmpty()) {
            return "There is no active booking to cancel.";
        }
        if (isBeingServed(lastQueueNumber)) {
            return "This booking has already been called and can no longer be cancelled.";
        }
        if (!queue.cancel(lastQueueNumber)) {
            return "This booking is no longer waiting and cannot be cancelled.";
        }
        lastQueueNumber = "";
        return "Your booking was cancelled.";
    }

    
    
    

    
    public boolean staffLogin(String pin) {
        return STAFF_PIN.equals(pin);
    }

    
    public String callNext() {
        Appointment next = queue.callNext();
        if (next == null) {
            return "The queue is empty.";
        }
        boolean sent = notifier.sendCalledSMS(next.getPatient(), next.getQueueNumber());
        notifyUpcoming();
        String phone = next.getPatient().getPhoneDisplay();
        String result = "Now serving " + next.getQueueNumber() + " - "
                + next.getPatient().getName() + " (" + phone + ")";
        if (sent) {
            return result + "\nSMS sent via " + notifier.getGatewayName()
                    + " for patient " + phone + ".";
        }
        return result + "\nThe call went through, but its SMS could not be sent. Check the SMS log.";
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
        String previousLastQueueNumber = lastQueueNumber;
        int loaded = SampleData.load(this);
        lastQueueNumber = previousLastQueueNumber;
        if (loaded == 0) {
            return "Sample patients are already loaded.";
        }
        return "Loaded " + loaded + " sample patients and 2 announcements.";
    }

    
    public String resetDemo() {
        initData();
        return "Demo reset. Everything is empty again.";
    }

    
    public String useTextBeeGateway(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "Enter your TextBee API key.";
        }
        notifier.setGateway(new TextBeeGateway(apiKey.trim()));
        return "Now using TextBee. Demo SMS delivery is enabled.";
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
        String testPhone = "0" + phone;
        boolean ok = notifier.sendTest(testPhone);
        if (!ok) {
            return "Could not send. " + notifier.getLastError();
        }
        return notifier.getGatewayName().startsWith("Simulated")
                ? "Test SMS simulated to " + testPhone + " (see the SMS log on the Staff Panel)."
                : "Test SMS was accepted by TextBee for the configured demo recipient.";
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
