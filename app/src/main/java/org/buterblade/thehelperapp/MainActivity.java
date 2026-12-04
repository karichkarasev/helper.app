package org.buterblade.thehelperapp;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import org.buterblade.thehelperapp.databinding.ActivityMainBinding;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.navigation.HomeFragment;
import org.buterblade.thehelperapp.navigation.MyRequestsFragment;
import org.buterblade.thehelperapp.navigation.ProfileFragment;
import org.buterblade.thehelperapp.navigation.volunteer.VolunteerHomeFragment;
import org.buterblade.thehelperapp.navigation.volunteer.VolunteerProfileFragment;
import org.buterblade.thehelperapp.navigation.volunteer.VolunteerTasksFragment;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity {

    private static String email;
    private UserEntity user;
    private boolean isVolunteer = false;

    public static void init(String email) {
        MainActivity.email = email;
    }
    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        View decoreView = getWindow().getDecorView();

        decoreView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public android.view.WindowInsets onApplyWindowInsets(@NonNull View view, @NonNull android.view.WindowInsets windowInsets) {
                int left = windowInsets.getSystemWindowInsetLeft();
                int top = windowInsets.getStableInsetTop();
                int right = windowInsets.getStableInsetRight();
                int bottom = windowInsets.getStableInsetBottom();

                view.setPadding(left, top, right, bottom);
                return windowInsets.consumeSystemWindowInsets();
            }
        });

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        replaceFragment(new HomeFragment());

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        binding.bottomNavigationView.setBackground(null);

        RetrofitService retrofitService = new RetrofitService();
        UserEntityApi userEntityApi = retrofitService.getRetrofit().create(UserEntityApi.class);

        userEntityApi.getUser(email).enqueue(new Callback<UserEntity>() {
            @Override
            public void onResponse(Call<UserEntity> call, Response<UserEntity> response) {
                if (response.isSuccessful() && response.body() != null) {
                    user = response.body();
                    checkVolunteerStatus(userEntityApi, user.getId());
                }
            }
            @Override
            public void onFailure(Call<UserEntity> call, Throwable t) {
                System.out.println("Ошибка загрузки аккаунта: " + t.getMessage());
            }
        });

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            if(item.getItemId() == R.id.frame_home) {
                replaceFragment(isVolunteer ? new VolunteerHomeFragment(user) : new HomeFragment(user));
                return true;
            }
            if(item.getItemId() == R.id.frame_request) {
                replaceFragment(isVolunteer ? new VolunteerTasksFragment(user) : new MyRequestsFragment(user));
                return true;
            }
            if(item.getItemId() == R.id.frame_profile) {
                replaceFragment(isVolunteer ? new VolunteerProfileFragment(user) : new ProfileFragment(user));
                return true;
            }
            return true;
        });
    }

    private void checkVolunteerStatus(UserEntityApi userApi, long userId) {
        userApi.isVolunteerAvailable(userId).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                isVolunteer = response.isSuccessful() && response.body() != null && response.body();
                replaceFragment(isVolunteer ? new VolunteerHomeFragment(user) : new HomeFragment(user));
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                isVolunteer = false;
                replaceFragment(new HomeFragment(user));
            }
        });
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}
