package com.example.smartwallet;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TabTransactionFragment extends Fragment implements TransactionAdapter.OnTransactionActionListener {

    private static final String ARG_TYPE = "filter_type";

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private TransactionAdapter adapter;
    private FirebaseHelper firebaseHelper;
    private String filterType = "All";

    public static TabTransactionFragment newInstance(String filterType) {
        TabTransactionFragment fragment = new TabTransactionFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, filterType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            filterType = getArguments().getString(ARG_TYPE, "All");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_transactions, container, false);

        recyclerView = view.findViewById(R.id.rvTransactions);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);

        firebaseHelper = new FirebaseHelper();

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionAdapter(requireContext(), new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        loadData();

        return view;
    }

    public void loadData() {
        if (firebaseHelper == null) return;

        firebaseHelper.getTransactions(filterType, new FirebaseHelper.DataLoadCallback() {
            @Override
            public void onDataLoaded(List<TransactionModel> transactions) {
                if (!isAdded()) return;
                if (transactions.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.updateData(transactions);
                }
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
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        TransactionModel selected = adapter.getSelectedTransaction();
        if (selected == null) return super.onContextItemSelected(item);

        int itemId = item.getItemId();
        if (itemId == R.id.ctx_edit) {
            onEdit(selected);
            return true;
        } else if (itemId == R.id.ctx_delete) {
            onDelete(selected);
            return true;
        } else if (itemId == R.id.ctx_details) {
            Toast.makeText(requireContext(), "Details: " + selected.getTitle() + " ($" + selected.getAmount() + ")", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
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
