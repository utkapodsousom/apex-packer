package org.astrum;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class Connection {
    public static void sendPostRequest(String jsonInputString) {
        try {
            URL url = new URL("http://localhost:3000/api/v1/landings");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Api-Key", "blabla69420fizzbuzzyourmomdiznuts");
            connection.setDoOutput(true);

            try {
                OutputStream os = connection.getOutputStream();
                byte[] input = jsonInputString.getBytes("utf-8");
                os.write(input, 0, input.length);
            } catch(Exception e) {
                System.err.println("Your shit doesn't work!");
                e.printStackTrace();
            }

            int responseCode = connection.getResponseCode();
            System.out.println("Response code: " + responseCode);

            connection.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
