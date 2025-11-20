package com.hris.attendance;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.hris.attendance.model.AttendanceHistoryData;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AttendanceHistoryDetailActivity extends Activity implements View.OnClickListener {

    private TextView tvDate, tvStartTime, tvEndTime;
    private EditText etIDEmployee, etName, etPosition, etTypeWork;

    private ImageView btnBack;
    private MapView osmMap;

    private double latitude = 0.0;

    private double longitude = 0.0;

    private String token;
    LoginData loginData;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.attendance_history_detail_page);

        etIDEmployee = (EditText) findViewById(R.id.etIDEmployee);

        etName = (EditText) findViewById(R.id.etName);

        etPosition = (EditText) findViewById(R.id.etPosition);

        etTypeWork = (EditText) findViewById(R.id.etTypeWork);

        tvDate = (TextView) findViewById(R.id.tvitem_date);

        tvStartTime = (TextView) findViewById(R.id.tv_item_time_start);

        tvEndTime = (TextView) findViewById(R.id.tv_item_time_end);

        btnBack = (ImageView) findViewById(R.id.btnBack);
        btnBack.setOnClickListener(this);

        loginData = (LoginData) getIntent().getSerializableExtra("loginData");

        AttendanceHistoryData.AttendanceItem attendanceItem =
                new Gson().fromJson(getIntent().getStringExtra("attendanceItem"), AttendanceHistoryData.AttendanceItem.class);

        if (loginData != null || attendanceItem != null) {
//            etIDEmployee.setText(loginData.getUser().getId());
            etName.setText(loginData.getUser().getName());
            etPosition.setText(loginData.getUser().getPosition());

            token = "Bearer " + GlobalVar.token;

            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
                inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

                Date date = inputFormat.parse(attendanceItem.getWork_date());
                Date start = inputFormat.parse(attendanceItem.getStart_time());
                Date end = null;
                if (attendanceItem.getEnd_time() != null) {
                    end = inputFormat.parse(attendanceItem.getEnd_time());
                }

                SimpleDateFormat outputFormat = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("id", "ID"));
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm a", Locale.getDefault());
                outputFormat.setTimeZone(TimeZone.getDefault());
                timeFormat.setTimeZone(TimeZone.getDefault());

                tvDate.setText(date != null ? outputFormat.format(date) : "-");
                tvStartTime.setText(start != null ? timeFormat.format(start) : "-");
                tvEndTime.setText(end != null ? timeFormat.format(end) : "-");

            } catch (Exception e) {
                e.printStackTrace();
                tvDate.setText(attendanceItem.getWork_date());
                tvStartTime.setText(attendanceItem.getStart_time());
                tvEndTime.setText(attendanceItem.getEnd_time());
            }

            etTypeWork.setText(attendanceItem.getWork_mode());

            if (attendanceItem.getCo_latitude() == null) {
                latitude = Double.parseDouble(attendanceItem.getCi_latitude());
                longitude = Double.parseDouble(attendanceItem.getCi_longitude());
            }else{
                latitude = Double.parseDouble(attendanceItem.getCo_latitude());
                longitude = Double.parseDouble(attendanceItem.getCo_longitude());
            }
        }

        osmMap = findViewById(R.id.osmMap);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().setOsmdroidBasePath(new File(getCacheDir(), "osmdroid"));
        Configuration.getInstance().setOsmdroidTileCache(new File(getCacheDir(), "osmdroid/tiles"));

        getLocationMap();

    }

    private void getLocationMap(){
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
        if (v.getId() == R.id.btnBack){
            super.onBackPressed();
        }
    }
}