package org.example.monkeygamedemo;

import java.io.*;
import java.util.*;

/**
 * Simple text-based storage for users.
 * Each user is stored on one line in this format:
 *
 * name|username|email|phone|password|profilePicture
 */

// simple file-based "database" for user accounts
// everything here is stored in users.txt in a very lightweight format
public class AccountDatabase {

    // where I store all user accounts + where I store the last logged-in username
    private static final String FILE_PATH = "users.txt";
    private static final String SESSION_FILE = "session.txt";

    // ---------------------------------------------------------------------
    //  Load all users from file
    // ---------------------------------------------------------------------

    // read all users from users.txt and turn them into User objects
    // each line = one user, split by "|" into the six fields
    private static List<User> loadUsers() {
        List<User> users = new ArrayList<>();

        // if the file doesn't exist yet, no users exist -> return empty list
        File file = new File(FILE_PATH);
        if (!file.exists()) return users;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            // read each line and rebuild a User from it
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");

                if (p.length != 6) continue;

                User u = new User(
                        p[0],  // name
                        p[1],  // username
                        p[2],  // email
                        p[3],  // phone
                        p[4],  // password
                        p[5]   // profilePicture
                );

                users.add(u);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return users;
    }

    // ---------------------------------------------------------------------
    //  Save all users to file
    // ---------------------------------------------------------------------

    // overwrite users.txt with the full updated list of users
    // basically re-saves the entire database every time
    private static void saveUsers(List<User> users) {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH))) {

            for (User u : users) {
                // write each user as one long "|" separated line
                bw.write(
                        u.name + "|" +
                                u.username + "|" +
                                u.email + "|" +
                                u.phone + "|" +
                                u.password + "|" +
                                u.profilePicture
                );
                bw.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------------------------------------------------------------------
    //  Add new user
    // ---------------------------------------------------------------------

    // add a new user IF the username is not taken
    // returns false if someone already has that username
    public static boolean addUser(User newUser) {

        List<User> users = loadUsers();

        // check if the username is already used (case-insensitive)
        for (User u : users) {
            if (u.username.equalsIgnoreCase(newUser.username)) {
                return false; // username taken
            }
        }

        users.add(newUser);
        saveUsers(users);
        return true;
    }

    // ---------------------------------------------------------------------
    //  Find user by username
    // ---------------------------------------------------------------------

    // lookup a user by username (case-insensitive)
    // returns the User or null if not found
    public static User findUser(String username) {

        for (User u : loadUsers()) {
            if (u.username.equalsIgnoreCase(username)) {
                return u;
            }
        }

        return null;
    }

    // ---------------------------------------------------------------------
    //  Login check
    // ---------------------------------------------------------------------

    // simple login check: find user with matching username + password
    public static User checkLogin(String username, String password) {

        for (User u : loadUsers()) {
            if (u.username.equalsIgnoreCase(username) &&
                    u.password.equals(password)) {
                return u;
            }
        }

        return null;
    }

    // ---------------------------------------------------------------------
    //  Update user name or phone (email identifies the account)
    // ---------------------------------------------------------------------

    // update a user's name/phone using their email as the identifier
    // (email is unique so it's safe to match by it)
    public static boolean updateUserInfo(String email, String newName, String newPhone) {

        List<User> users = loadUsers();
        boolean updated = false;

        for (User u : users) {
            // found the correct account -> update fields
            if (u.email.equalsIgnoreCase(email)) {
                u.name = newName;
                u.phone = newPhone;
                updated = true;
                break;
            }
        }

        if (updated) saveUsers(users);
        return updated;
    }

    // ---------------------------------------------------------------------
    //  Update profile picture
    // ---------------------------------------------------------------------

    // change the stored profile picture path for a user
    public static boolean updateProfilePicture(String email, String newPath) {

        List<User> users = loadUsers();
        boolean updated = false;

        for (User u : users) {
            if (u.email.equalsIgnoreCase(email)) {
                u.profilePicture = newPath;
                updated = true;
                break;
            }
        }

        if (updated) saveUsers(users);
        return updated;
    }

    // ---------------------------------------------------------------------
    //  SESSION HANDLING
    // ---------------------------------------------------------------------

    // save the username of whoever is logged in so they stay logged in next time
    public static void saveSession(String username) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SESSION_FILE))) {
            // if username is null, wipe the file -> means "no user logged in"
            bw.write(username == null ? "" : username.trim());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // read the stored session username (if any)
    // returns null if nobody was logged in last time
    public static String loadSession() {
        File file = new File(SESSION_FILE);
        if (!file.exists()) return null;

        try (BufferedReader br = new BufferedReader(new FileReader(SESSION_FILE))) {
            String line = br.readLine();
            // empty file or blank line = no previous login
            if (line == null || line.isBlank()) return null;
            return line.trim();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}