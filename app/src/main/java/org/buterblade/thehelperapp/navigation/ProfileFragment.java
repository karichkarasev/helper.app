package org.buterblade.thehelperapp.navigation;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import org.buterblade.thehelperapp.R;
import org.buterblade.thehelperapp.model.UserEntity;

public class ProfileFragment extends Fragment {

    private UserEntity user;
    public ProfileFragment(UserEntity user) {
        this.user = user;
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_client_profile, container, false);
    }
}