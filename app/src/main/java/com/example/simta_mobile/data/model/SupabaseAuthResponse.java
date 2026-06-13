package com.example.simta_mobile.data.model;

public class SupabaseAuthResponse {
    private String access_token;
    private User user;

    public String getAccessToken() { return access_token; }
    public User getUser() { return user; }

    public static class User {
        private String id;
        private String email;

        public String getId() { return id; }
        public String getEmail() { return email; }
    }
}
