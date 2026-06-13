package com.example.simta_mobile.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsManager {
    private static final String PREF_NAME = "simta_prefs";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public SharedPrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveToken(String token) {
        editor.putString(KEY_TOKEN, token);
        editor.apply();
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    public void saveUserId(String userId) {
        editor.putString(KEY_USER_ID, userId);
        editor.apply();
    }

    public String getUserId() {
        return sharedPreferences.getString(KEY_USER_ID, null);
    }

    public void saveUserRole(String role) {
        editor.putString(KEY_USER_ROLE, role);
        editor.apply();
    }

    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, "mhs");
    }

    public void clear() {
        editor.clear();
        editor.apply();
    }

    public void saveName(String name) {
        editor.putString("user_name", name);
        editor.apply();
    }

    public String getName() {
        return sharedPreferences.getString("user_name", null);
    }

    public void saveNimNip(String nimNip) {
        editor.putString("user_nim_nip", nimNip);
        editor.apply();
    }

    public String getNimNip() {
        return sharedPreferences.getString("user_nim_nip", null);
    }

    public void savePlottedProposal(int proposalId) {
        java.util.Set<String> plotted = new java.util.HashSet<>(sharedPreferences.getStringSet("plotted_proposals", new java.util.HashSet<>()));
        plotted.add(String.valueOf(proposalId));
        editor.putStringSet("plotted_proposals", plotted);
        editor.apply();
    }
    
    public boolean isProposalPlotted(int proposalId) {
        java.util.Set<String> plotted = sharedPreferences.getStringSet("plotted_proposals", new java.util.HashSet<>());
        return plotted.contains(String.valueOf(proposalId));
    }
}
