package com.example.dailyspending;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private TextView txtSettingsTitle;
    private Button btnLogout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        txtSettingsTitle = view.findViewById(R.id.txtSettingsTitle);

        // Add logout button dynamically if needed
        btnLogout = new Button(getContext());
        btnLogout.setText("Logout");
        btnLogout.setBackgroundTintList(getContext().getResources().getColorStateList(android.R.color.holo_red_dark));
        btnLogout.setTextColor(getContext().getResources().getColor(android.R.color.white));
        ((LinearLayout) view).addView(btnLogout);

        btnLogout.setOnClickListener(v -> {
            // Clear user session
            SharedPreferences prefs = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            prefs.edit().remove("current_user_id").apply();
            // Navigate to login screen (adjust as needed)
            getActivity().finish();
        });

        return view;
    }
}