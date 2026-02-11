 package com.example.dailyspending;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AllExpensesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private DBHelper dbHelper;
    private String userId;

    public AllExpensesFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_expenses, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewExpenses);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setHasFixedSize(true);

        dbHelper = new DBHelper(getContext());
        userId = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .getString("current_user_id", "1"); // Default to "1" if not set

        expenseList = new ArrayList<>(dbHelper.getAllExpenses(userId));

        adapter = new ExpenseAdapter(getContext(), expenseList, new ExpenseAdapter.OnExpenseActionListener() {
            @Override
            public void onEdit(Expense expense) {
                Bundle bundle = new Bundle();
                bundle.putInt(EditExpenseFragment.ARG_EXPENSE_ID, expense.getId());
                EditExpenseFragment editFragment = new EditExpenseFragment();
                editFragment.setArguments(bundle);
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, editFragment)
                        .addToBackStack(null)
                        .commit();
                Toast.makeText(getContext(), "Edit: " + expense.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDelete(Expense expense) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Delete Expense")
                        .setMessage("Are you sure you want to delete \"" + expense.getTitle() + "\"?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteExpenseById(expense.getId(), userId);
                            if (deleted) {
                                expenseList.remove(expense);
                                adapter.notifyDataSetChanged();
                                Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Delete failed", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            }

            @Override
            public void onItemClick(Expense expense) {
                Toast.makeText(getContext(), "Clicked: " + expense.getTitle(), Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setAdapter(adapter);

        return view;
    }
}
