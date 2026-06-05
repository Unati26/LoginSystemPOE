package com.mycompany.loginsystem;

import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class LoginSystem {

    private static boolean exit = false;
    private static int maxMessages = 0;
    private static int totalMessages = 0;
    private static int messageCounter = 0;

    // POE Part 2: 5 required arrays
    static ArrayList<String> sentMessages = new ArrayList<>();
    static ArrayList<String> disregardedMessages = new ArrayList<>();
    static ArrayList<JSONObject> storedMessages = new ArrayList<>();
    static ArrayList<String> messageHashes = new ArrayList<>();
    static ArrayList<Long> messageIds = new ArrayList<>();

    static final JSONArray messageStorage = new JSONArray();
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to ChatII");

        // Registration
        String storedUsername = registerUserFlow();
        String storedPassword = registerPasswordFlow();
        String cellPhone = registerCellPhoneFlow();

        System.out.println("Username and password successfully captured. User registered!");
        System.out.println("Cell phone number successfully added.");

        // Login
        if (!login(storedUsername, storedPassword)) {
            System.out.println("Too many failed attempts. Exiting.");
            return;
        }

        // Load JSON into arrays
        loadStoredMessagesFromJSON();

        // Ask how many messages
        try {
            System.out.print("How many messages do you wish to send? ");
            maxMessages = Integer.parseInt(input.nextLine());
            if (maxMessages <= 0) {
                System.out.println("Invalid number. Exiting.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input, exiting programme");
            return;
        }

        // Menu loop - added option 4
        while (!exit && totalMessages < maxMessages) {
            System.out.println("\nSelect an Option:");
            System.out.println("1. Post Message");
            System.out.println("2. Show Archived Messages");
            System.out.println("3. Exit");
            System.out.println("4. Stored Messages");
            System.out.print("Choice: ");

            int choice;
            try {
                choice = Integer.parseInt(input.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice");
                continue;
            }

            switch (choice) {
                case 1 -> sendMessage();
                case 2 -> showRecentlySentMessages();
                case 3 -> {
                    saveMessagesToJSON();
                    exit = true;
                    System.out.println("Goodbye!");
                }
                case 4 -> storedMessagesMenu();
                default -> System.out.println("Invalid choice");
            }
        }

        if (totalMessages >= maxMessages) {
            System.out.println("Maximum messages reached. Exiting.");
            saveMessagesToJSON();
        }

        input.close();
    }

    // ------------------ Registration Methods ------------------
    private static String registerUserFlow() {
        while (true) {
            System.out.print("Enter Username (must contain '_' and max 5 chars): ");
            String username = input.nextLine();
            if (checkUserName(username)) {
                System.out.println("Username accepted.");
                return username;
            } else {
                System.out.println("Invalid username. Example: user_");
            }
        }
    }

    private static String registerPasswordFlow() {
        while (true) {
            System.out.print("Enter Password (8+ chars, 1 capital, 1 number, 1 special char): ");
            String password = input.nextLine();
            if (checkPasswordComplexity(password)) {
                System.out.println("Password accepted.");
                return password;
            } else {
                System.out.println("Invalid password. Example: Password1!");
            }
        }
    }

    private static String registerCellPhoneFlow() {
        while (true) {
            System.out.print("Enter Cell Phone (+27 followed by 9 digits): ");
            String cellPhone = input.nextLine();
            if (checkCellPhoneNumber(cellPhone)) {
                System.out.println("Cell phone number successfully added.");
                return cellPhone;
            } else {
                System.out.println("Invalid number. Must start with +27 and have 9 digits. Example: +27123456789");
            }
        }
    }

    // ------------------ Login Method ------------------
    private static boolean login(String storedUsername, String storedPassword) {
        int attempts = 3;
        while (attempts > 0) {
            System.out.println("\nLogin");
            System.out.print("Enter Username: ");
            String loginUser = input.nextLine();
            System.out.print("Enter Password: ");
            String loginPass = input.nextLine();

            if (loginUser.equals(storedUsername) && loginPass.equals(storedPassword)) {
                System.out.println("Login successful! Welcome back!");
                return true;
            } else {
                attempts--;
                System.out.println("Username or password incorrect, please try again.");
                System.out.println("Attempts left: " + attempts);
            }
        }
        return false;
    }

    // ------------------ Message Methods ------------------
    static void sendMessage() {
        if (totalMessages >= maxMessages) {
            System.out.println("Maximum messages reached. You may not send more");
            return;
        }

        long messageId = 1000000L + new Random().nextInt(9000000);
        messageCounter++;

        System.out.print("Input recipient number (+CCXXXXXXXXXX): ");
        String recipient = input.nextLine();
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        System.out.print("Enter your message (max 250 characters): ");
        String message = input.nextLine();

        if (message.length() > 250) {
            System.out.println("Message exceeds 250 characters");
            return;
        }

        String[] words = message.trim().split("\\s+");
        String firstTwoDigits = String.valueOf(messageId).substring(0, 2);
        String hash = String.format("%s:%d:%s%s",
                firstTwoDigits,
                messageCounter,
                words[0].toUpperCase(),
                words.length > 1? words[words.length - 1].toUpperCase() : "");

        System.out.println("\nSelect action:");
        System.out.println("1. Post");
        System.out.println("2. Cancel");
        System.out.println("3. Archive");
        System.out.print("Choice: ");

        int action;
        try {
            action = Integer.parseInt(input.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice");
            return;
        }

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        // Add to all tracking arrays
        messageHashes.add(hash);
        messageIds.add(messageId);
        messageStorage.add(jsonMessage);

        if (action == 2) {
            disregardedMessages.add(message);
            System.out.println("Message Cancelled");
            return;
        }

        if (action == 3) {
            storedMessages.add(jsonMessage);
            System.out.println("Message archived.");
            return;
        }

        sentMessages.add(message);
        totalMessages++;
        System.out.println("\nMessage Sent!");
        System.out.println("Message ID: " + messageId);
        System.out.println("Message Hash: " + hash);
        System.out.println("Recipient: " + recipient);
        System.out.println("Message: " + message);
    }

    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    static void loadStoredMessagesFromJSON() {
        JSONParser parser = new JSONParser();
        try (FileReader reader = new FileReader("storedMessages.json")) {
            JSONArray arr = (JSONArray) parser.parse(reader);
            for (Object obj : arr) {
                JSONObject msg = (JSONObject) obj;
                storedMessages.add(msg);
                messageHashes.add((String) msg.get("MessageHash"));
                messageIds.add((Long) msg.get("MessageID"));
            }
        } catch (FileNotFoundException e) {
            // First run
        } catch (IOException | ParseException e) {
            System.out.println("Error loading JSON: " + e.getMessage());
        }
    }

    private static String checkRecipient(String recipient) {
        if (recipient == null ||!recipient.matches("^\\+\\d{9,12}$")) {
            System.out.println("Invalid number. Must include country code and be 9-12 digits.");
            return null;
        }
        return recipient;
    }

    static void showRecentlySentMessages() {
        if (messageStorage.isEmpty()) {
            System.out.println("No archived messages.");
        } else {
            System.out.println("Archived Messages:");
            for (Object obj : messageStorage) {
                System.out.println(obj);
            }
        }
    }

    // ------------------ STORED MESSAGES MENU a-f ------------------
    static void storedMessagesMenu() {
        System.out.println("\n--- Stored Messages Menu ---");
        System.out.println("a. Display sender and recipient of all stored messages");
        System.out.println("b. Display the longest stored message");
        System.out.println("c. Search for a message ID and display recipient + message");
        System.out.println("d. Search all messages stored for a particular recipient");
        System.out.println("e. Delete a message using the message hash");
        System.out.println("f. Display report of all stored messages");
        System.out.print("Choice: ");

        String choice = input.nextLine().toLowerCase();

        switch (choice) {
            case "a" -> displaySenderRecipient();
            case "b" -> displayLongestMessage();
            case "c" -> searchByMessageId();
            case "d" -> searchByRecipient();
            case "e" -> deleteByHash();
            case "f" -> displayReport();
            default -> System.out.println("Invalid choice");
        }
    }

    static void displaySenderRecipient() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        System.out.println("\nStored Messages - Sender & Recipient:");
        for (JSONObject msg : storedMessages) {
            System.out.println("Recipient: " + msg.get("Recipient") + " | Message: " + msg.get("Message"));
        }
    }

    static void displayLongestMessage() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        JSONObject longest = storedMessages.get(0);
        for (JSONObject msg : storedMessages) {
            String text = (String) msg.get("Message");
            if (text.length() > ((String) longest.get("Message")).length()) {
                longest = msg;
            }
        }
        System.out.println("\nLongest Message: " + longest.get("Message"));
    }

    static void searchByMessageId() {
        System.out.print("Enter Message ID: ");
        try {
            long id = Long.parseLong(input.nextLine());
            for (JSONObject msg : storedMessages) {
                if ((Long) msg.get("MessageID") == id) {
                    System.out.println("Recipient: " + msg.get("Recipient"));
                    System.out.println("Message: " + msg.get("Message"));
                    return;
                }
            }
            for (int i = 0; i < messageIds.size(); i++) {
                if (messageIds.get(i) == id) {
                    System.out.println("Recipient: Sent Message");
                    System.out.println("Message: " + sentMessages.get(i));
                    return;
                }
            }
            System.out.println("Message ID not found.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        }
    }

    static void searchByRecipient() {
        System.out.print("Enter Recipient number: ");
        String recipient = input.nextLine();
        boolean found = false;
        for (JSONObject msg : storedMessages) {
            if (msg.get("Recipient").equals(recipient)) {
                System.out.println("Message: " + msg.get("Message"));
                found = true;
            }
        }
        if (!found) System.out.println("No messages for that recipient.");
    }

    static void deleteByHash() {
        System.out.print("Enter Message Hash to delete: ");
        String hash = input.nextLine();
        for (int i = 0; i < storedMessages.size(); i++) {
            JSONObject msg = storedMessages.get(i);
            if (msg.get("MessageHash").equals(hash)) {
                System.out.println("Message: \"" + msg.get("Message") + "\" successfully deleted.");
                storedMessages.remove(i);
                messageHashes.remove(i);
                messageIds.remove(i);
                messageStorage.remove(i);
                return;
            }
        }
        System.out.println("Hash not found.");
    }

    static void displayReport() {
        if (storedMessages.isEmpty() && sentMessages.isEmpty()) {
            System.out.println("No messages to report.");
            return;
        }
        System.out.println("\n--- Report: All Sent + Stored Messages ---");
        System.out.printf("%-15s | %-15s | %s\n", "Message Hash", "Recipient", "Message");
        System.out.println("-------------------------------------------------------------");

        for (JSONObject msg : storedMessages) {
            System.out.printf("%-15s | %-15s | %s\n",
                    msg.get("MessageHash"), msg.get("Recipient"), msg.get("Message"));
        }
        for (int i = 0; i < sentMessages.size(); i++) {
            System.out.printf("%-15s | %-15s | %s\n",
                    messageHashes.get(i), "Sent", sentMessages.get(i));
        }
    }

    // ------------------ Validation Methods ------------------
    public static boolean checkUserName(String username) {
        return username!= null && username.contains("_") && username.length() <= 5;
    }

    public static boolean checkPasswordComplexity(String password) {
        String regex = "^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        return Pattern.matches(regex, password);
    }

    public static boolean checkCellPhoneNumber(String number) {
        String regex = "^\\+27\\d{9}$";
        return Pattern.matches(regex, number);
    }

    static String registerUser(String username, String password) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    static boolean loginUser(String username, String password, String storedUsername, String storedPassword) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    static String registerUser(String username, String password) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    static boolean loginUser(String username, String password, String storedUsername, String storedPassword) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    static String registerUser(String username, String password) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}