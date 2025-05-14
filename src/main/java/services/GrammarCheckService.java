package services;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class GrammarCheckService {

    private static final String API_URL = "https://grammer-checker1.p.rapidapi.com/v1/grammer-checker";
    private static final String API_KEY = "0aa6a48b41msh412fa24b471d7e4p11376djsn2be804473491";
    private static final String API_HOST = "grammer-checker1.p.rapidapi.com";

    public String checkGrammar(String text) {
        try {
            System.out.println("Envoi de la requête à l'API Grammar Checker...");
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("x-rapidapi-host", API_HOST);
            conn.setRequestProperty("x-rapidapi-key", API_KEY);
            conn.setDoOutput(true);

            String jsonInputString = "{\"text\":\"" + text + "\"}";
            System.out.println("Corps de la requête : " + jsonInputString);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                System.out.println("Réponse de l'API : " + response.toString());
                return response.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Erreur lors de l'appel à l'API : " + e.getMessage());
            return "{\"status\":\"error\", \"message\":\"An error occurred while checking grammar.\"}";
        }
    }
}
