package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment implements TransactionAdapter.OnTransactionActionListener {

    private TextView tvTotalBalance, tvTotalIncome, tvTotalExpense;
    private View cardAddExpense, cardViewHistory, cardAnalytics, cardProfile;
    private RecyclerView rvRecent;

    private FirebaseHelper firebaseHelper;
    private TransactionAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        firebaseHelper = new FirebaseHelper();

        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);

        cardAddExpense = view.findViewById(R.id.cardAddExpense);
        cardViewHistory = view.findViewById(R.id.cardViewHistory);
        cardAnalytics = view.findViewById(R.id.cardAnalytics);
        cardProfile = view.findViewById(R.id.cardProfile);

        rvRecent = view.findViewById(R.id.rvRecentTransactions);

        rvRecent.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionAdapter(requireContext(), new ArrayList<>(), this);
        rvRecent.setAdapter(adapter);

        setupCardClicks();
        loadDashboardData();

        return view;
    }

    private void setupCardClicks() {
        cardAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddExpenseActivity.class);
            startActivity(intent);
        });

        cardViewHistory.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectNavigationItem(R.id.nav_transactions);
            }
        });

        cardAnalytics.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectNavigationItem(R.id.nav_analytics);
            }
        });

        cardProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void loadDashboardData() {
        if (firebaseHelper == null) return;

        firebaseHelper.getTransactions("All", new FirebaseHelper.DataLoadCallback() {
            @Override
            public void onDataLoaded(List<TransactionModel> transactions) {
                if (!isAdded()) return;

                double totalIncome = 0;
                double totalExpense = 0;

                for (TransactionModel t : transactions) {
                    if ("Income".equalsIgnoreCase(t.getType())) {
                        totalIncome += t.getAmount();
                    } else {
                        totalExpense += t.getAmount();
                    }
                }

                double balance = totalIncome - totalExpense;

                tvTotalBalance.setText(String.format(Locale.US, "$%.2f", balance));
                tvTotalIncome.setText(String.format(Locale.US, "$%.2f", totalIncome));
                tvTotalExpense.setText(String.format(Locale.US, "$%.2f", totalExpense));

                List<TransactionModel> recent = transactions.size() > 3 ? transactions.subList(0, 3) : transactions;
                adapter.updateData(recent);
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onEdit(TransactionModel transaction) {
        Intent intent = new Intent(requireContext(), AddExpenseActivity.class);
        intent.putExtra("edit_key", transaction.getKey());
        intent.putExtra("edit_title", transaction.getTitle());
        intent.putExtra("edit_amount", transaction.getAmount());
        intent.putExtra("edit_date", transaction.getDate());
        startActivity(intent);
    }

    @Override
    public void onDelete(TransactionModel transaction) {
        firebaseHelper.deleteTransaction(transaction.getKey());
        Toast.makeText(requireContext(), getString(R.string.msg_trans_deleted), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemClick(TransactionModel transaction) {
        Toast.makeText(requireContext(), transaction.getTitle() + ": $" + transaction.getAmount(), Toast.LENGTH_SHORT).show();
    }
}
