package org.buterblade.thehelperapp.navigation;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.Request;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RequestApi;
import org.buterblade.thehelperapp.retrofit.RetrofitService;

import java.util.Date;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RequestFragment extends Fragment {

    private UserEntity user;
    private int selectedCategoryId = 1; // Default to first category
    private int selectedMinutes = 30; // Default time
    
    private EditText etTitle;
    private EditText etDescription;
    private TextView tvLocationAddress;

    private TextView[] categoryViews;
    private TextView[] timeViews;

    private String selectedAddress = "";
    private float selectedLat = 0.0f;
    private float selectedLng = 0.0f;

    private final ActivityResultLauncher<Intent> mapLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedAddress = result.getData().getStringExtra("address");
                    selectedLat = result.getData().getFloatExtra("latitude", 0.0f);
                    selectedLng = result.getData().getFloatExtra("longitude", 0.0f);
                    
                    if (tvLocationAddress != null) {
                        tvLocationAddress.setText(selectedAddress);
                        tvLocationAddress.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
                    }
                }
            }
    );

    public RequestFragment() {
    }

    public RequestFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_client_request, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etTitle = view.findViewById(R.id.et_title);
        etDescription = view.findViewById(R.id.et_description);
        tvLocationAddress = view.findViewById(R.id.tv_location_address);

        View btnPublish = view.findViewById(R.id.btn_publish);
        View btnSelectLocation = view.findViewById(R.id.btn_select_location);

        initCategorySelection(view);
        initTimeSelection(view);

        btnSelectLocation.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MapSelectActivity.class);
            mapLauncher.launch(intent);
        });

        btnPublish.setOnClickListener(v -> publishRequest());
    }

    private void initCategorySelection(View view) {
        categoryViews = new TextView[]{
                view.findViewById(R.id.tv_cat_products),
                view.findViewById(R.id.tv_cat_medicines),
                view.findViewById(R.id.tv_cat_technology),
                view.findViewById(R.id.tv_cat_help),
                view.findViewById(R.id.tv_cat_escort),
                view.findViewById(R.id.tv_cat_other)
        };

        for (int i = 0; i < categoryViews.length; i++) {
            final int index = i + 1;
            final int pos = i;
            categoryViews[i].setOnClickListener(v -> {
                selectedCategoryId = index;
                updateSelectionUI(categoryViews, pos);
            });
        }
    }

    private void initTimeSelection(View view) {
        timeViews = new TextView[]{
                view.findViewById(R.id.tv_time_15),
                view.findViewById(R.id.tv_time_30),
                view.findViewById(R.id.tv_time_60)
        };

        int[] minutesValues = {15, 30, 60};

        for (int i = 0; i < timeViews.length; i++) {
            final int mins = minutesValues[i];
            final int pos = i;
            timeViews[i].setOnClickListener(v -> {
                selectedMinutes = mins;
                updateSelectionUI(timeViews, pos);
            });
        }
    }

    private void updateSelectionUI(TextView[] views, int selectedPos) {
        for (int i = 0; i < views.length; i++) {
            if (i == selectedPos) {
                views[i].setBackgroundResource(R.drawable.bg_category_selected);
                views[i].setTextColor(ContextCompat.getColor(requireContext(), R.color.green_primary));
            } else {
                views[i].setBackgroundResource(R.drawable.bg_card);
                views[i].setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            }
        }
    }

    private void publishRequest() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, введите заголовок", Toast.LENGTH_SHORT).show();
            return;
        }

        if (description.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, опишите вашу проблему", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedAddress.isEmpty()) {
            Toast.makeText(getContext(), "Пожалуйста, выберите место на карте", Toast.LENGTH_SHORT).show();
            return;
        }

        if (user == null) {
            Toast.makeText(getContext(), "Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            return;
        }

        Request request = new Request();
        request.setClient_id(user.getId());
        request.setCategory_id(selectedCategoryId);
        request.setTitle(title);
        request.setDescription(description);
        request.setAddress(selectedAddress);
        request.setLatitude(selectedLat);
        request.setLongitude(selectedLng);
        request.setEstimated_minutes(selectedMinutes);
        request.setStatus("OPEN");
        request.setCreated_at(new Date());

        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.save(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Заявка успешно создана!", Toast.LENGTH_LONG).show();
                    etTitle.setText("");
                    etDescription.setText("");
                    selectedAddress = "";
                    if (tvLocationAddress != null) {
                        tvLocationAddress.setText(R.string.location_placeholder);
                        tvLocationAddress.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
                    }
                } else {
                    Toast.makeText(getContext(), "Ошибка: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
