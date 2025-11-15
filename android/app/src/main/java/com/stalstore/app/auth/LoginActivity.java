package com.stalstore.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.stalstore.app.R;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.AuthApi;
import com.stalstore.app.util.ValidationUtils;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private MaterialButton loginButton;
    private MaterialButton registerButton;
    private TextInputLayout loginLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText loginInput;
    private TextInputEditText passwordInput;
    private MaterialCheckBox rememberCheck;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginLayout = findViewById(R.id.layout_login);
        passwordLayout = findViewById(R.id.layout_password);
        loginInput = findViewById(R.id.input_login);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.btn_login);
        registerButton = findViewById(R.id.btn_to_register);
        rememberCheck = findViewById(R.id.checkbox_remember);

        session = new SessionManager(this);
        rememberCheck.setChecked(session.shouldRemember());
        if (session.getAccessToken() != null) {
            startActivity(new Intent(this, com.stalstore.app.items.ItemsActivity.class));
            finish();
            return;
        }

        AuthApi api = ApiClient.get(this).create(AuthApi.class);

        loginButton.setOnClickListener(v -> attemptLogin(api));
        registerButton.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin(AuthApi api) {
        String loginValue = loginInput.getText() == null ? "" : loginInput.getText().toString().trim();
        String passwordValue = passwordInput.getText() == null ? "" : passwordInput.getText().toString();

        boolean hasError = false;
        if (!ValidationUtils.isLoginFieldValid(loginValue)) {
            loginLayout.setError(getString(R.string.login_error_invalid_format));
            hasError = true;
        } else {
            loginLayout.setError(null);
        }
        if (TextUtils.isEmpty(passwordValue)) {
            passwordLayout.setError(getString(R.string.password_empty_error));
            hasError = true;
        } else {
            passwordLayout.setError(null);
        }
        if (hasError) return;

        setLoading(true);

        AuthApi.LoginRequest body = new AuthApi.LoginRequest();
        body.login = loginValue;
        body.password = passwordValue;
        api.login(body).enqueue(new Callback<AuthApi.TokenResponse>() {
            @Override
            public void onResponse(Call<AuthApi.TokenResponse> call, Response<AuthApi.TokenResponse> response) {
                setLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    session.saveAccessToken(response.body().accessToken);
                    session.setRememberMe(rememberCheck.isChecked());
                    Toast.makeText(LoginActivity.this, R.string.login, Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, com.stalstore.app.items.ItemsActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, R.string.error_generic, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthApi.TokenResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        registerButton.setEnabled(!loading);
        loginButton.setText(loading ? getString(R.string.loading) : getString(R.string.login));
        loginLayout.setEnabled(!loading);
        passwordLayout.setEnabled(!loading);
        rememberCheck.setEnabled(!loading);
    }
}
