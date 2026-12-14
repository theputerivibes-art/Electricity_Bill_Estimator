package com.example.billestimator;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.slider.Slider;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Papar detail penuh satu rekod, serta boleh edit atau delete. */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_ID = "extra_bill_id";

    private DatabaseHelper db;
    private Bill bill;

    private TextView tvDMonth, tvDUnit, tvDTotal, tvDRebate, tvDFinal;
    private Spinner spinnerEditMonth;
    private TextInputLayout layoutEditUnit;
    private TextInputEditText etEditUnit;
    private Slider sliderEditRebate;
    private TextView tvEditRebateValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_detail);
        InsetsHelper.setupScreen(this, true); // title bar biru + butang back

        db = new DatabaseHelper(this);
        long id = getIntent().getLongExtra(EXTRA_BILL_ID, -1);
        bill = db.getBill(id);

        if (bill == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDMonth = findViewById(R.id.tvDMonth);
        tvDUnit = findViewById(R.id.tvDUnit);
        tvDTotal = findViewById(R.id.tvDTotal);
        tvDRebate = findViewById(R.id.tvDRebate);
        tvDFinal = findViewById(R.id.tvDFinal);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        layoutEditUnit = findViewById(R.id.layoutEditUnit);
        etEditUnit = findViewById(R.id.etEditUnit);
        sliderEditRebate = findViewById(R.id.sliderEditRebate);
        tvEditRebateValue = findViewById(R.id.tvEditRebateValue);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(adapter);

        sliderEditRebate.setLabelFormatter(value -> BillCalculator.formatPercent(value));
        sliderEditRebate.addOnChangeListener((slider, value, fromUser) ->
                tvEditRebateValue.setText(BillCalculator.formatPercent(value)));

        showDetails();
        fillEditForm();

        findViewById(R.id.btnUpdate).setOnClickListener(v -> updateBill());
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    private void showDetails() {
        tvDMonth.setText(bill.getMonth());
        tvDUnit.setText(getString(R.string.unit_value, bill.getUnit()));
        tvDTotal.setText(BillCalculator.formatRM(bill.getTotalCharges()));
        tvDRebate.setText(BillCalculator.formatPercent(bill.getRebate()));
        tvDFinal.setText(BillCalculator.formatRM(bill.getFinalCost()));
    }

    private void fillEditForm() {
        spinnerEditMonth.setSelection(bill.getMonthNo());
        etEditUnit.setText(String.valueOf(bill.getUnit()));

        // Slider step = 0.5, jadi bundarkan ke 0.5 terdekat untuk elak crash
        float rebate = Math.round(bill.getRebate() * 2) / 2f;
        rebate = Math.max(BillCalculator.MIN_REBATE, Math.min(BillCalculator.MAX_REBATE, rebate));
        sliderEditRebate.setValue(rebate);
        tvEditRebateValue.setText(BillCalculator.formatPercent(rebate));
    }

    private void updateBill() {
        layoutEditUnit.setError(null);

        int monthPos = spinnerEditMonth.getSelectedItemPosition();
        if (monthPos == 0) {
            Toast.makeText(this, R.string.error_month, Toast.LENGTH_SHORT).show();
            return;
        }

        String unitText = etEditUnit.getText() == null ? "" : etEditUnit.getText().toString().trim();
        if (unitText.isEmpty()) {
            layoutEditUnit.setError(getString(R.string.error_unit_empty));
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            layoutEditUnit.setError(getString(R.string.error_unit_range));
            return;
        }

        if (unit < BillCalculator.MIN_UNIT || unit > BillCalculator.MAX_UNIT) {
            layoutEditUnit.setError(getString(R.string.error_unit_range));
            return;
        }

        double rebate = sliderEditRebate.getValue();
        double total = BillCalculator.totalCharges(unit);
        double finalCost = BillCalculator.finalCost(total, rebate);

        bill.update(spinnerEditMonth.getSelectedItem().toString(), monthPos,
                unit, rebate, total, finalCost);

        if (db.updateBill(bill) > 0) {
            showDetails();
            hideKeyboard();
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_message, bill.getMonth()))
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    db.deleteBill(bill.getId());
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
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

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
