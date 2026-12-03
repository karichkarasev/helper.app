package org.buterblade.thehelperapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.Request;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class RequestsAdapter extends RecyclerView.Adapter<RequestsAdapter.RequestViewHolder> {

    public interface OnRequestActionListener {
        void onDelete(Request request);
        void onChangeStatus(Request request);
    }

    private List<Request> requests;
    private long currentUserId;
    private OnRequestActionListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM, HH:mm", new Locale("ru"));

    public RequestsAdapter(List<Request> requests, long currentUserId, OnRequestActionListener listener) {
        this.requests = requests;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request request = requests.get(position);
        holder.tvTitle.setText(request.getTitle());
        holder.tvDescription.setText(request.getDescription());
        holder.tvStatus.setText(request.getStatus());
        
        if (request.getCreated_at() != null) {
            holder.tvDate.setText(dateFormat.format(request.getCreated_at()));
        }

        // Проверяем, является ли заявка собственной
        if (request.getClient_id() == currentUserId) {
            holder.ivDelete.setVisibility(View.VISIBLE);
            holder.btnChangeStatus.setVisibility(View.VISIBLE);

            holder.ivDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(request);
            });

            holder.btnChangeStatus.setOnClickListener(v -> {
                if (listener != null) listener.onChangeStatus(request);
            });
        } else {
            holder.ivDelete.setVisibility(View.GONE);
            holder.btnChangeStatus.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return requests == null ? 0 : requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvStatus, tvDate, btnChangeStatus;
        ImageView ivDelete;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvDescription = itemView.findViewById(R.id.tv_item_description);
            tvStatus = itemView.findViewById(R.id.tv_item_status);
            tvDate = itemView.findViewById(R.id.tv_item_date);
            ivDelete = itemView.findViewById(R.id.iv_delete);
            btnChangeStatus = itemView.findViewById(R.id.btn_change_status);
        }
    }
}
