package org.buterblade.thehelperapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.Request;

import java.util.List;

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
        holder.tvDistance.setText("450 м от вас");
        holder.tvTitle.setText(request.getTitle());
        holder.tvRequester.setText(request.getDescription() != null && !request.getDescription().isEmpty() ? request.getDescription() : "Нужна помощь волонтёра");
        holder.tvTime.setText("Сегодня, до 18:00 · около " + (request.getEstimated_minutes() > 0 ? request.getEstimated_minutes() : 15) + " мин");
        holder.tvAddress.setText(request.getAddress() != null && !request.getAddress().isEmpty() ? request.getAddress() : "ул. Лесная, 8");

        holder.btnHelp.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHelpClick(request);
            }
        });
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
