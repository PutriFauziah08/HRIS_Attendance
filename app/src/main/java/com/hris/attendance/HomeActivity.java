package com.hris.attendance;

import static android.view.View.VISIBLE;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.LocationRequest;
import com.google.gson.Gson;
import com.hris.attendance.adapter.AttendanceHistoryAdapter;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.AttendanceHistoryData;
import com.hris.attendance.model.AttendanceStatusData;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;
import com.hris.attendance.network.ApiClient;
import com.hris.attendance.network.ApiService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView nameEmployee, positionEmp, currentDate, currentTime, tvLocation, tvEmpty;
    private ImageView profileEmployee, imgEmpty;

    private RelativeLayout btnCheckin, btnCheckout;

    private LinearLayout layoutEmptyHistory, navHome, navReqAttendance, navHistory, navProfile;

    private RecyclerView rvHistory;

    private ImageView iconHome, iconReqAttendance, iconHistory, iconProfile;

    private TextView textHome, textReqAttendance, textHistory, textProfile;
    private FusedLocationProviderClient fusedLocationClient;

    private static final int LOCATION_PERMISSION_REQUEST = 100;

    private double latitude = 0.0;

    private double longitude = 0.0;


    private ApiService apiService;

    private LoginData loginData;

    Calendar cal = Calendar.getInstance();

    private String currDate, startDate, endDate, token, photoUrl;

    private Date today;

    CustomProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_page);

        apiService = ApiClient.getService();

        progressDialog = new CustomProgressDialog(this);

        nameEmployee = (TextView) findViewById(R.id.nameEmployee);

        positionEmp = (TextView) findViewById(R.id.positionEmployee);

        profileEmployee = (ImageView) findViewById(R.id.profileEmployee);

        currentDate = (TextView) findViewById(R.id.currentDate);

        currentTime = (TextView) findViewById(R.id.currentTime);

        tvLocation = (TextView) findViewById(R.id.tvLocation);

        rvHistory = (RecyclerView) findViewById(R.id.rvHistory);

        layoutEmptyHistory = (LinearLayout) findViewById(R.id.layoutEmptyHistory);

        imgEmpty = (ImageView) findViewById(R.id.imgEmpty);

        tvEmpty = (TextView) findViewById(R.id.tvEmpty);

        btnCheckin = (RelativeLayout) findViewById(R.id.btnCheckin);
        btnCheckin.setOnClickListener(this);

        btnCheckout = (RelativeLayout)  findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(this);

        String loginDataJson = getIntent().getStringExtra("loginData");
        Log.d("HomeActivity", "Raw loginDataJson: " + loginDataJson);

        token = "Bearer " + GlobalVar.token;

        try {
            loginData = new Gson().fromJson(loginDataJson, LoginData.class);
            if (loginData != null && loginData.getUser() != null) {
                nameEmployee.setText(loginData.getUser().getName());
                positionEmp.setText(loginData.getUser().getPosition());

                photoUrl = loginData.getUser().getPhoto_url();

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        today = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        currDate = sdf.format(today);
        currentDate.setText(currDate);

        SimpleDateFormat sdftime = new SimpleDateFormat("hh:mm a", new Locale("id", "ID"));
        String currTime = sdftime.format(new Date());
        currentTime.setText(currTime);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        checkLocationPermission();

        ImageView profileImage = (ImageView) findViewById(R.id.profileEmployee);

        Glide.with(this)
                .load(photoUrl)
                .error(R.drawable.img_profile)
                .circleCrop()
                .into(profileImage);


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

        setActiveMenu(navHome);

    }

    @Override
    protected void onResume() {
        super.onResume();
        checkLocationPermission();
        checkStatusAttendance();
        getHistoryHome();
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        } else {
            getLastLocation();
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission();
            return;
        }

        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 1000
        ).build();

        fusedLocationClient.requestLocationUpdates(locationRequest, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null) return;
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();

                    Log.d("LocationDebug", "Latitude: " + latitude + ", Longitude: " + longitude);

                    getAddressFromLocation(latitude, longitude);
                    fusedLocationClient.removeLocationUpdates(this);
                }
            }
        }, Looper.getMainLooper());
    }

    private void getAddressFromLocation(double latitude, double longitude) {
        new Thread(() -> {
            String apiKey = "ee7fd07056324501a9eb454eac65a2f9";
            String url = "https://api.opencagedata.com/geocode/v1/json?q="
                    + latitude + "+" + longitude
                    + "&key=" + apiKey
                    + "&language=id"
                    + "&no_annotations=1";

            try {
                URL apiUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) apiUrl.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray results = jsonResponse.getJSONArray("results");

                String formatted = "Alamat tidak ditemukan";
                if (results.length() > 0) {
                    JSONObject firstResult = results.getJSONObject(0);
                    formatted = firstResult.getString("formatted");
                }

                String finalFormatted = formatted;
                runOnUiThread(() -> tvLocation.setText(finalFormatted));

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> tvLocation.setText("Gagal mengambil alamat"));
            }
        }).start();
    }

    private void checkStatusAttendance(){
        progressDialog.show();

        Call<BaseResponse<AttendanceStatusData>> call = apiService.getAttendanceStatus(token);

        call.enqueue(new Callback<BaseResponse<AttendanceStatusData>>() {
            @Override
            public void onResponse(Call<BaseResponse<AttendanceStatusData>> call, Response<BaseResponse<AttendanceStatusData>> response) {
                progressDialog.hide();

                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse<AttendanceStatusData> baseResponse = response.body();

                    if (baseResponse.isSuccess()) {
                        if (baseResponse.getData().getStatus().equalsIgnoreCase("clockin") && baseResponse.getData().getNext_action().equalsIgnoreCase("clockout")){
                            btnCheckin.setEnabled(false);
                            btnCheckout.setEnabled(true);

                        }else{
                            btnCheckin.setEnabled(true);
                            btnCheckout.setEnabled(false);
                        }

                    } else {
                        new CustomMessageDialog(HomeActivity.this, baseResponse.getMessage()).show();
                    }
                } else {
                    new CustomMessageDialog(HomeActivity.this, "Gagal " + response.code()).show();
                    Log.e("AttendanceStatusError", "Response: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<AttendanceStatusData>> call, Throwable t) {
                progressDialog.hide();
                new CustomMessageDialog(HomeActivity.this, "Terjadi Kesalahan " + t.getMessage()).show();
                Log.e("LoginFailure", "Error: ", t);
            }
        });
    }

    private void getHistoryHome(){
        progressDialog.show();

        cal.add(Calendar.DAY_OF_YEAR, -2);
        SimpleDateFormat sdfOut = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        startDate = sdfOut.format(cal.getTime());
        Log.d("Tanggal", "2 hari sebelum: " + startDate);

        endDate = sdfOut.format(today);

        Call<BaseResponse<AttendanceHistoryData>> call = apiService.getAttendanceHistory(
                token,
                1,
                6,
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
                            rvHistory.setVisibility(View.GONE);
                            layoutEmptyHistory.setVisibility(VISIBLE);

                        }else{
                            rvHistory.setVisibility(VISIBLE);
                            layoutEmptyHistory.setVisibility(View.GONE);

                            AttendanceHistoryAdapter adapter = new AttendanceHistoryAdapter(HomeActivity.this, attendanceList,
                                    new AttendanceHistoryAdapter.OnItemClickListener() {
                                        @Override
                                        public void onItemClick(AttendanceHistoryData.AttendanceItem item) {
                                            Intent intent = new Intent(HomeActivity.this, AttendanceHistoryDetailActivity.class);
                                            String itemJson = new Gson().toJson(item);
                                            intent.putExtra("attendanceItem", itemJson);
                                            intent.putExtra("loginData", loginData);
                                            startActivity(intent);
                                        }
                                    });

                            rvHistory.setLayoutManager(new LinearLayoutManager(HomeActivity.this));
                            rvHistory.setAdapter(adapter);
                        }


                    } else {
                        new CustomMessageDialog(HomeActivity.this, baseResponse.getMessage()).show();
                    }
                } else {
                    new CustomMessageDialog(HomeActivity.this, "Gagal " + response.code()).show();
                    Log.e("LoginError", "Response: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BaseResponse<AttendanceHistoryData>> call, Throwable t) {
                progressDialog.hide();
                new CustomMessageDialog(HomeActivity.this, "Terjadi Kesalahan " + t.getMessage()).show();
                Log.e("LoginFailure", "Error: ", t);
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnCheckin || v.getId() == R.id.btnCheckout){
            Intent intent = new Intent(this, AttendanceCaptureActivity.class);
            if (v.getId() == R.id.btnCheckin) {
                intent.putExtra("type", "checkin");
            }else{
                intent.putExtra("type", "checkout");
            }
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", latitude);
            intent.putExtra("longitude", longitude);
            startActivity(intent);

        } else if (v.getId() == R.id.nav_home){
            setActiveMenu(navHome);

            Intent intent = new Intent(HomeActivity.this, HomeActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", latitude);
            intent.putExtra("longitude", longitude);
            startActivity(intent);

        } else if (v.getId() == R.id.nav_reqattendance){
            setActiveMenu(navReqAttendance);

            Intent intent = new Intent(HomeActivity.this, AttendanceRequestActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", latitude);
            intent.putExtra("longitude", longitude);
            startActivity(intent);

        } else if (v.getId() == R.id.nav_history){
            setActiveMenu(navHistory);

            Intent intent = new Intent(HomeActivity.this, AttendanceHistoryActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", latitude);
            intent.putExtra("longitude", longitude);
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


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                showPermissionDeniedDialog();
            }
        }
    }

    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Izin Lokasi Diperlukan")
                .setMessage("Untuk menggunakan fitur absensi, izinkan akses lokasi. Buka pengaturan untuk mengaktifkan.")
                .setCancelable(false)
                .setPositiveButton("Buka Pengaturan", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                .show();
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

