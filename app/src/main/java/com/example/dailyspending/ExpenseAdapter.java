package com.example.dailyspending;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    public interface OnExpenseActionListener {
        void onEdit(Expense expense);
        void onDelete(Expense expense);
        void onItemClick(Expense expense);
    }

    private List<Expense> expenseList;
    private Context context;
    private OnExpenseActionListener listener;

    public ExpenseAdapter(Context context, List<Expense> expenseList, OnExpenseActionListener listener) {
        this.context = context;
        this.expenseList = expenseList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseAdapter.ViewHolder holder, int position) {
        Expense expense = expenseList.get(position);

        holder.textViewTitle.setText(expense.getTitle());
        holder.textViewAmount.setText(String.valueOf(expense.getAmount()));
        holder.textViewDate.setText(expense.getDate());
        // TODO: set category icon if you have one

        holder.itemView.setOnClickListener(v -> listener.onItemClick(expense));

        holder.imageButtonEdit.setOnClickListener(v -> listener.onEdit(expense));

        holder.imageButtonDelete.setOnClickListener(v -> listener.onDelete(expense));
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle, textViewAmount, textViewDate;
        ImageView imageViewCategory;
        ImageButton imageButtonEdit, imageButtonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textTitle);
            textViewAmount = itemView.findViewById(R.id.textAmount);
            textViewDate = itemView.findViewById(R.id.textDate);
            imageViewCategory = itemView.findViewById(R.id.imageCategory);
            imageButtonEdit = itemView.findViewById(R.id.imageButtonEdit);
            imageButtonDelete = itemView.findViewById(R.id.imageButtonDelete);
        }
    }

}



