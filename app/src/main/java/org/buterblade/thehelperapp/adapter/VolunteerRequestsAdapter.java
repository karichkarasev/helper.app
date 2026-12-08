package org.buterblade.thehelperapp.adapter;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.Request;

import java.util.List;
import java.util.Locale;

public class VolunteerRequestsAdapter extends RecyclerView.Adapter<VolunteerRequestsAdapter.ViewHolder> {

    public interface OnHelpClickListener {
        void onHelpClick(Request request);
    }

    private List<Request> requests;
    private OnHelpClickListener listener;

    public VolunteerRequestsAdapter(List<Request> requests, OnHelpClickListener listener) {
        this.requests = requests;
        this.listener = listener;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_volunteer_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Request request = requests.get(position);
        holder.tvCategory.setText(request.getCategory_id() == 1 ? "Продукты" : (request.getCategory_id() == 2 ? "Образование" : "Помощь"));
        holder.tvDistance.setText(calculateDistance(holder.itemView, request));
        holder.tvTitle.setText(request.getTitle());
        holder.tvRequester.setText(request.getDescription() != null && !request.getDescription().isEmpty() ? request.getDescription() : "Нужна помощь волонтёра");
        holder.tvTime.setText("Займет: ~" + (request.getEstimated_minutes() > 0 ? request.getEstimated_minutes() : 15) + " мин");
        holder.tvAddress.setText(request.getAddress());

        holder.btnHelp.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHelpClick(request);
            }
        });
    }

    private String calculateDistance(View view, Request request) {
        if (request.getLatitude() == 0 && request.getLongitude() == 0) {
            return "Ошибка при попытке получения расстояния";
        }

        double volunteerLat = 0;
        double volunteerLon = 0;

        try {
            Context context = view.getContext();
            LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (locationManager != null) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    Location loc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (loc == null) {
                        loc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    }
                    if (loc != null) {
                        volunteerLat = loc.getLatitude();
                        volunteerLon = loc.getLongitude();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        float[] results = new float[1];
        Location.distanceBetween(volunteerLat, volunteerLon, request.getLatitude(), request.getLongitude(), results);
        float meters = results[0];

        if (meters < 1000) {
            return Math.round(meters) + " м от вас";
        } else {
            return String.format(Locale.getDefault(), "%.1f км от вас", meters / 1000.0);
        }
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvDistance, tvTitle, tvRequester, tvTime, tvAddress;
        View btnHelp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDistance = itemView.findViewById(R.id.tv_distance);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvRequester = itemView.findViewById(R.id.tv_requester);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvAddress = itemView.findViewById(R.id.tv_address);
            btnHelp = itemView.findViewById(R.id.btn_help);
        }
    }
}
