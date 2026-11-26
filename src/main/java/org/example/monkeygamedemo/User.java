package org.example.monkeygamedemo;


import java.util.HashMap;
import java.util.Map;

public class User {

    public String name;
    public String username;
    public String email;
    public String phone;
    public String password;
    public String profilePicture;

    public Map<Integer, levelStats> levelStats;

    // DEFAULT picture
    public static final String DEFAULT_PICTURE = "blue.png";

    // EMPTY Constructor
    public User() {
        this.name = "";
        this.username = "";
        this.email = "";
        this.phone = "";
        this.password = "";
        this.profilePicture = DEFAULT_PICTURE;
        this.levelStats = new HashMap<>();
    }

    // FULL Constructor
    public User(String name, String username, String email,
                String phone, String password, String profilePicture) {

        this.name = name;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.profilePicture = profilePicture;
        this.levelStats = new HashMap<>();
    }
}

