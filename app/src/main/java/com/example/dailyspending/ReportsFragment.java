package com.example.dailyspending;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportsFragment extends Fragment {

    private TextView monthlySummary, categorySummary;
    private LineChart lineChart;
    private DBHelper dbHelper;
    private String currentUserId;

    public static class CategoryAmount {
        public String category;
        public double amount;

        public CategoryAmount(String category, double amount) {
            this.category = category;
            this.amount = amount;
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reports, container, false);

        dbHelper = new DBHelper(getContext());
        currentUserId = getContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .getString("current_user_id", "1"); // Default to "1" if not set

        monthlySummary = view.findViewById(R.id.monthlySummary);
        categorySummary = view.findViewById(R.id.categorySummary);
        lineChart = view.findViewById(R.id.lineChart);

        loadReportData();
        setupLineChart();

        return view;
    }

    private void loadReportData() {
        double totalExpense = dbHelper.getMonthlyTotalExpense(currentUserId);
        monthlySummary.setText("You spent a total of $" + String.format("%.2f", totalExpense) + " this month.");

        Map<String, Double> categoryTotals = dbHelper.getTotalExpensesByCategory(currentUserId);
        StringBuilder categoryBuilder = new StringBuilder();
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            categoryBuilder.append(entry.getKey())
                    .append(": $")
                    .append(String.format("%.2f", entry.getValue()))
                    .append("\n");
        }
        categorySummary.setText(categoryBuilder.toString().trim());
    }

    private void setupLineChart() {
        List<DBHelper.MonthAmount> monthlyData = dbHelper.getLast6MonthsSpending(currentUserId);
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < monthlyData.size(); i++) {
            entries.add(new Entry(i, (float) monthlyData.get(i).amount));
            labels.add(monthlyData.get(i).month);
        }

        LineDataSet dataSet = new LineDataSet(entries, "Monthly Spending");
        dataSet.setColor(0xFF6200EE); // Purple
        dataSet.setValueTextColor(0xFF000000); // Black
        dataSet.setLineWidth(2f);
        dataSet.setCircleColor(0xFF6200EE);
        dataSet.setCircleRadius(4f);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        Description description = new Description();
        description.setText("Spending Over Last 6 Months ($)");
        lineChart.setDescription(description);

        // Fix: Use ValueFormatter to format X-axis labels
        lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = Math.round(value); // Safely convert float to int
                return (index >= 0 && index < labels.size()) ? labels.get(index) : "";
            }
        });

        lineChart.getXAxis().setTextColor(0xFF000000);
        lineChart.getAxisLeft().setTextColor(0xFF000000);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getLegend().setTextColor(0xFF000000);
        lineChart.invalidate();
    }
}