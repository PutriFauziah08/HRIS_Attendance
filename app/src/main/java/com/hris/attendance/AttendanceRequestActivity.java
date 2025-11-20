package com.hris.attendance;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.hris.attendance.adapter.AttendanceHistoryAdapter;
import com.hris.attendance.adapter.AttendanceRequestAdapter;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.AttendanceHistoryData;
import com.hris.attendance.model.AttendanceRequestData;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;
import com.hris.attendance.network.ApiClient;
import com.hris.attendance.network.ApiService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceRequestActivity extends Activity implements View.OnClickListener {

    private FloatingActionButton btnRequest;

    private LinearLayout layoutEmptyRequest, navHome, navReqAttendance, navHistory, navProfile;

    private ImageView iconHome, iconReqAttendance, iconHistory, iconProfile, imgEmpty, btnBack;

    private TextView textHome, textReqAttendance, textHistory, textProfile, tvDescRequest, tvRequest, tvEmpty;

    private RecyclerView rvRequestList;

    private String token;

    CustomProgressDialog progressDialog;

    ApiService apiService;

    LoginData loginData;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.attendance_request_page);

        apiService = ApiClient.getService();

        progressDialog = new CustomProgressDialog(this);

        tvDescRequest = (TextView) findViewById(R.id.tvDescRequest);
        tvRequest = (TextView) findViewById(R.id.tvRequest);
        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);
        tvEmpty = (TextView) findViewById(R.id.tvEmpty);

        rvRequestList = (RecyclerView) findViewById(R.id.rvRequestList);

        layoutEmptyRequest = (LinearLayout) findViewById(R.id.layoutEmptyRequest);

        btnRequest = findViewById(R.id.btnRequest);
        btnRequest.setOnClickListener(this);

        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(this);

        LinearLayout layoutNavbar = (LinearLayout) findViewById(R.id.layoutNavbar);
        layoutNavbar.setVisibility(VISIBLE);

        navHome = (LinearLayout) findViewById(R.id.nav_home);
        navHome.setOnClickListener(this);

        navReqAttendance = (LinearLayout) findViewById(R.id.nav_reqattendance);
        navReqAttendance.setOnClickListener(this);

        navHistory = (LinearLayout) findViewById(R.id.nav_history);
        navHistory.setOnClickListener(this);

        navProfile= (LinearLayout) findViewById(R.id.nav_profile);
        navProfile.setOnClickListener(this);

        iconHome = findViewById(R.id.icon_home);
        iconReqAttendance = findViewById(R.id.icon_reqattendance);
        iconHistory = findViewById(R.id.icon_history);
        iconProfile = findViewById(R.id.icon_profile);

        textHome = findViewById(R.id.text_home);
        textReqAttendance = findViewById(R.id.text_reqattendance);
        textHistory = findViewById(R.id.text_history);
        textProfile = findViewById(R.id.text_profile);

        setActiveMenu(navReqAttendance);

        Bundle data = getIntent().getExtras();
        if (data != null){
            loginData = (LoginData) getIntent().getSerializableExtra("loginData");

            token = "Bearer " + GlobalVar.token;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        getRequestList();
    }

    private void getRequestList(){
        progressDialog.show();

        Call<BaseResponse<AttendanceRequestData>> call = apiService.getAttendanceRequests(
                token,
                1,
                10
        );

        call.enqueue(new Callback<BaseResponse<AttendanceRequestData>>() {
            @Override
            public void onResponse(Call<BaseResponse<AttendanceRequestData>> call, Response<BaseResponse<AttendanceRequestData>> response) {
                progressDialog.hide();

                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<AttendanceRequestData> baseResponse = response.body();

                    if (baseResponse.isSuccess()) {
                        List<AttendanceRequestData.RequestItem> attendanceList = baseResponse.getData().getData();

                        if (attendanceList == null || attendanceList.isEmpty()) {
                            rvRequestList.setVisibility(GONE);
                            layoutEmptyRequest.setVisibility(VISIBLE);
                        }else{
                            rvRequestList.setVisibility(View.VISIBLE);
                            layoutEmptyRequest.setVisibility(GONE);

                            AttendanceRequestAdapter adapter = new AttendanceRequestAdapter(AttendanceRequestActivity.this, attendanceList,
                                    new AttendanceRequestAdapter.OnItemClickListener() {
                                        @Override
                                        public void onItemClick(AttendanceRequestData.RequestItem item) {
                                            Intent intent = new Intent(AttendanceRequestActivity.this, AttendanceRequestInputActivity.class);
                                            String itemJson = new Gson().toJson(item);
                                            intent.putExtra("isDetail", true);
                                            intent.putExtra("attendanceItem", itemJson);
                                            intent.putExtra("loginData", loginData);
                                            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
                                            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
                                            startActivity(intent);
                                        }
                                    });

                            rvRequestList.setLayoutManager(new LinearLayoutManager(AttendanceRequestActivity.this));
                            rvRequestList.setAdapter(adapter);
                        }
                    } else {
                        new CustomMessageDialog(AttendanceRequestActivity.this, baseResponse.getMessage()).show();
                    }
                } else {
                    new CustomMessageDialog(AttendanceRequestActivity.this, "Gagal " + response.code()).show();
                    Log.e("LoginError", "Response: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<AttendanceRequestData>> call, Throwable t) {
                progressDialog.hide();
                new CustomMessageDialog(AttendanceRequestActivity.this, "Terjadi Kesalahan " + t.getMessage()).show();
                Log.e("LoginFailure", "Error: ", t);
            }
        });
    }


    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnRequest){
            Intent intent = new Intent(AttendanceRequestActivity.this, AttendanceRequestInputActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.btnBack){
            super.onBackPressed();

        } else if (v.getId() == R.id.nav_home){
            setActiveMenu(navHome);

            Intent intent = new Intent(AttendanceRequestActivity.this, HomeActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_reqattendance){
            setActiveMenu(navReqAttendance);

            Intent intent = new Intent(AttendanceRequestActivity.this, AttendanceRequestActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_history){
            setActiveMenu(navHistory);

            Intent intent = new Intent(AttendanceRequestActivity.this, AttendanceHistoryActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_profile){
            setActiveMenu(navProfile);            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Apakah kamu yakin ingin keluar dari aplikasi?")
                    .setPositiveButton("Ya", (dialog, which) -> logoutUser())
                    .setNegativeButton("Batal", null)
                    .show();
        }
    }

    private void logoutUser() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setActiveMenu(LinearLayout activeMenu) {
        resetMenu();

        if (activeMenu == navHome) {
            iconHome.setColorFilter(getColor(R.color.colorPrimaryDark));
            textHome.setTextColor(getColor(R.color.colorPrimaryDark));

        } else if (activeMenu == navReqAttendance) {
            iconReqAttendance.setColorFilter(getColor(R.color.colorPrimaryDark));
            textReqAttendance.setTextColor(getColor(R.color.colorPrimaryDark));

        } else if (activeMenu == navHistory) {
            iconHistory.setColorFilter(getColor(R.color.colorPrimaryDark));
            textHistory.setTextColor(getColor(R.color.colorPrimaryDark));

        } else if (activeMenu == navProfile) {
            iconProfile.setColorFilter(getColor(R.color.colorPrimaryDark));
            textProfile.setTextColor(getColor(R.color.colorPrimaryDark));
        }
    }

    private void resetMenu() {
        int inactiveColor = (getColor(R.color.black));
        iconHome.setColorFilter(inactiveColor);
        iconReqAttendance.setColorFilter(inactiveColor);
        iconHistory.setColorFilter(inactiveColor);
        iconProfile.setColorFilter(inactiveColor);

        textHome.setTextColor(inactiveColor);
        textReqAttendance.setTextColor(inactiveColor);
        textHistory.setTextColor(inactiveColor);
        textProfile.setTextColor(inactiveColor);
    }
}