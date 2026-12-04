package org.buterblade.thehelperapp.navigation;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.auth.LoginActivity;
import org.buterblade.thehelperapp.model.UserEntity;
import org.buterblade.thehelperapp.navigation.volunteer.VolunteerFormFragment;

public class ProfileFragment extends Fragment {

    private UserEntity user;

    public ProfileFragment(UserEntity user) {
        this.user = user;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_client_profile, container, false);

        if (user != null) {
            TextView tvFullName = view.findViewById(R.id.tv_full_name);
            TextView tvUserName = view.findViewById(R.id.tv_user_name);
            tvFullName.setText(String.format("%s %s", user.getFirstName(), user.getSecondName()));
            tvUserName.setText(String.format("@%s", user.getUsername()));
        }

        setupActionItem(view.findViewById(R.id.item_history), R.drawable.ic_clipboard, R.string.action_history);
        setupActionItem(view.findViewById(R.id.item_become_volunteer), R.drawable.ic_heart, R.string.become_volunteer);
        setupActionItem(view.findViewById(R.id.item_personal_data), R.drawable.ic_person, R.string.action_personal_data);
        setupActionItem(view.findViewById(R.id.item_notifications), R.drawable.ic_bell, R.string.action_notifications);
        setupActionItem(view.findViewById(R.id.item_support), R.drawable.ic_chat, R.string.action_support);
        setupActionItem(view.findViewById(R.id.item_settings), R.drawable.ic_settings, R.string.action_settings);
        setupActionItem(view.findViewById(R.id.item_logout), R.drawable.ic_lock, R.string.action_logout);

        view.findViewById(R.id.item_become_volunteer).setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.frame_layout, new VolunteerFormFragment(user));
            transaction.addToBackStack(null);
            transaction.commit();
        });

        view.findViewById(R.id.item_logout).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        view.findViewById(R.id.item_settings).setOnClickListener(v -> {
            Toast.makeText(getContext(), R.string.action_settings, Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void setupActionItem(View itemView, int iconRes, int textRes) {
        if (itemView == null) return;
        ImageView icon = itemView.findViewById(R.id.iv_action_icon);
        TextView text = itemView.findViewById(R.id.tv_action_name);
        if (icon != null) icon.setImageResource(iconRes);
        if (text != null) text.setText(textRes);
    }
}
