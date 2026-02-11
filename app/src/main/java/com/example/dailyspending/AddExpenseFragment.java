package com.example.dailyspending;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddExpenseFragment extends Fragment {

    private EditText editTextTitle, editTextAmount, editTextDate;
    private Spinner spinnerCategory;
    private Button buttonSave;
    private DBHelper dbHelper;
    private String[] categories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.add_expense, container, false);

        // Initialize views
        editTextTitle = view.findViewById(R.id.editTextTitle);
        editTextAmount = view.findViewById(R.id.editTextAmount);
        editTextDate = view.findViewById(R.id.editTextDate);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        buttonSave = view.findViewById(R.id.buttonSave);

        dbHelper = new DBHelper(getActivity());

        // Spinner setup
        categories = getResources().getStringArray(R.array.expense_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getActivity(),
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Date Picker
        editTextDate.setOnClickListener(v -> showDatePicker());

        // Save Button
        buttonSave.setOnClickListener(v -> saveExpense());

        return view;
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog pickerDialog = new DatePickerDialog(getActivity(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    // Format date as yyyy-MM-dd
                    String formattedDate = String.format(Locale.US, "%d-%02d-%02d", year1, monthOfYear + 1, dayOfMonth);
                    editTextDate.setText(formattedDate);
                }, year, month, day);
        pickerDialog.show();
    }

    private void saveExpense() {
        String title = editTextTitle.getText().toString().trim();
        String amount = editTextAmount.getText().toString().trim();
        String date = editTextDate.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amount) || TextUtils.isEmpty(date)) {
            Toast.makeText(getActivity(), "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Retrieve userId from shared preferences
        String userId = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .getString("current_user_id", "1"); // Default to "1" if not set

        boolean inserted = dbHelper.insertExpense(userId, title, amount, date, category);

        if (inserted) {
            Toast.makeText(getActivity(), "Expense Saved", Toast.LENGTH_SHORT).show();
            clearForm();
            // Navigate to AllExpensesFragment
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AllExpensesFragment())
                    .commit();
        } else {
            Toast.makeText(getActivity(), "Error saving expense", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        editTextTitle.setText("");
        editTextAmount.setText("");
        editTextDate.setText("");
        spinnerCategory.setSelection(0);
    }
}
