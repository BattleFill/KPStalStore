package com.stalstore.app.lots;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.LotsApi;
import com.stalstore.app.util.ValidationUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateLotActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int TITLE_MIN_LENGTH = 3;
    private static final int DESCRIPTION_MIN_LENGTH = 10;
    
    private long itemId;
    private String itemName;
    private LotsApi lotsApi;
    private SessionManager session;
    private String selectedImageBase64;
    
    private EditText titleInput, descriptionInput, priceInput;
    private ImageView imagePreview;
    private Button selectImageBtn, createBtn;
    private ProgressBar progress;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_lot);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        itemId = getIntent().getLongExtra("item_id", -1);
        itemName = getIntent().getStringExtra("item_name");
        
        if (itemId == -1) {
            Toast.makeText(this, "Ошибка: неверный ID предмета", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApi();
    }

    private void initViews() {
        titleInput = findViewById(R.id.create_lot_title);
        descriptionInput = findViewById(R.id.create_lot_description);
        priceInput = findViewById(R.id.create_lot_price);
        imagePreview = findViewById(R.id.create_lot_image_preview);
        selectImageBtn = findViewById(R.id.create_lot_select_image);
        createBtn = findViewById(R.id.create_lot_create_btn);
        progress = findViewById(R.id.create_lot_progress);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Создать лот: " + (itemName != null ? itemName : "Предмет"));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        selectImageBtn.setOnClickListener(v -> selectImage());
        createBtn.setOnClickListener(v -> createLot());
    }

    private void setupApi() {
        lotsApi = ApiClient.get(this).create(LotsApi.class);
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                imagePreview.setImageBitmap(bitmap);
                
                // Convert to base64
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] imageBytes = baos.toByteArray();
                selectedImageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
                
                selectImageBtn.setText("Изменить изображение");
            } catch (IOException e) {
                Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void createLot() {
        String title = titleInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String priceText = priceInput.getText().toString().trim();

        boolean hasError = false;
        if (!ValidationUtils.hasMinLength(title, TITLE_MIN_LENGTH)) {
            titleInput.setError(getString(R.string.create_lot_title_error, TITLE_MIN_LENGTH));
            hasError = true;
        } else {
            titleInput.setError(null);
        }

        if (!ValidationUtils.hasMinLength(description, DESCRIPTION_MIN_LENGTH)) {
            descriptionInput.setError(getString(R.string.create_lot_description_error, DESCRIPTION_MIN_LENGTH));
            hasError = true;
        } else {
            descriptionInput.setError(null);
        }

        double price = 0;
        if (priceText.isEmpty()) {
            priceInput.setError(getString(R.string.create_lot_price_required));
            hasError = true;
        } else {
            try {
                price = Double.parseDouble(priceText);
                if (price <= 0) {
                    priceInput.setError(getString(R.string.create_lot_price_error));
                    hasError = true;
                } else {
                    priceInput.setError(null);
                }
            } catch (NumberFormatException e) {
                priceInput.setError(getString(R.string.create_lot_price_format_error));
                hasError = true;
            }
        }

        if (hasError) {
            return;
        }

        progress.setVisibility(View.VISIBLE);
        createBtn.setEnabled(false);

        LotsApi.CreateLotRequest request = new LotsApi.CreateLotRequest();
        request.itemId = itemId;
        request.title = title;
        request.description = description;
        request.price = price;
        request.imageData = selectedImageBase64;

        lotsApi.create(request).enqueue(new Callback<LotsApi.LotEntity>() {
            @Override
            public void onResponse(Call<LotsApi.LotEntity> call, Response<LotsApi.LotEntity> response) {
                progress.setVisibility(View.GONE);
                createBtn.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(CreateLotActivity.this, R.string.create_lot_success, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(CreateLotActivity.this, R.string.create_lot_error, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LotsApi.LotEntity> call, Throwable t) {
                progress.setVisibility(View.GONE);
                createBtn.setEnabled(true);
                Toast.makeText(CreateLotActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.item_detail_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            session.clearToken();
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}


