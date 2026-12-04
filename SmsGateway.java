
public interface SmsGateway {

    boolean send(String phone, String message);   
    String  getName();                            

    default String getRecipient(String phone) {
        return phone;
    }

    default String getLastError() {
        return "";
    }
}
