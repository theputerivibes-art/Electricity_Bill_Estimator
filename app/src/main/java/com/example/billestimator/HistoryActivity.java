package com.example.billestimator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Papar senarai Month + Final cost sahaja dalam ListView. */
public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ListView listView;
    private TextView tvCount;
    private List<Bill> bills = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_history);
        InsetsHelper.setupScreen(this, true); // title bar biru + butang back

        db = new DatabaseHelper(this);
        listView = findViewById(R.id.listBills);
        tvCount = findViewById(R.id.tvCount);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_BILL_ID, bills.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload setiap kali kembali dari DetailActivity (selepas edit / delete)
        loadBills();
    }

    private void loadBills() {
        bills = db.getAllBills();

        List<Map<String, String>> data = new ArrayList<>();
        for (Bill bill : bills) {
            Map<String, String> row = new HashMap<>();
            row.put("month", bill.getMonth());
            row.put("final", BillCalculator.formatRM(bill.getFinalCost()));
            data.add(row);
        }

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                data,
                R.layout.item_bill,
                new String[]{"month", "final"},
                new int[]{R.id.tvItemMonth, R.id.tvItemFinal});
        listView.setAdapter(adapter);

        tvCount.setText(getString(R.string.history_count, bills.size()));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
