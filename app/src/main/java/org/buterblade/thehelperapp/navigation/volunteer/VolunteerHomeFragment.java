package org.buterblade.thehelperapp.navigation.volunteer;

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

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.adapter.VolunteerRequestsAdapter;
import org.buterblade.thehelperapp.model.Request;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.retrofit.RequestApi;
import org.buterblade.thehelperapp.retrofit.RetrofitService;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VolunteerHomeFragment extends Fragment implements VolunteerRequestsAdapter.OnHelpClickListener {

    private UserEntity user;
    private RecyclerView rvRequests;
    private VolunteerRequestsAdapter adapter;
    private List<Request> allRequests = new ArrayList<>();
    private Request activeTask = null;
    private TextView tvRequestsCount;
    private TextView chipAll, chipProducts, chipEducation, chipDistance;
    private int selectedCategoryFilter = -1; // -1 = All

    public VolunteerHomeFragment() {}

    public VolunteerHomeFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_volunteer_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvRequests = view.findViewById(R.id.rv_volunteer_requests);
        tvRequestsCount = view.findViewById(R.id.tv_requests_count);
        chipAll = view.findViewById(R.id.chip_all);
        chipProducts = view.findViewById(R.id.chip_products);
        chipEducation = view.findViewById(R.id.chip_education);
        chipDistance = view.findViewById(R.id.chip_distance);

        rvRequests.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VolunteerRequestsAdapter(new ArrayList<>(), this);
        rvRequests.setAdapter(adapter);

        // Click active task banner -> open detail screen or tasks tab
        view.findViewById(R.id.card_active_task).setOnClickListener(v -> {
            if (activeTask != null) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout, new VolunteerRequestDetailFragment(user, activeTask))
                        .addToBackStack(null)
                        .commit();
            } else {
                navigateToTasks();
            }
        });

        // Filter chips listeners
        chipAll.setOnClickListener(v -> setFilter(-1, chipAll));
        chipProducts.setOnClickListener(v -> setFilter(1, chipProducts));
        chipEducation.setOnClickListener(v -> setFilter(2, chipEducation));

        loadRequests();
    }

    private void setFilter(int categoryId, TextView activeChip) {
        selectedCategoryFilter = categoryId;

        // Reset chip styles
        chipAll.setBackgroundTintList(getResources().getColorStateList(android.R.color.white, null));
        chipAll.setTextColor(getResources().getColor(R.color.text_primary, null));
        chipProducts.setBackgroundTintList(getResources().getColorStateList(android.R.color.white, null));
        chipProducts.setTextColor(getResources().getColor(R.color.text_primary, null));
        chipEducation.setBackgroundTintList(getResources().getColorStateList(android.R.color.white, null));
        chipEducation.setTextColor(getResources().getColor(R.color.text_primary, null));

        // Activate selected chip
        activeChip.setBackgroundTintList(getResources().getColorStateList(R.color.accent_red, null));
        activeChip.setTextColor(getResources().getColor(R.color.white, null));

        filterAndDisplayRequests();
    }

    private void loadRequests() {
        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.getAll().enqueue(new Callback<List<Request>>() {
            @Override
            public void onResponse(Call<List<Request>> call, Response<List<Request>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allRequests = response.body();
                    filterAndDisplayRequests();
                } else {
                    allRequests = new ArrayList<>();
                    filterAndDisplayRequests();
                }
            }

            @Override
            public void onFailure(Call<List<Request>> call, Throwable t) {
                allRequests = new ArrayList<>();
                filterAndDisplayRequests();
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Ошибка загрузки: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void filterAndDisplayRequests() {
        List<Request> filtered = new ArrayList<>();
        activeTask = null;

        for (Request r : allRequests) {
            String status = r.getStatus();
            boolean isInProgress = status != null && (status.equalsIgnoreCase("В ПРОЦЕССЕ") || status.equalsIgnoreCase("IN_PROGRESS"));
            if (isInProgress && activeTask == null) {
                activeTask = r;
            }

            boolean isOpen = status == null || status.equalsIgnoreCase("OPEN") || status.equalsIgnoreCase("ОТКРЫТА") || status.equalsIgnoreCase("Открыто");
            if (isOpen) {
                if (selectedCategoryFilter == -1 || r.getCategory_id() == selectedCategoryFilter) {
                    filtered.add(r);
                }
            }
        }

        View cardActive = getView() != null ? getView().findViewById(R.id.card_active_task) : null;
        if (cardActive != null) {
            if (activeTask != null) {
                cardActive.setVisibility(View.VISIBLE);
                TextView tvTitle = cardActive.findViewById(R.id.tv_active_title);
                TextView tvSub = cardActive.findViewById(R.id.tv_active_subtitle);
                TextView tvTime = cardActive.findViewById(R.id.tv_active_time);
                if (tvTitle != null) tvTitle.setText(activeTask.getTitle());
                if (tvSub != null) tvSub.setText(activeTask.getAddress() != null ? activeTask.getAddress() : activeTask.getDescription());
                if (tvTime != null) tvTime.setText(activeTask.getEstimated_minutes() + " мин");
            } else {
                cardActive.setVisibility(View.GONE);
            }
        }

        adapter.setRequests(filtered);
        if (tvRequestsCount != null) {
            tvRequestsCount.setText(String.valueOf(filtered.size()));
        }
    }

    @Override
    public void onHelpClick(Request request) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Принять заявку")
                .setMessage("Взять в работу заявку \"" + request.getTitle() + "\"?")
                .setPositiveButton("Да, помочь", (dialog, which) -> {
                    acceptTask(request);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void acceptTask(Request request) {
        if (user == null) {
            Toast.makeText(getContext(), "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitService retrofitService = new RetrofitService();
        RequestApi requestApi = retrofitService.getRetrofit().create(RequestApi.class);

        requestApi.volunteerResponseAccept(user.getId(), request.getId()).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    String message = "Вы успешно взяли задание!";
                    try {
                        if (response.body() != null) {
                            message = response.body().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    loadRequests();
                    navigateToTasks();
                } else {
                    String errorMsg = "Не удалось взять задание";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getContext(), "Ошибка: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToTasks() {
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.frame_layout, new VolunteerTasksFragment(user));
        transaction.addToBackStack(null);
        transaction.commit();

        if (getActivity() != null) {
            BottomNavigationView nav = getActivity().findViewById(R.id.bottomNavigationView);
            if (nav != null) {
                nav.setSelectedItemId(R.id.frame_request);
            }
        }
    }
}
