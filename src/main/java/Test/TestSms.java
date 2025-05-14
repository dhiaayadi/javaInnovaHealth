package test;

import services.SmsService;

public class TestSms {
    public static void main(String[] args) {
        // Remplacez ce numéro par votre numéro de téléphone
        String testPhoneNumber = "+33612345678"; // Format international avec le +33
        
        String testMessage = "Test d'envoi de SMS depuis l'application de rendez-vous";
        
        System.out.println("Tentative d'envoi de SMS...");
        SmsService.sendSms(testPhoneNumber, testMessage);
        System.out.println("SMS envoyé !");
    }
} 