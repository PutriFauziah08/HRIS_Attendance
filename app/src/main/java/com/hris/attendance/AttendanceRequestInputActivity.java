package com.hris.attendance;

import static android.view.View.GONE;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener;
import com.google.gson.Gson;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.AttendanceRequestData;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;
import com.hris.attendance.network.ApiClient;
import com.hris.attendance.network.ApiService;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceRequestInputActivity extends AppCompatActivity implements View.OnClickListener {
    private LinearLayout btnDateStart, btnDateEnd;

    private TextView tvIDEmployee, tvName, tvPosition, tvTypeRequest, tvDescription, tvStart, tvDateStart, tvDateEnd, tvLocation;

    private EditText etIDEmployee, etName, etPosition, etDescription;

    private ImageView btnBack;
    private AutoCompleteTextView actvTypeRequest;

    private Spinner spinnerTypeRequest;

    private Button btnSubmit;

    private MapView osmMap;

    private double latitude = 0.0;

    private double longitude = 0.0;

    private String token, profileUrl, typeAttendance;

    LoginData loginData;

    ApiService apiService;

    CustomProgressDialog progressDialog;

    String[] requestTypes = {"Annual Leave", "Sick", "Other"};

    private boolean isDetail = false;

    private AttendanceRequestData.RequestItem item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.attendance_request_input_page);

        apiService = ApiClient.getService();

        progressDialog = new CustomProgressDialog(this);

        etIDEmployee = (EditText) findViewById(R.id.etIDEmployee);

        etName = (EditText) findViewById(R.id.etName);

        etPosition = (EditText) findViewById(R.id.etPosition);

        etDescription = (EditText) findViewById(R.id.etDescription);

        tvStart = (TextView) findViewById(R.id.tvStart);

        osmMap = findViewById(R.id.osmMap);

        tvDateStart = findViewById(R.id.tvDateStart);

        tvDateEnd = findViewById(R.id.tvDateEnd);

        btnDateStart = (LinearLayout) findViewById(R.id.btnDateStart);
        btnDateStart.setOnClickListener(this);

        btnDateEnd = (LinearLayout) findViewById(R.id.btnDateEnd);
        btnDateEnd.setOnClickListener(this);

        btnSubmit = (Button) findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(this);

        btnBack = (ImageView) findViewById(R.id.btnBack);
        btnBack.setOnClickListener(this);

//        actvTypeRequest = findViewById(R.id.actvTypeRequest);

//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
//                android.R.layout.simple_dropdown_item_1line, requestTypes);
//
//        actvTypeRequest.setAdapter(adapter);
//        actvTypeRequest.setOnClickListener(v -> actvTypeRequest.showDropDown());

        spinnerTypeRequest = findViewById(R.id.spinnerTypeRequest);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                requestTypes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTypeRequest.setAdapter(adapter);


        token = "Bearer " + GlobalVar.token;

        Bundle data = getIntent().getExtras();
        if (data != null) {
            loginData = (LoginData) getIntent().getSerializableExtra("loginData");
            if (loginData != null && loginData.getUser() != null) {
//            etIDEmployee.setText(loginData.getUser().getId());
                etName.setText(loginData.getUser().getName());
                etPosition.setText(loginData.getUser().getPosition());
            }

            latitude = data.getDouble("latitude", 0.0);
            longitude = data.getDouble("longitude", 0.0);

            typeAttendance = data.getString("type");

            isDetail = data.getBoolean("isDetail", false);

            String itemJson = getIntent().getStringExtra("attendanceItem");
            if (itemJson != null) {
                item = new Gson().fromJson(itemJson, AttendanceRequestData.RequestItem.class);
            }

        }

        if (isDetail) {
            btnDateStart.setEnabled(false);
            btnDateEnd.setEnabled(false);
            btnSubmit.setVisibility(GONE);
            etDescription.setEnabled(false);

            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

                SimpleDateFormat outputFormat = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("id", "ID"));
                outputFormat.setTimeZone(TimeZone.getDefault());

                Date startDate = null;
                Date endDate = null;

                if (item.getStart_date() != null && !item.getStart_date().isEmpty()) {
                    startDate = inputFormat.parse(item.getStart_date());
                }
                if (item.getEnd_date() != null && !item.getEnd_date().isEmpty()) {
                    endDate = inputFormat.parse(item.getEnd_date());
                }

                if (startDate != null) {
                    tvDateStart.setText(outputFormat.format(startDate));
                }
                if (endDate != null) {
                    tvDateEnd.setText(outputFormat.format(endDate));
                }

                String typeLabel = "";
                if (item.getRequest_type() != null) {
                    switch (item.getRequest_type()) {
                        case "annual_leave":
                            typeLabel = "Annual Leave";
                            break;
                        case "sick":
                            typeLabel = "Sick";
                            break;
                        case "other":
                            typeLabel = "Other";
                            break;
                    }
                }

//                actvTypeRequest.setText(typeLabel, false);
//                actvTypeRequest.setEnabled(false);
//                actvTypeRequest.setFocusable(false);
//                actvTypeRequest.setClickable(false);
//                actvTypeRequest.setDropDownHeight(0);

                spinnerTypeRequest.setSelection(
                        ((ArrayAdapter) spinnerTypeRequest.getAdapter()).getPosition(typeLabel)
                );
                spinnerTypeRequest.setEnabled(false);


                etDescription.setText(item.getDescription());
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }


        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(), "osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(), "osmdroid/tiles"));

        setCurrentDateTime();
        getLocationMap();

    }

    private void setCurrentDateTime() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
        tvDateStart.setText(dateFormat.format(calendar.getTime()));
        tvDateEnd.setText(dateFormat.format(calendar.getTime()));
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
        if (v.getId() == R.id.btnDateStart || v.getId() == R.id.btnDateEnd) {
           selectCalendar();

        } else if (v.getId() == R.id.btnSubmit){
            progressDialog.show();

            SimpleDateFormat sdfDisplay = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
            SimpleDateFormat sdfOut = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            String convertStartDate = "";
            String convertEndDate = "";

            try {
                Date startDate = sdfDisplay.parse(tvDateStart.getText().toString());
                Date endDate = sdfDisplay.parse(tvDateEnd.getText().toString());

                convertStartDate = sdfOut.format(startDate);
                convertEndDate = sdfOut.format(endDate);

            } catch (ParseException e) {
                e.printStackTrace();
            }

//            String typeRequestText = actvTypeRequest.getText().toString().trim();
            String typeRequestText = spinnerTypeRequest.getSelectedItem().toString();

            String typeRequestValue = "";
            switch (typeRequestText) {
                case "Annual Leave":
                    typeRequestValue = "annual_leave";
                    break;
                case "Sick":
                    typeRequestValue = "sick";
                    break;
                case "Other":
                    typeRequestValue = "other";
                    break;
                default:
                    typeRequestValue = "";
                    break;
            }

            Call<BaseResponse<AttendanceRequestData>> call = apiService.createAttendanceRequest(
                    token,
                    typeRequestValue,
                    etDescription.getText().toString().trim(),
                    convertStartDate,
                    convertEndDate,
                    String.valueOf(latitude),
                    String.valueOf(longitude)
                    );

            call.enqueue(new Callback<BaseResponse<AttendanceRequestData>>() {
                @Override
                public void onResponse(Call<BaseResponse<AttendanceRequestData>> call, Response<BaseResponse<AttendanceRequestData>> response) {
                    progressDialog.hide();

                    if (response.isSuccessful() && response.body() != null) {
                        BaseResponse<AttendanceRequestData> baseResponse = response.body();

                        if (baseResponse.isSuccess()) {
                            String message = baseResponse.getMessage();

                            new CustomMessageDialog(AttendanceRequestInputActivity.this, message, () -> {
                                Intent intent = new Intent(AttendanceRequestInputActivity.this, HomeActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                String loginDataJson = new Gson().toJson(loginData);
                                intent.putExtra("loginData", loginDataJson);
                                startActivity(intent);
                                finish();
                            }).show();

                        } else {
                            new CustomMessageDialog(AttendanceRequestInputActivity.this, baseResponse.getMessage()).show();
                        }
                    } else {
                        Log.e("LoginError", "Response: " + response.code());
                        new CustomMessageDialog(AttendanceRequestInputActivity.this, "Login gagal. Coba lagi.").show();
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse<AttendanceRequestData>> call, Throwable t) {
                    progressDialog.hide();
                    new CustomMessageDialog(AttendanceRequestInputActivity.this, "Login gagal. Coba lagi.").show();
                    Log.e("LoginFailure", "Error: ", t);
                }
            });

        }else if (v.getId() == R.id.btnBack){
            super.onBackPressed();
        }

    }

    private void selectCalendar(){
        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                new ContextThemeWrapper(this, R.style.CustomDatePickerTheme),
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDay);

                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
                    tvDateStart.setText(sdf.format(selectedDate.getTime()));
                    tvDateEnd.setText(sdf.format(selectedDate.getTime()));
                },
                year, month, day
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);

        datePickerDialog.setOnShowListener(dialog -> {
            datePickerDialog.getButton(DialogInterface.BUTTON_POSITIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
            datePickerDialog.getButton(DialogInterface.BUTTON_NEGATIVE)
                    .setTextColor(ContextCompat.getColor(this, R.color.colorPrimary));
        });

        datePickerDialog.show();
    }
}