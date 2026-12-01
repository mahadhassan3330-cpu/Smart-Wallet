package com.example.smartwallet;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {

    private DatabaseReference databaseReference;

    public interface DataLoadCallback {
        void onDataLoaded(List<TransactionModel> transactions);
        void onError(String error);
    }

    public FirebaseHelper() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("transactions");
    }

    public void addTransaction(TransactionModel transaction) {
        String key = databaseReference.push().getKey();
        if (key != null) {
            transaction.setKey(key);
            databaseReference.child(key).setValue(transaction);
        }
    }

    public void updateTransaction(TransactionModel transaction) {
        if (transaction.getKey() != null) {
            databaseReference.child(transaction.getKey()).setValue(transaction);
        }
    }

    public void deleteTransaction(String key) {
        if (key != null) {
            databaseReference.child(key).removeValue();
        }
    }

    public void getTransactions(String filterType, DataLoadCallback callback) {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TransactionModel> list = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    TransactionModel trans = ds.getValue(TransactionModel.class);
                    if (trans != null) {
                        if (trans.getKey() == null) {
                            trans.setKey(ds.getKey());
                        }
                        if ("All".equalsIgnoreCase(filterType) || filterType.equalsIgnoreCase(trans.getType())) {
                            list.add(0, trans); // Most recent first
                        }
                    }
                }
                callback.onDataLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }
}
