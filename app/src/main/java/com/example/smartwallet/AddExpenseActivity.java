package com.example.smartwallet;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputLayout tilTitle, tilAmount, tilDate;
    private TextInputEditText etTitle, etAmount, etDate;
    private Spinner spinnerType, spinnerCategory;
    private Button btnSave;

    private FirebaseHelper firebaseHelper;
    private Calendar calendar = Calendar.getInstance();
    private String editTransactionKey = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        firebaseHelper = new FirebaseHelper();

        initViews();
        setupSpinners();
        setupDatePicker();

        editTransactionKey = getIntent().getStringExtra("edit_key");
        if (editTransactionKey != null) {
            String title = getIntent().getStringExtra("edit_title");
            double amount = getIntent().getDoubleExtra("edit_amount", 0.0);
            String date = getIntent().getStringExtra("edit_date");
            if (title != null) etTitle.setText(title);
            if (amount > 0) etAmount.setText(String.valueOf(amount));
            if (date != null) etDate.setText(date);
        } else {
            updateDateLabel();
        }

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbarAddExpense);
        tilTitle = findViewById(R.id.tilAddTitle);
        tilAmount = findViewById(R.id.tilAddAmount);
        tilDate = findViewById(R.id.tilAddDate);

        etTitle = findViewById(R.id.etAddTitle);
        etAmount = findViewById(R.id.etAddAmount);
        etDate = findViewById(R.id.etAddDate);

        spinnerType = findViewById(R.id.spinnerType);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSaveTransaction);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(editTransactionKey != null ? R.string.edit_transaction_title : R.string.add_transaction_title);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                this, R.array.transaction_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateCategorySpinner(position == 0 ? R.array.categories_expense : R.array.categories_income);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateCategorySpinner(int arrayResId) {
        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                this, arrayResId, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            new DatePickerDialog(AddExpenseActivity.this, (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateLabel();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        etDate.setText(sdf.format(calendar.getTime()));
    }

    private void saveTransaction() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";

        tilTitle.setError(null);
        tilAmount.setError(null);

        if (TextUtils.isEmpty(title)) {
            tilTitle.setError(getString(R.string.err_empty_title));
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            tilAmount.setError(getString(R.string.err_empty_amount));
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                tilAmount.setError(getString(R.string.err_invalid_amount));
                return;
            }
        } catch (NumberFormatException e) {
            tilAmount.setError(getString(R.string.err_invalid_amount));
            return;
        }

        String type = spinnerType.getSelectedItem().toString();
        String category = spinnerCategory.getSelectedItem().toString();

        TransactionModel trans = new TransactionModel(title, amount, category, type, date);
        if (editTransactionKey != null) {
            trans.setKey(editTransactionKey);
            firebaseHelper.updateTransaction(trans);
        } else {
            firebaseHelper.addTransaction(trans);
        }

        Toast.makeText(this, getString(R.string.msg_trans_added), Toast.LENGTH_SHORT).show();
        finish();
    }
}
