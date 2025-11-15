package com.stalstore.app.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.stalstore.app.R;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.AuthApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private static final int PASSWORD_MIN_LENGTH = 8;
    private TextInputLayout emailLayout;
    private TextInputLayout usernameLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText emailInput;
    private TextInputEditText usernameInput;
    private TextInputEditText passwordInput;
    private MaterialButton registerButton;
    private MaterialButton loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        emailLayout = findViewById(R.id.layout_email);
        usernameLayout = findViewById(R.id.layout_username);
        passwordLayout = findViewById(R.id.layout_password);

        emailInput = findViewById(R.id.input_email);
        usernameInput = findViewById(R.id.input_username);
        passwordInput = findViewById(R.id.input_password);
        registerButton = findViewById(R.id.btn_register);
        loginButton = findViewById(R.id.btn_to_login);

        AuthApi api = ApiClient.get(this).create(AuthApi.class);

        registerButton.setOnClickListener(v -> attemptRegister(api));
        loginButton.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister(AuthApi api) {
        String email = emailInput.getText() == null ? "" : emailInput.getText().toString().trim();
        String username = usernameInput.getText() == null ? "" : usernameInput.getText().toString().trim();
        String password = passwordInput.getText() == null ? "" : passwordInput.getText().toString();

        boolean hasError = false;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            if (emailLayout != null) emailLayout.setError(getString(R.string.email_or_username));
            hasError = true;
        } else if (emailLayout != null) {
            emailLayout.setError(null);
        }
        if (username.length() < 3) {
            if (usernameLayout != null) usernameLayout.setError(getString(R.string.username_error));
            hasError = true;
        } else if (usernameLayout != null) {
            usernameLayout.setError(null);
        }
        if (!validatePassword(password)) {
            hasError = true;
        }
        if (hasError) return;

        setLoading(true);

        AuthApi.RegisterRequest body = new AuthApi.RegisterRequest();
        body.email = email;
        body.username = username;
        body.password = password;
        api.register(body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this, R.string.register, Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, R.string.error_generic, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        registerButton.setEnabled(!loading);
        loginButton.setEnabled(!loading);
        registerButton.setText(loading ? getString(R.string.loading) : getString(R.string.register));
    }

    private boolean validatePassword(String password) {
        if (password == null) password = "";
        boolean hasLower = false;
        boolean hasUpper = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        boolean isValid = password.length() >= PASSWORD_MIN_LENGTH && hasLower && hasUpper && hasDigit;
        if (passwordLayout != null) {
            if (isValid) {
                passwordLayout.setError(null);
            } else {
                passwordLayout.setError(getString(R.string.password_requirements, PASSWORD_MIN_LENGTH));
            }
        }
        return isValid;
    }
}
