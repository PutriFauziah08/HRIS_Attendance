package com.hris.attendance;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.hris.attendance.dialog.CustomMessageDialog;
import com.hris.attendance.dialog.CustomProgressDialog;
import com.hris.attendance.model.BaseResponse;
import com.hris.attendance.model.GlobalVar;
import com.hris.attendance.model.LoginData;
import com.hris.attendance.network.ApiClient;
import com.hris.attendance.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    private Button btnLogin;
    private EditText etEmail, etPassword;
    private ImageView btnBack;
    private ApiService apiService;
    private CustomProgressDialog progressDialog;
    private CustomMessageDialog errorDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        apiService = ApiClient.getService();

        TextView headerText = (TextView) findViewById(R.id.tvHeader);
        headerText.setText("");

        etEmail = (EditText) findViewById(R.id.etEmail);
        etPassword = (EditText) findViewById(R.id.etPassword);

//        etEmail.setText("shanindira98@gmail.com");
//        etPassword.setText("shani123");

        btnLogin = (Button) findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(this);

        btnBack = (ImageView) findViewById(R.id.btnBack);
        btnBack.setOnClickListener(this);

        progressDialog = new CustomProgressDialog(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnLogin){
            if (etEmail.getText().toString().isEmpty()){
                new AlertDialog.Builder(this).setTitle("Pesan").setMessage("Email Kosong!").setNeutralButton("Tutup", null).show();

            }else if(!Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString()).matches()){
                new AlertDialog.Builder(this).setTitle("Pesan").setMessage("Format Email Tidak Valid!").setNeutralButton("Tutup", null).show();

            }else if(etPassword.getText().toString().isEmpty()){
                new AlertDialog.Builder(this).setTitle("Pesan").setMessage("Password Kosong!").setNeutralButton("Tutup", null).show();

            }else {
                progressDialog.show();

                Call<BaseResponse<LoginData>> call = apiService.login(etEmail.getText().toString().trim(), etPassword.getText().toString().trim());

                call.enqueue(new Callback<BaseResponse<LoginData>>() {
                    @Override
                    public void onResponse(Call<BaseResponse<LoginData>> call, Response<BaseResponse<LoginData>> response) {
                        progressDialog.hide();

                        if (response.isSuccessful() && response.body() != null) {
                            BaseResponse<LoginData> baseResponse = response.body();

                            if (baseResponse.isSuccess()) {
                                LoginData loginData = baseResponse.getData();
                                String loginDataJson = new Gson().toJson(loginData);

                                GlobalVar.token = loginData.getToken();

                                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                intent.putExtra("loginData", loginDataJson);
                                startActivity(intent);

                            } else {
                                errorDialog = new CustomMessageDialog(LoginActivity.this, baseResponse.getMessage());
                                errorDialog.show();
                            }
                        } else {
                            Log.e("LoginError", "Response: " + response.code());
                            errorDialog = new CustomMessageDialog(LoginActivity.this, "Login gagal. Coba lagi.");
                            errorDialog.show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse<LoginData>> call, Throwable t) {
                        progressDialog.hide();
                        errorDialog = new CustomMessageDialog(LoginActivity.this, "Login gagal. Coba lagi.");
                        errorDialog.show();
                        Log.e("LoginFailure", "Error: ", t);
                    }
                });

            }
        }
        else if(v.getId() == R.id.btnBack){
            super.onBackPressed();
        }
    }
}