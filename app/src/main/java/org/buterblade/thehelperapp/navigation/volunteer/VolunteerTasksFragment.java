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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.adapter.VolunteerRequestsAdapter;
import org.buterblade.thehelperapp.model.Request;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RequestApi;
import org.buterblade.thehelperapp.retrofit.RetrofitService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VolunteerTasksFragment extends Fragment {

    private UserEntity user;
    private RecyclerView rvActive, rvHistory;
    private TextView tvEmptyActive, tvEmptyHistory;
    private VolunteerRequestsAdapter activeAdapter, historyAdapter;

    public VolunteerTasksFragment() {}

    public VolunteerTasksFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_volunteer_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvActive = view.findViewById(R.id.rv_active_tasks);
        rvHistory = view.findViewById(R.id.rv_history_tasks);
        tvEmptyActive = view.findViewById(R.id.tv_empty_active);
        tvEmptyHistory = view.findViewById(R.id.tv_empty_history);

        rvActive.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));

        activeAdapter = new VolunteerRequestsAdapter(new ArrayList<>(), request -> {
            if (user == null) {
                Toast.makeText(getContext(), "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
                return;
            }
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout, new VolunteerRequestDetailFragment(user, request))
                    .addToBackStack(null)
                    .commit();
        });
        historyAdapter = new VolunteerRequestsAdapter(new ArrayList<>(), request -> {
            Toast.makeText(getContext(), "Завершённая задача: " + request.getTitle(), Toast.LENGTH_SHORT).show();
        });

        rvActive.setAdapter(activeAdapter);
        rvHistory.setAdapter(historyAdapter);

        loadTasks();
    }

    private void loadTasks() {
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.getAll().enqueue(new Callback<List<Request>>() {
            @Override
            public void onResponse(Call<List<Request>> call, Response<List<Request>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Request> all = response.body();
                    List<Request> active = new ArrayList<>();
                    List<Request> history = new ArrayList<>();

                    for (Request r : all) {
                        String status = r.getStatus();
                        if (status != null && (status.equalsIgnoreCase("В ПРОЦЕССЕ") || status.equalsIgnoreCase("IN_PROGRESS"))) {
                            active.add(r);
                        } else if (status != null && (status.equalsIgnoreCase("ЗАКРЫТА") || status.equalsIgnoreCase("ВЫПОЛНЕНО") || status.equalsIgnoreCase("CLOSED") || status.equalsIgnoreCase("COMPLETED"))) {
                            history.add(r);
                        }
                    }

                    activeAdapter.setRequests(active);
                    historyAdapter.setRequests(history);

                    tvEmptyActive.setVisibility(active.isEmpty() ? View.VISIBLE : View.GONE);
                    tvEmptyHistory.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<Request>> call, Throwable t) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка загрузки заданий: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
