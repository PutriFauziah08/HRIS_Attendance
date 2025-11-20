package com.hris.attendance;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.gson.Gson;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.AttendanceActionData;
import com.hris.attendance.model.AttendanceStatusData;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;
import com.hris.attendance.network.ApiClient;
import com.hris.attendance.network.ApiService;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceCheckinActivity extends Activity implements View.OnClickListener {

    private LinearLayout btnDate, btnTime;
    private TextView tvIDEmployee, tvName, tvPosition, tvStart, tvDate, tvTime, tvLocation;
    private EditText etIDEmployee, etName, etPosition;
    private Button btnSubmit;
    Calendar calendar = Calendar.getInstance();
    SimpleDateFormat dateFormat, timeFormat;
    private MapView osmMap;
    private double latitude = 0.0;
    private double longitude = 0.0;
    private String token, profileUrl, typeAttendance;
    private Uri imageUri;
    LoginData loginData;
    ApiService apiService;
    CustomProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.attendance_checkin_page);

        apiService = ApiClient.getService();
        progressDialog = new CustomProgressDialog(this);

        etIDEmployee = findViewById(R.id.etIDEmployee);
        etName = findViewById(R.id.etName);
        etPosition = findViewById(R.id.etPosition);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvStart = findViewById(R.id.tvStart);
        osmMap = findViewById(R.id.osmMap);

        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSubmit = findViewById(R.id.btnSubmit);

        btnDate.setEnabled(false);
        btnTime.setEnabled(false);

        setCurrentDateTime();

        btnSubmit.setOnClickListener(this);

        Bundle data = getIntent().getExtras();
        if (data != null) {
            loginData = (LoginData) getIntent().getSerializableExtra("loginData");
            if (loginData != null && loginData.getUser() != null) {
                etName.setText(loginData.getUser().getName());
                etPosition.setText(loginData.getUser().getPosition());
                token = "Bearer " + GlobalVar.token;
                profileUrl = loginData.getUser().getPhoto_url();
            }

            String imageUriStr = data.getString("faceimage_uri");
            if (imageUriStr != null) {
                imageUri = Uri.parse(imageUriStr);
            }

            latitude = data.getDouble("latitude", 0.0);
            longitude = data.getDouble("longitude", 0.0);
            typeAttendance = data.getString("type");
        }

        // 🔹 Setup peta OSM
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(), "osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(), "osmdroid/tiles"));
        getLocationMap();

        // 🔹 Load foto profil
        ImageView profileImage = findViewById(R.id.profileEmployee);
        Glide.with(this)
                .load(profileUrl)
                .error(R.drawable.img_profile)
                .circleCrop()
                .into(profileImage);

        if (typeAttendance.equalsIgnoreCase("checkout")) {
            tvStart.setText("End Day");
        }
    }

    private void setCurrentDateTime() {
        dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        tvDate.setText(dateFormat.format(calendar.getTime()));

        timeFormat = new SimpleDateFormat("HH:mm a", Locale.getDefault());
        tvTime.setText(timeFormat.format(calendar.getTime()));
    }

    private void getLocationMap() {
        osmMap.setMultiTouchControls(false);
        osmMap.setBuiltInZoomControls(false);

        GeoPoint point = new GeoPoint(latitude, longitude);
        IMapController mapController = osmMap.getController();
        mapController.setZoom(16.0);
        mapController.setCenter(point);

        osmMap.getOverlays().clear();

        Marker marker = new Marker(osmMap);
        marker.setPosition(point);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

        Drawable icon = getResources().getDrawable(R.drawable.ic_location);
        marker.setIcon(icon);
        marker.setDraggable(false);

        osmMap.getOverlays().add(marker);
        osmMap.setOnTouchListener((v, event) -> true);
    }

    @Override
    public void onResume() {
        super.onResume();
        osmMap.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        osmMap.onPause();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnSubmit) {
            progressDialog.show();

            if (imageUri == null) {
                Toast.makeText(this, "Foto tidak ditemukan!", Toast.LENGTH_SHORT).show();
                progressDialog.hide();
                return;
            }

            String filePath = imageUri.getPath();
            File file = new File(filePath);

            if (!file.exists()) {
                Toast.makeText(this, "File foto tidak ada!", Toast.LENGTH_SHORT).show();
                progressDialog.hide();
                return;
            }

            String mimeType = filePath.endsWith(".png") ? "image/png" : "image/jpeg";

            RequestBody latitudeBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(latitude));
            RequestBody longitudeBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(longitude));
            RequestBody requestFile = RequestBody.create(MediaType.parse(mimeType), file);
            MultipartBody.Part photoPart = MultipartBody.Part.createFormData("photo", file.getName(), requestFile);

            Log.d("UPLOAD_DEBUG", "File name: " + file.getName());
            Log.d("UPLOAD_DEBUG", "MIME type: " + mimeType);
            Log.d("UPLOAD_DEBUG", "File exists: " + file.exists());

            Call<BaseResponse<AttendanceActionData>> call;
            if (typeAttendance.equalsIgnoreCase("checkout")) {
                call = apiService.endAttendance(token, latitudeBody, longitudeBody, photoPart);
            } else {
                call = apiService.startAttendance(token, latitudeBody, longitudeBody, photoPart);
            }

            call.enqueue(new Callback<BaseResponse<AttendanceActionData>>() {
                @Override
                public void onResponse(Call<BaseResponse<AttendanceActionData>> call, Response<BaseResponse<AttendanceActionData>> response) {
                    progressDialog.hide();

                    if (response.isSuccessful() && response.body() != null) {
                        BaseResponse<AttendanceActionData> baseResponse = response.body();

                        if (baseResponse.isSuccess()) {
                            String message = baseResponse.getMessage();
                            new CustomMessageDialog(AttendanceCheckinActivity.this, message, () -> {
                                Intent intent = new Intent(AttendanceCheckinActivity.this, HomeActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                String loginDataJson = new Gson().toJson(loginData);
                                intent.putExtra("loginData", loginDataJson);
                                startActivity(intent);
                                finish();
                            }).show();

                        } else {
                            new CustomMessageDialog(AttendanceCheckinActivity.this, baseResponse.getMessage()).show();
                        }
                    } else {
                        new CustomMessageDialog(AttendanceCheckinActivity.this, "Gagal " + response.code()).show();
                        Log.e("AttendanceStatusError", "Response: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse<AttendanceActionData>> call, Throwable t) {
                    progressDialog.hide();
                    new CustomMessageDialog(AttendanceCheckinActivity.this, "Terjadi Kesalahan " + t.getMessage()).show();
                    Log.e("LoginFailure", "Error: ", t);
                }
            });
        } else if(v.getId() == R.id.btnBack){
            Intent intent = new Intent(AttendanceCheckinActivity.this, HomeActivity.class);
            intent.putExtra("loginData", loginData);
            intent.putExtra("latitude", getIntent().getDoubleExtra("latitude", 0.0));
            intent.putExtra("longitude", getIntent().getDoubleExtra("longitude", 0.0));
            startActivity(intent);
        }
    }
}
