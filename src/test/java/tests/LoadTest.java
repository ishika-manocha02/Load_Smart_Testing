package tests;

import api.TokenFetcher;
import org.testng.annotations.Test;
import java.io.*;
import java.util.*;

public class LoadTest {

    @Test
    public void fetchTokensFor100Users() throws Exception {

        // CSV read karo
        List<String[]> users = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader("user.csv"));
        String line;
        boolean firstLine = true;

        while ((line = reader.readLine()) != null) {
            if (firstLine) { firstLine = false; continue; }
            users.add(line.split(","));
        }
        reader.close();

        // Results CSV banao
        FileWriter writer = new FileWriter("token_results.csv");
        writer.write("username,token,status\n");

        // Har user ke liye token fetch karo
        for (String[] user : users) {
            String username   = user[0].trim();
            String password   = user[1].trim();
            String totpSecret = user[2].trim();

            System.out.println("\n=============================");
            System.out.println("Fetching token for: " + username);
            System.out.println("=============================");

            String token = TokenFetcher.getToken(username, password, totpSecret);

            if (token != null) {
                writer.write(username + "," + token + ",SUCCESS\n");
                System.out.println("SUCCESS: " + username);
            } else {
                writer.write(username + ",,FAILED\n");
                System.out.println("FAILED: " + username);
            }
        }

        writer.close();
        System.out.println("\nDone! Results saved in token_results.csv");
    }
}