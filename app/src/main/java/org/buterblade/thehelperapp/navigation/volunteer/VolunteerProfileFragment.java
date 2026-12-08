package org.buterblade.thehelperapp.navigation.volunteer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.auth.LoginActivity;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VolunteerProfileFragment extends Fragment {

    private UserEntity user;

    public VolunteerProfileFragment() {}

    public VolunteerProfileFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_volunteer_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (user != null) {
            TextView tvName = view.findViewById(R.id.tv_volunteer_name);
            if (user.getFirstName() != null && !user.getFirstName().isEmpty()) {
                tvName.setText(user.getFirstName() + " " + (user.getSecondName() != null ? user.getSecondName() : ""));
            }
            loadSkills(view);
            loadCompletedTasksCount(view);
        }

        setupActionItem(view.findViewById(R.id.item_settings), R.drawable.ic_settings, R.string.action_settings);
        setupActionItem(view.findViewById(R.id.item_support), R.drawable.ic_chat, R.string.action_support);
        setupActionItem(view.findViewById(R.id.item_logout), R.drawable.ic_lock, R.string.action_logout);

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Редактирование профиля", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.item_settings).setOnClickListener(v -> {
            Toast.makeText(getContext(), R.string.action_settings, Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.item_support).setOnClickListener(v -> {
            Toast.makeText(getContext(), R.string.action_support, Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.item_logout).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadCompletedTasksCount(View view) {
        if (user == null) return;
        RetrofitService retrofitService = new RetrofitService();
        UserEntityApi userApi = retrofitService.getRetrofit().create(UserEntityApi.class);

        userApi.getCompletedTasksCount(user.getId()).enqueue(new Callback<Integer>() {
            @Override
            public void onResponse(Call<Integer> call, Response<Integer> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TextView tvCount = view.findViewById(R.id.tv_completed_tasks_count);
                    if (tvCount != null) {
                        tvCount.setText(String.valueOf(response.body()));
                    }
                }
            }

            @Override
            public void onFailure(Call<Integer> call, Throwable t) {
                // ignore
            }
        });
    }

    private void setupActionItem(View itemView, int iconRes, int textRes) {
        if (itemView == null) return;
        ImageView icon = itemView.findViewById(R.id.iv_action_icon);
        TextView text = itemView.findViewById(R.id.tv_action_name);
        if (icon != null) icon.setImageResource(iconRes);
        if (text != null) text.setText(textRes);
    }

    private void loadSkills(View view) {
        if (user == null) return;
        RetrofitService retrofitService = new RetrofitService();
        UserEntityApi userApi = retrofitService.getRetrofit().create(UserEntityApi.class);

        userApi.getVolunteerSkills(user.getId()).enqueue(new Callback<List<String>>() {
            @Override
            public void onResponse(Call<List<String>> call, Response<List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<String> skills = response.body();
                    displaySkills(view, skills);
                }
            }

            @Override
            public void onFailure(Call<List<String>> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка загрузки навыков: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void displaySkills(View view, List<String> skills) {
        LinearLayout container = view.findViewById(R.id.layout_skills_container);
        if (container == null || getContext() == null) return;
        container.removeAllViews();

        if (skills.isEmpty()) {
            TextView tv = new TextView(getContext());
            tv.setText("Навыки не указаны");
            tv.setTextColor(getResources().getColor(R.color.text_secondary, null));
            container.addView(tv);
            return;
        }

        LinearLayout currentRow = new LinearLayout(getContext());
        currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        currentRow.setOrientation(LinearLayout.HORIZONTAL);
        container.addView(currentRow);

        int addedInRow = 0;
        for (String skill : skills) {
            if (addedInRow >= 3) {
                currentRow = new LinearLayout(getContext());
                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) currentRow.getLayoutParams();
                lp.topMargin = 16;
                currentRow.setLayoutParams(lp);
                container.addView(currentRow);
                addedInRow = 0;
            }

            TextView chip = new TextView(getContext());
            chip.setText(skill);
            chip.setTextColor(0xFF2563EB);
            chip.setTextSize(13);
            chip.setBackgroundResource(R.drawable.bg_category_selected);
            chip.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_blue_light, null));

            float density = getResources().getDisplayMetrics().density;
            int padH = (int) (14 * density);
            int padV = (int) (8 * density);
            chip.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd((int) (8 * density));
            chip.setLayoutParams(params);

            currentRow.addView(chip);
            addedInRow++;
        }
    }
}
