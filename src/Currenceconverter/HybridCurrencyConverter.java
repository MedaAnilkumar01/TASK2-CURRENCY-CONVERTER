package Currenceconverter;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import org.json.JSONObject;

public class HybridCurrencyConverter {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

      
        Map<String, Double> fallbackRates = new HashMap<>();
        fallbackRates.put("USD", 1.0);
        fallbackRates.put("INR", 83.2);
        fallbackRates.put("EUR", 0.92);
        fallbackRates.put("JPY", 147.5);
        fallbackRates.put("GBP", 0.78);

       
        System.out.println("Available Currencies: " + fallbackRates.keySet());

        
        System.out.print("Enter base currency (e.g., USD): ");
        String base = sc.next().toUpperCase();
        System.out.print("Enter target currency (e.g., INR): ");
        String target = sc.next().toUpperCase();
        System.out.print("Enter amount: ");
        double amount = sc.nextDouble();

        double convertedAmount;

        try {
            
            String urlStr = "https://api.exchangerate-api.com/v4/latest/" + base;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

         
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

          
            JSONObject json = new JSONObject(response.toString());
            double rate = json.getJSONObject("rates").getDouble(target);

            
            convertedAmount = amount * rate;
            System.out.printf("✅ Live Rate Used. Converted Amount: %.2f %s%n", convertedAmount, target);

        } catch (Exception e) {
           
            System.out.println("⚠ Unable to fetch live rates. Using fallback rates.");
            if (fallbackRates.containsKey(base) && fallbackRates.containsKey(target)) {
                double amountInUSD = amount / fallbackRates.get(base);
                convertedAmount = amountInUSD * fallbackRates.get(target);
                System.out.printf("Converted Amount (Fallback): %.2f %s%n", convertedAmount, target);
            } else {
                System.out.println("Invalid currency entered!");
            }
        }

        sc.close();
    }
}

