package org.example.monkeygamedemo;

import java.io.*;
import java.util.*;

public class UserDatabase {

    private static final String FILE_PATH = "users.txt";

    // ============================================================
    // Load all users (supports old 5-field format + auto-upgrade)
    // ============================================================
    public static List<User> loadAllUsers() {
        List<User> list = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {

            String line;
            while ((line = reader.readLine()) != null) {

                String[] parts = line.split("\\|");

                // Old format (5 fields) — upgrade automatically
                if (parts.length == 5) {
                    User u = new User(
                            parts[0],              // name
                            parts[1],              // username
                            parts[2],              // email
                            parts[3],              // phone
                            parts[4],              // password
                            User.DEFAULT_PICTURE   // added picture
                    );
                    list.add(u);
                }

                // New format (6 fields)
                else if (parts.length == 6) {
                    User u = new User(
                            parts[0],              // name
                            parts[1],              // username
                            parts[2],              // email
                            parts[3],              // phone
                            parts[4],              // password
                            parts[5]               // picture
                    );
                    list.add(u);
                }

                // Any other format is ignored
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ============================================================
    // Save entire user list to disk
    // ============================================================
    private static void saveAllUsers(List<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {

            for (User u : users) {
                writer.write(
                        u.name + "|" +
                                u.username + "|" +
                                u.email + "|" +
                                u.phone + "|" +
                                u.password + "|" +
                                u.profilePicture
                );
                writer.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ============================================================
    // Check if a username already exists
    // ============================================================
    public static boolean userExists(String username) {
        for (User u : loadAllUsers()) {
            if (u.username.equals(username)) {
                return true;
            }
        }
        return false;
    }

    // ============================================================
    // Save a single new user (if username does not exist)
    // ============================================================
    public static void saveUser(User u) {
        List<User> users = loadAllUsers();

        for (User x : users) {
            if (x.username.equals(u.username)) {
                return; // username already taken
            }
        }

        users.add(u);
        saveAllUsers(users);
    }

    // ============================================================
    // Find user by username
    // ============================================================
    public static User loadUser(String username) {
        for (User u : loadAllUsers()) {
            if (u.username.equals(username)) return u;
        }
        return null;
    }

    // ============================================================
    // Update user (name + email + phone)
    // ============================================================
    public static void updateUser(String username,
                                  String newName,
                                  String newEmail,
                                  String newPhone) {

        List<User> users = loadAllUsers();

        for (User u : users) {
            if (u.username.equals(username)) {
                u.name = newName;
                u.email = newEmail;
                u.phone = newPhone;
                break;
            }
        }

        saveAllUsers(users);
    }

    // ============================================================
    // Update password
    // ============================================================
    public static void updatePassword(String username, String newPassword) {
        List<User> users = loadAllUsers();

        for (User u : users) {
            if (u.username.equals(username)) {
                u.password = newPassword;
                break;
            }
        }

        saveAllUsers(users);
    }

    // ============================================================
    // Update profile picture
    // ============================================================
    public static void updateProfilePicture(String username, String newPic) {
        List<User> users = loadAllUsers();

        for (User u : users) {
            if (u.username.equals(username)) {
                u.profilePicture = newPic;
                break;
            }
        }

        saveAllUsers(users);
    }
}