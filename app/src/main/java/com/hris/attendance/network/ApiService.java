package com.hris.attendance.network;


import com.hris.attendance.model.AttendanceActionData;
import com.hris.attendance.model.AttendanceHistoryData;
import com.hris.attendance.model.AttendanceRequestData;
import com.hris.attendance.model.AttendanceStatusData;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.LoginData;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    // LOGIN
    @FormUrlEncoded
    @POST("app/auth/login")
    Call<BaseResponse<LoginData>> login(
            @Field("email") String email,
            @Field("password") String password
    );

    // ATTENDANCE HISTORY
    @GET("app/attendance/history")
    Call<BaseResponse<AttendanceHistoryData>> getAttendanceHistory(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("start_date") String startDate,
            @Query("end_date") String endDate
    );

    // ATTENDANCE STATUS
    @GET("app/attendance/status")
    Call<BaseResponse<AttendanceStatusData>> getAttendanceStatus(
            @Header("Authorization") String token
    );

    // ATTENDANCE START
    @Multipart
    @POST("app/attendance/start")
    Call<BaseResponse<AttendanceActionData>> startAttendance(
            @Header("Authorization") String token,
            @Part("latitude") RequestBody latitude,
            @Part("longitude") RequestBody longitude,
            @Part MultipartBody.Part photo
    );

    // ATTENDANCE END
    @Multipart
    @POST("app/attendance/end")
    Call<BaseResponse<AttendanceActionData>> endAttendance(
            @Header("Authorization") String token,
            @Part("latitude") RequestBody latitude,
            @Part("longitude") RequestBody longitude,
            @Part MultipartBody.Part photo
    );

    // ATTENDANCE REQUEST LIST
    @GET("app/attendance/request")
    Call<BaseResponse<AttendanceRequestData>> getAttendanceRequests(
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("limit") int limit
    );

    // ATTENDANCE REQUEST CREATE
    @POST("app/attendance/request")
    Call<BaseResponse<AttendanceRequestData>> createAttendanceRequest(
            @Header("Authorization") String token,
            @Field("request_type") String request_type,
            @Field("description") String description,
            @Field("start_date") String start_date,
            @Field("end_date") String end_date,
            @Field("latitude") String latitude,
            @Field("longitude") String longitude

    );
}
