package org.buterblade.thehelperapp.navigation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.adapter.RequestsAdapter;
import org.buterblade.thehelperapp.model.Request;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RequestApi;
import org.buterblade.thehelperapp.retrofit.RetrofitService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRequestsFragment extends Fragment implements RequestsAdapter.OnRequestActionListener {

    private UserEntity user;
    private RecyclerView rvRequests;
    private RequestsAdapter adapter;
    private TextView tvEmpty;

    public MyRequestsFragment() {
    }

    public MyRequestsFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_requests, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRequests = view.findViewById(R.id.rv_my_requests);
        tvEmpty = view.findViewById(R.id.tv_empty);
        View fabCreate = view.findViewById(R.id.fab_create_request);

        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        
        long userId = (user != null) ? user.getId() : -1;
        adapter = new RequestsAdapter(new ArrayList<>(), userId, this);
        rvRequests.setAdapter(adapter);

        fabCreate.setOnClickListener(v -> {
            replaceFragment(new RequestFragment(user));
        });

        loadMyRequests();
    }

    private void loadMyRequests() {
        if (user == null) return;

        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.getByClientId(user.getId()).enqueue(new Callback<List<Request>>() {
            @Override
            public void onResponse(Call<List<Request>> call, Response<List<Request>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Request> requests = response.body();
                    adapter.setRequests(requests);
                    tvEmpty.setVisibility(requests.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<Request>> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка загрузки: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDelete(Request request) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление")
                .setMessage("Вы уверены, что хотите удалить эту заявку?")
                .setPositiveButton("Да", (dialog, which) -> {
                    deleteRequest(request);
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void deleteRequest(Request request) {
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.delete(request.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Заявка удалена", Toast.LENGTH_SHORT).show();
                    loadMyRequests();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка при удалении", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onChangeStatus(Request request) {
        String currentStatus = request.getStatus();
        boolean isOpen = currentStatus == null || currentStatus.equalsIgnoreCase("OPEN") || currentStatus.equalsIgnoreCase("ОТКРЫТА") || currentStatus.equalsIgnoreCase("Открыто");
        String newStatus = isOpen ? "ЗАКРЫТА" : "ОТКРЫТА";
        String message = newStatus.equals("ЗАКРЫТА") ? "Закрыть заявку?" : "Открыть заявку снова?";

        new AlertDialog.Builder(requireContext())
                .setTitle("Смена статуса")
                .setMessage(message)
                .setPositiveButton("Да", (dialog, which) -> {
                    updateStatus(request, newStatus);
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void updateStatus(Request request, String newStatus) {
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.updateStatus(request.getId(), newStatus).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Статус обновлен", Toast.LENGTH_SHORT).show();
                    loadMyRequests();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка при обновлении статуса", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commit();
    }
}
