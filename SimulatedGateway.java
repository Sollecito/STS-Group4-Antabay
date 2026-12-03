





public class SimulatedGateway implements SmsGateway {

    public boolean send(String phone, String message) {
        System.out.println("[SMS simulated] To " + phone + ": " + message);
        return true;
    }

    public String getName() {
        return "Simulated (no real SMS)";
    }
}
