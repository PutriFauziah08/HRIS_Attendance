package com.hris.attendance;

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

import com.google.gson.Gson;
import com.hris.attendance.adapter.AttendanceHistoryAdapter;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.AttendanceHistoryData;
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

public class AttendanceHistoryActivity extends Activity implements View.OnClickListener {

    private RecyclerView rvHistoryList;

    private LinearLayout layoutEmptyHistory, navHome, navReqAttendance, navHistory, navProfile;

    private ImageView iconHome, iconReqAttendance, iconHistory, iconProfile;

    private TextView textHome, textReqAttendance, textHistory, textProfile;

    private TextView tvEmpty;

    private ImageView imgEmpty, btnBack;

    CustomProgressDialog progressDialog;

    ApiService apiService;

    Calendar cal = Calendar.getInstance();

    private Date today;

    private String currDate, startDate, endDate, token, photoUrl;

    LoginData loginData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.attendance_history_page);

        apiService = ApiClient.getService();

        progressDialog = new CustomProgressDialog(this);

        rvHistoryList = (RecyclerView) findViewById(R.id.rvListHistory);

        layoutEmptyHistory = (LinearLayout) findViewById(R.id.layoutEmptyHistory);

        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);

        tvEmpty = (TextView) findViewById(R.id.tvEmpty);

        btnBack = (ImageView) findViewById(R.id.btnBack);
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

        setActiveMenu(navHistory);

        Bundle data = getIntent().getExtras();
        if (data != null){
            loginData = (LoginData) getIntent().getSerializableExtra("loginData");

            token = "Bearer " + GlobalVar.token;
        }

    }

    @Override
    protected void onResume() {
        super.onResume();

        getHistoryHome();
    }

    private void getHistoryHome(){
        progressDialog.show();

        cal.add(Calendar.DAY_OF_YEAR, -30);
        SimpleDateFormat sdfOut = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        startDate = sdfOut.format(cal.getTime());

        Log.d("Tanggal", "30 hari sebelum: " + startDate);

        today = new Date();
        endDate = sdfOut.format(today);

        Call<BaseResponse<AttendanceHistoryData>> call = apiService.getAttendanceHistory(
                token,
                1,
                10,
                startDate,
                endDate
        );

        call.enqueue(new Callback<BaseResponse<AttendanceHistoryData>>() {
            @Override
            public void onResponse(Call<BaseResponse<AttendanceHistoryData>> call, Response<BaseResponse<AttendanceHistoryData>> response) {
                progressDialog.hide();

                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<AttendanceHistoryData> baseResponse = response.body();

                    if (baseResponse.isSuccess()) {
                        List<AttendanceHistoryData.AttendanceItem> attendanceList = baseResponse.getData().getData();

                        if (attendanceList == null || attendanceList.isEmpty()) {
                            rvHistoryList.setVisibility(View.GONE);
                            layoutEmptyHistory.setVisibility(View.VISIBLE);

                        }else{
                            rvHistoryList.setVisibility(View.VISIBLE);
                            layoutEmptyHistory.setVisibility(View.GONE);

                            AttendanceHistoryAdapter adapter = new AttendanceHistoryAdapter(AttendanceHistoryActivity.this, attendanceList,
                                    new AttendanceHistoryAdapter.OnItemClickListener() {
                                        @Override
                                        public void onItemClick(AttendanceHistoryData.AttendanceItem item) {
                                            Intent intent = new Intent(AttendanceHistoryActivity.this, AttendanceHistoryDetailActivity.class);
                                            String itemJson = new Gson().toJson(item);
                                            intent.putExtra("attendanceItem", itemJson);
                                            intent.putExtra("loginData", loginData);
                                            startActivity(intent);
                                        }
                                    });

                            rvHistoryList.setLayoutManager(new LinearLayoutManager(AttendanceHistoryActivity.this));
                            rvHistoryList.setAdapter(adapter);
                        }


                    } else {
                        new CustomMessageDialog(AttendanceHistoryActivity.this, baseResponse.getMessage()).show();
                    }
                } else {
                    new CustomMessageDialog(AttendanceHistoryActivity.this, "Gagal " + response.code()).show();
                    Log.e("LoginError", "Response: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<AttendanceHistoryData>> call, Throwable t) {
                progressDialog.hide();
                new CustomMessageDialog(AttendanceHistoryActivity.this, "Terjadi Kesalahan " + t.getMessage()).show();
                Log.e("LoginFailure", "Error: ", t);
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnBack){
            super.onBackPressed();
        }else if (v.getId() == R.id.nav_home){
            setActiveMenu(navHome);
            Intent intent = new Intent(AttendanceHistoryActivity.this, HomeActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_reqattendance){
            setActiveMenu(navReqAttendance);

            Intent intent = new Intent(AttendanceHistoryActivity.this, AttendanceRequestActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_history){
            setActiveMenu(navHistory);

            Intent intent = new Intent(AttendanceHistoryActivity.this, AttendanceHistoryActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);

        } else if (v.getId() == R.id.nav_profile){
            setActiveMenu(navProfile);

            new AlertDialog.Builder(this)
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