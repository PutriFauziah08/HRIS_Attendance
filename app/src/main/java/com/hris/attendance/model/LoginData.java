package com.hris.attendance.model;

import java.io.Serializable;

public class LoginData implements Serializable {
    private String token;
    private User user;

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }

    // Inner class User harus juga Serializable
    public static class User implements Serializable {
        private int id;
        private String name;
        private String email;
        private String photo_url;
        private String position;

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPhoto_url() {
            return photo_url;
        }

        public String getPosition() {
            return position;
        }
    }
}
