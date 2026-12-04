package org.buterblade.thehelperapp.auth;

import static android.widget.Toast.LENGTH_SHORT;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import org.buterblade.thehelperapp.MainActivity;
import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    EditText usernameOutput;
    EditText firstNameOutput;
    EditText secondNameOutput;
    EditText emailOutput;
    EditText passwordOutput;
    Button registerButton;
    Button loginLink;
    RetrofitService retrofitService = new RetrofitService();
    UserEntityApi userEntityApi = retrofitService.getRetrofit().create(UserEntityApi.class);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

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

        usernameOutput = findViewById(R.id.rg_username);
        firstNameOutput = findViewById(R.id.rg_firstName);
        secondNameOutput = findViewById(R.id.rg_secondName);
        emailOutput = findViewById(R.id.rg_email);
        passwordOutput = findViewById(R.id.rg_password);

        registerButton = findViewById(R.id.btn_register);
        loginLink = findViewById(R.id.btn_login_link);
        loginLink.setOnClickListener(action -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
        });
        registerButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String username = usernameOutput.getText().toString().trim();
        String firstName = firstNameOutput.getText().toString().trim();
        String secondName = secondNameOutput.getText().toString().trim();
        String email = emailOutput.getText().toString().trim();
        String password = passwordOutput.getText().toString();

        if (username.isEmpty() || firstName.isEmpty() || secondName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", LENGTH_SHORT).show();
            return;
        }

        userEntityApi.registerUser(firstName, secondName, username, email, password).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    showMessage("Регистрация успешна!");
                    MainActivity.init(email);
                    Intent intent = new Intent(
                            RegisterActivity.this,
                            MainActivity.class
                    );
                    startActivity(intent);
                    finish();
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Ошибка регистрации";
                        showMessage(errorBody);
                    } catch (IOException e) {
                        showMessage("Ошибка обработки ответа");
                    }
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                showMessage("Ошибка сети: " + t.getMessage());
            }
        });
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, LENGTH_SHORT).show();
    }
}
