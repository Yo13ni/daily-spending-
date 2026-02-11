package com.example.dailyspending;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.util.Calendar;
import java.util.Locale;

public class EditExpenseFragment extends Fragment {

    private EditText editTextTitle, editTextAmount, editTextDate;
    private Spinner spinnerCategory;
    private Button buttonSave, buttonCancel;
    private DBHelper dbHelper;
    private Expense expense;
    private String userId;
    private String[] categories;

    public static final String ARG_EXPENSE_ID = "expense_id";

    public EditExpenseFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edit_expense, container, false);

        editTextTitle = view.findViewById(R.id.editTextTitle);
        editTextAmount = view.findViewById(R.id.editTextAmount);
        editTextDate = view.findViewById(R.id.editTextDate);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        buttonSave = view.findViewById(R.id.buttonSave);
        buttonCancel = view.findViewById(R.id.buttonCancel);

        dbHelper = new DBHelper(getContext());
        userId = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .getString("current_user_id", "1"); // Default to "1" if not set

        // Spinner setup
        categories = getResources().getStringArray(R.array.expense_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Get expense ID from arguments
        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_EXPENSE_ID)) {
            int expenseId = args.getInt(ARG_EXPENSE_ID);
            expense = dbHelper.getExpenseById(expenseId, userId);

            if (expense != null) {
                editTextTitle.setText(expense.getTitle());
                editTextAmount.setText(String.format(Locale.US, "%.2f", expense.getAmount()));
                editTextDate.setText(expense.getDate());
                String category = expense.getCategory() != null ? expense.getCategory() : categories[0];
                spinnerCategory.setSelection(((ArrayAdapter<String>) spinnerCategory.getAdapter()).getPosition(category));
            }
        }

        // Date picker dialog for editTextDate
        editTextDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                    (view1, year, month, dayOfMonth) -> {
                        String dateStr = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        editTextDate.setText(dateStr);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        buttonCancel.setOnClickListener(v -> {
            // Close fragment, go back
            requireActivity().getSupportFragmentManager().popBackStack();
        });

        buttonSave.setOnClickListener(v -> {
            saveExpense();
        });

        return view;
    }

    private void saveExpense() {
        String title = editTextTitle.getText().toString().trim();
        String amount = editTextAmount.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty() || amount.isEmpty() || date.isEmpty()) {
            Toast.makeText(getContext(), "Title, Amount, and Date are required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Update expense object
            expense.setTitle(title);
            expense.setAmount(Double.parseDouble(amount));
            expense.setDate(date);
            expense.setCategory(category);

            boolean updated = dbHelper.updateExpense(expense, userId);

            if (updated) {
                Toast.makeText(getContext(), "Expense updated", Toast.LENGTH_SHORT).show();
                requireActivity().getSupportFragmentManager().popBackStack();
            } else {
                Toast.makeText(getContext(), "Update failed", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount format", Toast.LENGTH_SHORT).show();
        }
    }
}
