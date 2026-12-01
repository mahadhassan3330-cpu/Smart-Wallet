package com.example.smartwallet;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class TransactionPagerAdapter extends FragmentStateAdapter {

    public TransactionPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return TabTransactionFragment.newInstance("Income");
            case 2:
                return TabTransactionFragment.newInstance("Expense");
            case 0:
            default:
                return TabTransactionFragment.newInstance("All");
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
