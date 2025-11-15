package com.stalstore.app.chat;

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
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.stalstore.app.R;
import com.stalstore.app.auth.SessionManager;
import com.stalstore.app.network.ApiClient;
import com.stalstore.app.network.MessagesApi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private long dialogId;
    private String participantUsername;
    private MessagesApi messagesApi;
    private SessionManager session;
    private MessagesAdapter messagesAdapter;
    private ProgressBar progress;
    private EditText messageInput;
    private ImageButton sendBtn, attachBtn;
    private String selectedImageBase64;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        session = new SessionManager(this);
        if (session.getAccessToken() == null) {
            startActivity(new Intent(this, com.stalstore.app.auth.LoginActivity.class));
            finish();
            return;
        }

        dialogId = getIntent().getLongExtra("dialog_id", -1);
        participantUsername = getIntent().getStringExtra("participant_username");

        if (dialogId == -1) {
            Toast.makeText(this, "Неизвестный диалог", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupApi();
        loadMessages();
    }

    private void initViews() {
        swipeRefreshLayout = findViewById(R.id.chat_swipe);
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(this::loadMessages);
        }
        RecyclerView messagesList = findViewById(R.id.chat_messages_list);
        progress = findViewById(R.id.chat_progress);
        messageInput = findViewById(R.id.chat_message_input);
        sendBtn = findViewById(R.id.chat_send_btn);
        attachBtn = findViewById(R.id.chat_attach_btn);

        messagesAdapter = new MessagesAdapter(session.getUserId());
        messagesList.setLayoutManager(new LinearLayoutManager(this));
        messagesList.setAdapter(messagesAdapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(participantUsername != null ? participantUsername : getString(R.string.app_name));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sendBtn.setOnClickListener(v -> sendMessage());
        attachBtn.setOnClickListener(v -> selectImage());
    }

    private void setupApi() {
        messagesApi = ApiClient.get(this).create(MessagesApi.class);
    }

    private void loadMessages() {
        progress.setVisibility(View.VISIBLE);
        messagesApi.getMessages(dialogId).enqueue(new Callback<List<MessagesApi.MessageEntity>>() {
            @Override
            public void onResponse(Call<List<MessagesApi.MessageEntity>> call, Response<List<MessagesApi.MessageEntity>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    messagesAdapter.setData(response.body());
                    scrollToBottom();
                } else {
                    Toast.makeText(ChatActivity.this, "Не удалось загрузить сообщения", Toast.LENGTH_SHORT).show();
                }
                stopRefreshing();
            }

            @Override
            public void onFailure(Call<List<MessagesApi.MessageEntity>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ChatActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                stopRefreshing();
            }
        });
    }

    private void sendMessage() {
        String content = messageInput.getText().toString().trim();
        if (content.isEmpty() && selectedImageBase64 == null) {
            return;
        }

        MessagesApi.SendMessageRequest request = new MessagesApi.SendMessageRequest();
        request.body = content;
        request.imageData = selectedImageBase64;

        messagesApi.sendMessage(dialogId, session.getUserId(), request).enqueue(new Callback<MessagesApi.MessageEntity>() {
            @Override
            public void onResponse(Call<MessagesApi.MessageEntity> call, Response<MessagesApi.MessageEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    messageInput.setText("");
                    selectedImageBase64 = null;
                    loadMessages();
                } else {
                    Toast.makeText(ChatActivity.this, "Не удалось отправить сообщение", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessagesApi.MessageEntity> call, Throwable t) {
                Toast.makeText(ChatActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                byte[] imageBytes = baos.toByteArray();
                selectedImageBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
                Toast.makeText(this, "Изображение добавлено", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                Toast.makeText(this, "Не удалось обработать изображение", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void scrollToBottom() {
        RecyclerView messagesList = findViewById(R.id.chat_messages_list);
        if (messagesAdapter.getItemCount() > 0) {
            messagesList.scrollToPosition(messagesAdapter.getItemCount() - 1);
        }
    }

    private void stopRefreshing() {
        if (swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(false);
        }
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

