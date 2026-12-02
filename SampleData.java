
                                              
                                                               
                                                                                   
                                                                              
                                                                               
                                                                          
 
public class SampleData {

    public static int load(AntabayController controller) {

        int loaded = 0;
        loaded += book(controller, "Anna Reyes",    "09171234567", ServiceType.GENERAL);
        loaded += book(controller, "Bea Garcia",    "09181234567", ServiceType.VACCINATION);
        loaded += book(controller, "Carlo Mendoza", "09951234567", ServiceType.GENERAL);
        loaded += book(controller, "Diana Lopez",   "09201234567", ServiceType.MATERNAL);
        loaded += book(controller, "Ethan Cruz",    "09271234567", ServiceType.GENERAL);
        loaded += book(controller, "Faith Ramos",   "09911234567", ServiceType.VACCINATION);

        
        if (loaded > 0) {
            controller.postAnnouncement("New Vaccination Schedule",
                    "Vaccinations will be held every Monday to Friday, 8:00 AM to 12:00 PM.");
            controller.postAnnouncement("Upcoming Medical Mission",
                    "A free medical mission will be held at the barangay hall this Saturday.");
        }
        return loaded;
    }

    
    private static int book(AntabayController c, String name, String phone, ServiceType service) {
        String result = c.bookAppointment(name, phone, service);
        return result.startsWith("Your queue number") ? 1 : 0;
    }
}
