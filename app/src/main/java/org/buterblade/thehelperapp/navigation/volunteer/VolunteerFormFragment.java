package org.buterblade.thehelperapp.navigation.volunteer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VolunteerFormFragment extends Fragment {

    private UserEntity user;

    public VolunteerFormFragment(UserEntity user) {
        this.user = user;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_volunteer_form, container, false);

        EditText etPhone = view.findViewById(R.id.et_phone);
        EditText etAboutMe = view.findViewById(R.id.et_about_me);
        ChipGroup cgCategories = view.findViewById(R.id.cg_categories);

        if (user != null && user.getPhone() != null) {
            etPhone.setText(user.getPhone());
        }

        view.findViewById(R.id.btn_submit_volunteer).setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String aboutMe = etAboutMe.getText().toString().trim();

            List<String> selectedCategories = new ArrayList<>();
            for (int i = 0; i < cgCategories.getChildCount(); i++) {
                Chip chip = (Chip) cgCategories.getChildAt(i);
                if (chip.isChecked()) {
                    selectedCategories.add(chip.getText().toString());
                }
            }

            if (user != null) {
                user.setPhone(phone);

                sendDataToServer(user, selectedCategories);
            }
        });

        return view;
    }

    private void sendDataToServer(UserEntity user, List<String> selectedCategories) {
        RetrofitService retrofitService = new RetrofitService();
        UserEntityApi userEntityApi = retrofitService.getRetrofit().create(UserEntityApi.class);
        String skills = String.join(" ", selectedCategories);
        userEntityApi.registerVolunteer(true, skills, user.getId(), 0).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), R.string.volunteer_success, Toast.LENGTH_LONG).show();
                    if (getActivity() != null) {
                        getActivity().getSupportFragmentManager().popBackStack();
                    }
                } else {
                    Toast.makeText(getContext(), R.string.volunteer_error, Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), R.string.volunteer_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
