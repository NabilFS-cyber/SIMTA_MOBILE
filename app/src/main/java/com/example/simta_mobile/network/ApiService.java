package com.example.simta_mobile.network;

import com.example.simta_mobile.data.model.LoginRequest;
import com.example.simta_mobile.data.model.LoginResponse;
import com.example.simta_mobile.data.model.ProposalResponse;
import com.example.simta_mobile.data.model.GuidanceResponse;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.GuidanceRequest;
import com.example.simta_mobile.data.model.AddProposalRequest;
import com.example.simta_mobile.data.model.ScheduleResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Header;
import retrofit2.http.PATCH;

public interface ApiService {
    
    // Endpoint Autentikasi
    @POST("auth/v1/token?grant_type=password")
    Call<com.example.simta_mobile.data.model.SupabaseAuthResponse> login(@Body LoginRequest loginRequest);

    @retrofit2.http.PUT("auth/v1/user")
    Call<com.google.gson.JsonObject> ubahPassword(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    @GET("rest/v1/users?select=*&order=created_at.desc")
    Call<java.util.List<LoginResponse.UserData>> getAllUsers(@Header("Authorization") String token);

    @GET("rest/v1/users?select=*")
    Call<java.util.List<LoginResponse.UserData>> getUserProfile(
        @Header("Authorization") String token,
        @retrofit2.http.Query("id") String idEq
    );

    // Endpoint Proposal
    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @GET("rest/v1/proposals?select=*,dsn:users!dsn_id(name)")
    Call<ProposalResponse> getMyProposal(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("mhs_id") String mhsIdEq
    );

    @GET("rest/v1/proposals?select=*,dsn:users!dsn_id(name)&order=id.desc")
    Call<com.example.simta_mobile.data.model.ProposalListResponse> getMyProposalsList(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("mhs_id") String mhsIdEq
    );

    @GET("rest/v1/proposals?select=*,mhs:users!mhs_id(name,nim_nip),dsn:users!dsn_id(name)&order=id.desc")
    Call<com.example.simta_mobile.data.model.ProposalListResponse> getAllProposals(@Header("Authorization") String token);

    @PATCH("rest/v1/proposals")
    Call<BaseResponse> updateProposalStatus(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("id") String idEq, 
        @Body com.example.simta_mobile.data.model.UpdateStatusRequest request
    );

    @PATCH("rest/v1/proposals")
    Call<BaseResponse> assignDosen(@Header("Authorization") String token, @retrofit2.http.Query("id") String idEq, @Body com.example.simta_mobile.data.model.AssignDosenRequest request);

    @PATCH("rest/v1/proposals")
    Call<BaseResponse> assignDosenJson(@Header("Authorization") String token, @retrofit2.http.Query("id") String idEq, @Body com.google.gson.JsonObject request);

    @GET("rest/v1/users?role=eq.dsn&select=id,name,nim_nip,email")
    Call<java.util.List<com.example.simta_mobile.data.model.Dosen>> getDaftarDosen(@Header("Authorization") String token);

    @POST("rest/v1/proposals")
    Call<BaseResponse> addProposal(@Header("Authorization") String token, @Body AddProposalRequest request);

    @PATCH("rest/v1/proposals")
    Call<BaseResponse> updateProposal(@Header("Authorization") String token, @retrofit2.http.Query("id") String idEq, @Body AddProposalRequest request);

    // Endpoint Penjadwalan
    @GET("rest/v1/schedules?select=*,proposals(judul,mhs:users!mhs_id(name))&order=id.desc")
    Call<ScheduleResponse> getSchedules(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("proposal_id") String propIdEq
    );

    @POST("rest/v1/schedules")
    Call<BaseResponse> addSchedule(@Header("Authorization") String token, @Body com.example.simta_mobile.data.model.AddScheduleRequest request);

    // Endpoint Dokumen Akhir
    @POST("storage/v1/object/dokumen_simta/{filename}")
    Call<com.example.simta_mobile.data.model.UploadResponse> uploadFile(
        @Header("Authorization") String token, 
        @Path("filename") String filename,
        @Body okhttp3.RequestBody file
    );

    @POST("rest/v1/dokumen_akhir")
    Call<BaseResponse> recordDocument(@Header("Authorization") String token, @Body com.example.simta_mobile.data.model.DocumentRecordRequest request);

    @PATCH("rest/v1/dokumen_akhir")
    Call<BaseResponse> updateDocumentJson(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("id") String idEq, 
        @Body com.google.gson.JsonObject request
    );

    // Endpoint Log Bimbingan
    @GET("rest/v1/log_bimbingan?order=tanggal.desc")
    Call<GuidanceResponse> getGuidanceLogs(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("proposal_id") String propIdEq
    );

    @POST("rest/v1/log_bimbingan")
    Call<BaseResponse> addGuidanceLog(@Header("Authorization") String token, @Body GuidanceRequest request);

    @PATCH("rest/v1/log_bimbingan")
    Call<BaseResponse> validateGuidanceLog(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("id") String idEq, 
        @Body com.example.simta_mobile.data.model.ValidateGuidanceRequest request
    );

    // Endpoint Dosen
    @GET("rest/v1/proposals?status=not.in.(rejected,pending,proposal_submitted)&select=*,mhs:users!mhs_id(name,nim_nip)")
    Call<com.example.simta_mobile.data.model.ProposalListResponse> getProposalsByDosen(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("dsn_id") String dsnIdEq
    );

    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @POST("rest/v1/rpc/get_dosen_stats")
    Call<com.example.simta_mobile.data.model.DosenStatsResponse> getDosenStats(
        @Header("Authorization") String token, 
        @Body java.util.Map<String, String> bodyParams
    );

    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @POST("rest/v1/rpc/get_mahasiswa_monitoring")
    Call<com.example.simta_mobile.data.model.MonitoringResponse> getMonitoring(
        @Header("Authorization") String token,
        @Body java.util.Map<String, String> bodyParams
    );

    @PATCH("rest/v1/proposals")
    Call<BaseResponse> updateKelayakanTahap(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("id") String idEq, 
        @Body com.google.gson.JsonObject request
    );

    @POST("rest/v1/grades")
    Call<BaseResponse> inputNilai(@Header("Authorization") String token, @Body com.example.simta_mobile.data.model.GradeRequest request);

    @GET("rest/v1/grades")
    Call<com.google.gson.JsonObject> getGrades(
        @Header("Authorization") String token,
        @retrofit2.http.Query("proposal_id") String propIdEq,
        @retrofit2.http.Query("jenis_sidang") String jenisEq
    );

    @GET("rest/v1/grades")
    Call<com.example.simta_mobile.data.model.GradeListResponse> getAllGrades(
        @Header("Authorization") String token,
        @retrofit2.http.Query("proposal_id") String propIdEq
    );

    @GET("rest/v1/grades")
    Call<com.example.simta_mobile.data.model.GradeListResponse> getAllGradesGlobally(
        @Header("Authorization") String token
    );

    // === ADMIN ENDPOINTS ===
    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @POST("rest/v1/rpc/get_admin_stats")
    Call<com.example.simta_mobile.data.model.AdminStatsResponse> getAdminStats(
        @Header("Authorization") String token,
        @Body java.util.Map<String, String> bodyParams
    );

    @GET("rest/v1/dokumen_akhir?select=*,proposals(judul,mhs:users!mhs_id(name))&order=tanggal_upload.desc")
    Call<com.example.simta_mobile.data.model.DocumentListResponse> getAllDocuments(@Header("Authorization") String token);

    @PATCH("rest/v1/dokumen_akhir")
    Call<BaseResponse> verifyDocument(
        @Header("Authorization") String token, 
        @retrofit2.http.Query("id") String idEq, 
        @Body com.example.simta_mobile.data.model.VerifyDocumentRequest request
    );

    @GET("rest/v1/dokumen_akhir?order=tanggal_upload.desc")
    Call<com.example.simta_mobile.data.model.DocumentListResponse> getDocumentsByProposal(
        @Header("Authorization") String token,
        @retrofit2.http.Query("proposal_id") String propIdEq
    );

    @POST("rest/v1/rpc/admin_create_user")
    Call<BaseResponse> adminCreateUser(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    @POST("rest/v1/rpc/admin_update_user")
    Call<BaseResponse> adminUpdateUser(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    @POST("rest/v1/rpc/admin_delete_user")
    Call<BaseResponse> adminDeleteUser(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    @POST("rest/v1/rpc/admin_reset_password")
    Call<BaseResponse> adminResetPassword(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    @POST("rest/v1/rpc/admin_reset_global")
    Call<BaseResponse> adminResetGlobal(@Header("Authorization") String token, @Body com.google.gson.JsonObject body);

    @POST("rest/v1/rpc/admin_reset_user")
    Call<BaseResponse> adminResetUser(
        @Header("Authorization") String token,
        @Body com.google.gson.JsonObject request
    );

    // === KAPRODI ENDPOINTS ===
    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @POST("rest/v1/rpc/get_kaprodi_stats")
    Call<com.example.simta_mobile.data.model.KaprodiStatsResponse> getKaprodiStats(
        @Header("Authorization") String token,
        @Body java.util.Map<String, String> bodyParams
    );

    // === KOORDINATOR ENDPOINTS ===
    @retrofit2.http.Headers("Accept: application/vnd.pgrst.object+json")
    @POST("rest/v1/rpc/get_koordinator_stats")
    Call<com.example.simta_mobile.data.model.KoorStatsResponse> getKoorStats(
        @Header("Authorization") String token,
        @Body java.util.Map<String, String> bodyParams
    );
}
