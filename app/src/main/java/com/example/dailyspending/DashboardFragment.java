package com.example.dailyspending;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private TextView txtTotalSpending;
    private RecyclerView recyclerRecentExpenses;
    private Button btnReports, btnAllExpenses;
    private EditText edtSearchExpense;
    private ImageView menuIcon;
    private DBHelper dbHelper;
    private RecentExpenseAdapter adapter;
    private List<Expense> fullRecentList = new ArrayList<>();
    private String currentUserId;

    public DashboardFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        dbHelper = new DBHelper(getContext());
        currentUserId = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .getString("current_user_id", "1"); // Default to "1" if not set

        txtTotalSpending = view.findViewById(R.id.txtTotalSpending);
        recyclerRecentExpenses = view.findViewById(R.id.recyclerRecentExpenses);
        edtSearchExpense = view.findViewById(R.id.edtSearchExpense);
        btnAllExpenses = view.findViewById(R.id.btnAllExpenses);
        btnReports = view.findViewById(R.id.btnReports);


        loadTotalSpending();
        loadRecentExpenses();

        edtSearchExpense.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRecentExpenses(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnAllExpenses.setOnClickListener(v -> getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new AllExpensesFragment())
                .addToBackStack(null)
                .commit());

        btnReports.setOnClickListener(v -> getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new ReportsFragment())
                .addToBackStack(null)
                .commit());


        return view;
    }

    private void loadTotalSpending() {
        double total = dbHelper.getSpentThisMonth(currentUserId);
        txtTotalSpending.setText("Total This Month: $" + String.format("%.2f", total));
    }

    private void loadRecentExpenses() {
        List<Expense> all = dbHelper.getAllExpenses(currentUserId);
        fullRecentList = all.subList(0, Math.min(5, all.size()));
        adapter = new RecentExpenseAdapter(fullRecentList);
        recyclerRecentExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerRecentExpenses.setAdapter(adapter);
    }

    private void filterRecentExpenses(String query) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : fullRecentList) {
            if (expense.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(expense);
            }
        }
        adapter.updateData(filtered);
    }
}