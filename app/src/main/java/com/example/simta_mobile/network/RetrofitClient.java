package com.example.simta_mobile.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    public static final String SUPABASE_URL = "https://muuevajoawrdbctslqhv.supabase.co/";
    public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im11dWV2YWpvYXdyZGJjdHNscWh2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODA3MzkxMjksImV4cCI6MjA5NjMxNTEyOX0.m4TmQzFxeQ4HjcTUGkQE4voy0l3d6-XMLlxD9NsjMl4";
    public static final String BASE_URL = SUPABASE_URL;
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            okhttp3.Interceptor headerInterceptor = chain -> {
                okhttp3.Request original = chain.request();
                okhttp3.Request.Builder requestBuilder = original.newBuilder()
                        .header("apikey", SUPABASE_ANON_KEY)
                        .method(original.method(), original.body());
                
                if (original.header("Authorization") == null) {
                    requestBuilder.header("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                }

                okhttp3.Request newRequest = requestBuilder.build();
                okhttp3.Response response = chain.proceed(newRequest);
                
                // --- INTERCEPTOR SHIM: Mengubah Response Supabase agar sesuai dengan Format BaseResponse Node.js ---
                if (response.isSuccessful() && response.body() != null) {
                    String path = newRequest.url().encodedPath();
                    
                    // Jangan ubah endpoint autentikasi atau pengambilan data pengguna mentah
                    if (path.contains("/auth/v1/token") || path.contains("/rest/v1/users")) {
                        return response;
                    }
                    
                    String bodyString = response.body().string();
                    String newBodyString = bodyString;
                    
                    if (newRequest.method().equals("GET") || path.contains("/rpc/")) {
                        // Jika berupa JSON array atau object, bungkus dalam format { success: true, data: ... }
                        if (bodyString.trim().startsWith("[") || bodyString.trim().startsWith("{")) {
                            newBodyString = "{\"success\": true, \"data\": " + bodyString + "}";
                        } else {
                            newBodyString = "{\"success\": true, \"data\": null}";
                        }
                    } else if (newRequest.method().equals("POST") && path.contains("/storage/v1/object")) {
                        // Ekstrak nama file dari URL dan buat URL publik
                        String filename = path.substring(path.lastIndexOf('/') + 1);
                        String fileUrl = SUPABASE_URL + "storage/v1/object/public/dokumen_simta/" + filename;
                        newBodyString = "{\"success\": true, \"file_path\": \"" + fileUrl + "\"}";
                    } else {
                        // Untuk metode POST / PATCH / DELETE lainnya
                        newBodyString = "{\"success\": true, \"message\": \"Operasi berhasil\"}";
                    }
                    
                    okhttp3.ResponseBody newBody = okhttp3.ResponseBody.create(response.body().contentType(), newBodyString);
                    return response.newBuilder()
                            .code(200)
                            .message("OK")
                            .body(newBody)
                            .build();
                }
                
                return response;
            };

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .addInterceptor(headerInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}
