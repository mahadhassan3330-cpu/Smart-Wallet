package com.example.smartwallet;

import android.content.Context;
import android.graphics.Color;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private List<TransactionModel> transactionList;
    private OnTransactionActionListener listener;
    private int selectedPosition = -1;

    public interface OnTransactionActionListener {
        void onEdit(TransactionModel transaction);
        void onDelete(TransactionModel transaction);
        void onItemClick(TransactionModel transaction);
    }

    public TransactionAdapter(Context context, List<TransactionModel> transactionList, OnTransactionActionListener listener) {
        this.context = context;
        this.transactionList = transactionList;
        this.listener = listener;
    }

    public void updateData(List<TransactionModel> newList) {
        this.transactionList = newList;
        notifyDataSetChanged();
    }

    public TransactionModel getSelectedTransaction() {
        if (selectedPosition >= 0 && selectedPosition < transactionList.size()) {
            return transactionList.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionModel trans = transactionList.get(position);

        holder.tvTitle.setText(trans.getTitle());
        holder.tvCategoryDate.setText(String.format("%s • %s", trans.getCategory(), trans.getDate()));

        if ("Income".equalsIgnoreCase(trans.getType())) {
            holder.imgIcon.setImageResource(R.drawable.ic_income);
            holder.tvAmount.setText(String.format(Locale.US, "+$%.2f", trans.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.income_green));
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_expense);
            holder.tvAmount.setText(String.format(Locale.US, "-$%.2f", trans.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.expense_red));
        }

        // Item Click Listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(trans);
            }
        });

        // Long Press Context Menu
        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            v.showContextMenu();
            return true;
        });

        // Popup Menu on More Button Click
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.inflate(R.menu.popup_menu);
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.pop_quick_edit) {
                    if (listener != null) listener.onEdit(trans);
                    return true;
                } else if (itemId == R.id.pop_delete) {
                    if (listener != null) listener.onDelete(trans);
                    return true;
                } else if (itemId == R.id.pop_share) {
                    Toast.makeText(context, "Sharing: " + trans.getTitle() + " ($" + trans.getAmount() + ")", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public class TransactionViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        ImageView imgIcon;
        TextView tvTitle, tvCategoryDate, tvAmount;
        ImageButton btnMore;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgTransTypeIcon);
            tvTitle = itemView.findViewById(R.id.tvTransTitle);
            tvCategoryDate = itemView.findViewById(R.id.tvTransCategoryDate);
            tvAmount = itemView.findViewById(R.id.tvTransAmount);
            btnMore = itemView.findViewById(R.id.btnItemMore);

            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            menu.setHeaderTitle("Select Action");
            menu.add(this.getAdapterPosition(), R.id.ctx_edit, 0, R.string.menu_edit);
            menu.add(this.getAdapterPosition(), R.id.ctx_delete, 1, R.string.menu_delete);
            menu.add(this.getAdapterPosition(), R.id.ctx_details, 2, R.string.menu_details);
        }
    }
}
