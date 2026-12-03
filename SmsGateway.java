










public interface SmsGateway {

    boolean send(String phone, String message);   
    String  getName();                            
}
