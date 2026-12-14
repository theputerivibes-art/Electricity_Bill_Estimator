package com.example.billestimator;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Maklumat pelajar, penerangan app, cara guna dan link GitHub.
 * Semua teks boleh diubah dalam res/values/strings.xml
 * Link boleh diklik melalui android:autoLink="web" dalam activity_about.xml
 */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdge(this);
        setContentView(R.layout.activity_about);
        InsetsHelper.setupScreen(this, true); // title bar biru + butang back
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
