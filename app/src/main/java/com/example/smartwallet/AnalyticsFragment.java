package com.example.smartwallet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsFragment extends Fragment {

    private TextView tvTopCategory, tvTopCategoryAmount, tvTotalCount;
    private FirebaseHelper firebaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        firebaseHelper = new FirebaseHelper();

        tvTopCategory = view.findViewById(R.id.tvTopCategory);
        tvTopCategoryAmount = view.findViewById(R.id.tvTopCategoryAmount);
        tvTotalCount = view.findViewById(R.id.tvTotalCount);

        loadAnalytics();

        return view;
    }

    private void loadAnalytics() {
        if (firebaseHelper == null) return;

        firebaseHelper.getTransactions("All", new FirebaseHelper.DataLoadCallback() {
            @Override
            public void onDataLoaded(List<TransactionModel> transactions) {
                if (!isAdded()) return;

                int count = transactions.size();
                double totalExpense = 0;
                Map<String, Double> categoryTotals = new HashMap<>();

                for (TransactionModel t : transactions) {
                    if ("Expense".equalsIgnoreCase(t.getType())) {
                        totalExpense += t.getAmount();
                        double current = categoryTotals.getOrDefault(t.getCategory(), 0.0);
                        categoryTotals.put(t.getCategory(), current + t.getAmount());
                    }
                }

                String topCategory = "N/A";
                double topAmount = 0;
                for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                    if (entry.getValue() > topAmount) {
                        topAmount = entry.getValue();
                        topCategory = entry.getKey();
                    }
                }

                tvTopCategory.setText(topCategory);
                tvTopCategoryAmount.setText(String.format(Locale.US, "$%.2f spent", topAmount));
                tvTotalCount.setText(String.format(Locale.US, "%d Transactions Logged", count));
            }

            @Override
            public void onError(String error) {}
        });
    }
}
