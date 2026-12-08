package org.buterblade.thehelperapp.navigation.volunteer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.Request;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RequestApi;
import org.buterblade.thehelperapp.retrofit.RetrofitService;
import org.buterblade.thehelperapp.retrofit.UserEntityApi;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VolunteerRequestDetailFragment extends Fragment {

    private UserEntity user;
    private Request request;

    public VolunteerRequestDetailFragment() {}

    public VolunteerRequestDetailFragment(UserEntity user, Request request) {
        this.user = user;
        this.request = request;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_volunteer_request_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTitle = view.findViewById(R.id.tv_detail_title);
        TextView tvAddress = view.findViewById(R.id.tv_detail_address);
        TextView tvDescription = view.findViewById(R.id.tv_detail_description);

        if (request != null) {
            tvTitle.setText(request.getTitle());
            tvAddress.setText(request.getAddress() != null && !request.getAddress().isEmpty() ? request.getAddress() : "Адрес не указан");
            tvDescription.setText(request.getDescription() != null && !request.getDescription().isEmpty() ? request.getDescription() : "Описание отсутствует");
            loadRequesterName(view);
        }

        view.findViewById(R.id.btn_complete_task).setOnClickListener(v -> completeTask());
        view.findViewById(R.id.btn_contact_requester).setOnClickListener(v -> {
            Toast.makeText(getContext(), "Связь с заявителем (чат / звонок)", Toast.LENGTH_SHORT).show();
        });
        view.findViewById(R.id.btn_abort_task).setOnClickListener(v -> abortTask());
    }

    private void loadRequesterName(View view) {
        TextView tvRequester = view.findViewById(R.id.tv_detail_requester);
        if (request == null) return;

        RetrofitService retrofitService = new RetrofitService();
        UserEntityApi userApi = retrofitService.getRetrofit().create(UserEntityApi.class);

        userApi.getAllUsers().enqueue(new Callback<List<UserEntity>>() {
            @Override
            public void onResponse(Call<List<UserEntity>> call, Response<List<UserEntity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (UserEntity u : response.body()) {
                        if (u.getId() == request.getClient_id()) {
                            String firstName = u.getFirstName() != null ? u.getFirstName() : "";
                            String secondName = u.getSecondName() != null ? u.getSecondName() : "";
                            String fullName = (firstName + " " + secondName).trim();
                            if (fullName.isEmpty()) {
                                fullName = u.getUsername() != null ? u.getUsername() : "Мария Ивановна";
                            }
                            if (tvRequester != null) {
                                tvRequester.setText(fullName);
                            }
                            return;
                        }
                    }
                    if (tvRequester != null) {
                        tvRequester.setText("Мария Ивановна");
                    }
                }
            }

            @Override
            public void onFailure(Call<List<UserEntity>> call, Throwable t) {
                if (tvRequester != null) {
                    tvRequester.setText("Мария Ивановна");
                }
            }
        });
    }

    private void completeTask() {
        if (user == null || request == null) return;
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.volunteerResponseComplete(user.getId(), request.getId()).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Задача успешно выполнена!", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                } else {
                    Toast.makeText(getContext(), "Не удалось завершить задачу", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abortTask() {
        if (user == null || request == null) return;
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.volunteerResponseAbort(user.getId(), request.getId()).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Вы отменили задачу", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                } else {
                    Toast.makeText(getContext(), "Не удалось отменить задачу", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
