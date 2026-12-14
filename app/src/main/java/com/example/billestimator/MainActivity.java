package com.example.billestimator;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.slider.Slider;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private View root;
    private Spinner spinnerMonth;
    private TextInputLayout layoutUnit;
    private TextInputEditText etUnit;
    private Slider sliderRebate;
    private TextView tvRebateValue, tvTotal, tvResultRebate, tvFinal;
    private MaterialCardView cardResult;
    private Button btnSave;

    private DatabaseHelper db;

    /** Keputusan kiraan terakhir. Null = belum kira / input dah berubah. */
    private Bill currentBill = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_main);
        InsetsHelper.setupScreen(this, false); // title bar biru, tiada butang back

        root = findViewById(R.id.screenRoot);

        db = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        layoutUnit = findViewById(R.id.layoutUnit);
        etUnit = findViewById(R.id.etUnit);
        sliderRebate = findViewById(R.id.sliderRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotal = findViewById(R.id.tvTotal);
        tvResultRebate = findViewById(R.id.tvResultRebate);
        tvFinal = findViewById(R.id.tvFinal);
        cardResult = findViewById(R.id.cardResult);
        btnSave = findViewById(R.id.btnSave);

        // Spinner bulan
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Slider rebat
        tvRebateValue.setText(BillCalculator.formatPercent(0));
        sliderRebate.setLabelFormatter(value -> BillCalculator.formatPercent(value));
        sliderRebate.addOnChangeListener((slider, value, fromUser) -> {
            tvRebateValue.setText(BillCalculator.formatPercent(value));
            clearResult();
        });

        // Bila input berubah, result lama dibuang supaya data yang disimpan sentiasa tepat
        etUnit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutUnit.setError(null);
                clearResult();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Tekan "Done" pada keyboard terus kira
        etUnit.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate();
                return true;
            }
            return false;
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetForm());
        findViewById(R.id.btnHistory).setOnClickListener(v -> openHistory());
        btnSave.setOnClickListener(v -> saveBill());
    }

    private void calculate() {
        // 1. Semak bulan
        int monthPos = spinnerMonth.getSelectedItemPosition();
        if (monthPos == 0) {
            showMessage(getString(R.string.error_month));
            return;
        }

        // 2. Semak unit
        String unitText = etUnit.getText() == null ? "" : etUnit.getText().toString().trim();
        if (unitText.isEmpty()) {
            layoutUnit.setError(getString(R.string.error_unit_empty));
            etUnit.requestFocus();
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            layoutUnit.setError(getString(R.string.error_unit_range));
            return;
        }

        if (unit < BillCalculator.MIN_UNIT || unit > BillCalculator.MAX_UNIT) {
            layoutUnit.setError(getString(R.string.error_unit_range));
            etUnit.requestFocus();
            return;
        }

        // 3. Kira
        double rebate = sliderRebate.getValue();
        double total = BillCalculator.totalCharges(unit);
        double finalCost = BillCalculator.finalCost(total, rebate);

        currentBill = new Bill(spinnerMonth.getSelectedItem().toString(), monthPos,
                unit, rebate, total, finalCost);

        // 4. Papar result di page yang sama
        tvTotal.setText(BillCalculator.formatRM(total));
        tvResultRebate.setText(BillCalculator.formatPercent(rebate));
        tvFinal.setText(BillCalculator.formatRM(finalCost));
        cardResult.setVisibility(View.VISIBLE);
        btnSave.setEnabled(true);
        hideKeyboard();
    }

    private void saveBill() {
        if (currentBill == null) {
            showMessage(getString(R.string.error_calculate_first));
            return;
        }

        long id = db.insertBill(currentBill);
        if (id == -1) {
            showMessage(getString(R.string.error_save_failed));
            return;
        }

        Snackbar.make(root, getString(R.string.msg_saved, currentBill.getMonth()),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.action_view, v -> openHistory())
                .show();

        // Elak simpan rekod yang sama dua kali
        currentBill = null;
        btnSave.setEnabled(false);
    }

    private void clearResult() {
        currentBill = null;
        if (cardResult != null) {
            cardResult.setVisibility(View.GONE);
        }
        if (btnSave != null) {
            btnSave.setEnabled(false);
        }
    }

    private void resetForm() {
        spinnerMonth.setSelection(0);
        etUnit.setText("");
        sliderRebate.setValue(0f);
        layoutUnit.setError(null);
        clearResult();
        showMessage(getString(R.string.msg_reset));
    }

    private void openHistory() {
        startActivity(new Intent(this, HistoryActivity.class));
    }

    private void showMessage(String message) {
        Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            view.clearFocus();
        }
    }

    // ----- Menu di title bar -----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            openHistory();
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
