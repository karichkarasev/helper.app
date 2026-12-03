package org.buterblade.thehelperapp.auth;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.buterblade.thehelperapp.MainActivity;
import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText emailOutput;
    EditText passwordOutput;
    Button loginButton;
    Button registerLink;
    RetrofitService retrofitService = new RetrofitService();
    UserEntityApi userEntityApi = retrofitService.getRetrofit().create(UserEntityApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(org.buterblade.thehelperapp.R.layout.activity_login);
        View decoreView = getWindow().getDecorView();

        decoreView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {

            @NonNull
            @Override
            public WindowInsets onApplyWindowInsets(@NonNull View view, @NonNull WindowInsets windowInsets) {
                int left = windowInsets.getSystemWindowInsetLeft();
                int top = windowInsets.getStableInsetTop();
                int right = windowInsets.getStableInsetRight();
                int bottom = windowInsets.getStableInsetBottom();

                view.setPadding(left, top, right, bottom);
                return windowInsets.consumeSystemWindowInsets();
            }
        });


        registerLink = findViewById(org.buterblade.thehelperapp.R.id.btn_register_link);
        emailOutput = findViewById(org.buterblade.thehelperapp.R.id.lg_email);
        passwordOutput = findViewById(org.buterblade.thehelperapp.R.id.lg_password);
        loginButton = findViewById(org.buterblade.thehelperapp.R.id.btn_login);

        loginButton.setOnClickListener(action -> loginUser());

        registerLink.setOnClickListener(action -> linkToRegister());
    }

    private void loginUser() {
        String email = emailOutput.getText().toString();
        String password = passwordOutput.getText().toString();

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setPassword(password);

        userEntityApi.login(user).enqueue(new Callback<UserEntity>() {
            @Override
            public void onResponse(Call<UserEntity> call, Response<UserEntity> response) {
                if (response.isSuccessful()) {
                    showMessage("Успешный вход");
                    MainActivity.init(email);
                    Intent intent = new Intent(
                            LoginActivity.this,
                            MainActivity.class
                    );
                    startActivity(intent);
                } else {
                    try {
                        showMessage(response.errorBody().string());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
            @Override
            public void onFailure(Call<UserEntity> call, Throwable t) {
                showMessage("Ошибка соединения");
            }
        });

        emailOutput.setText(null);
        passwordOutput.setText(null);
    }

    private void linkToRegister() {
        Intent intent = new Intent(
                LoginActivity.this,
                RegisterActivity.class
        );
        startActivity(intent);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, LENGTH_SHORT).show();
    }
}
