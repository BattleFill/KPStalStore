package com.stalstore.app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.widget.Button;
import android.widget.TextView;
import com.stalstore.app.auth.LoginActivity;
import com.stalstore.app.items.ItemsActivity;
import com.stalstore.app.auth.SessionManager;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SessionManager session = new SessionManager(this);
        if (!session.shouldRemember()) {
            session.clearToken();
            session.setRememberMe(true);
        }
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // If user is logged in, go directly to items
        startActivity(new Intent(this, ItemsActivity.class));
        finish();
    }
}
