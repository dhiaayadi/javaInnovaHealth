package services;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class SmsService {
    // Vos identifiants Twilio
    private static final String ACCOUNT_SID = "AC9d036a0dc2358461e5ef93c1e71358a6";
    private static final String AUTH_TOKEN = "55853d010fdf4d4fa3f259493eb3f22e";
    private static final String TWILIO_PHONE_NUMBER = "+19896583305";

    static {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
    }

    public static void sendSms(String toPhoneNumber, String message) {
        try {
            Message.creator(
                new PhoneNumber(toPhoneNumber),
                new PhoneNumber(TWILIO_PHONE_NUMBER),
                message
            ).create();
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi du SMS: " + e.getMessage());
        }
    }
} 