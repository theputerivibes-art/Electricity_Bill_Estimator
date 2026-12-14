package com.example.billestimator;

import android.graphics.Color;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

/**
 * Setup title bar (toolbar biru) dan jarak status bar / navigation bar / keyboard
 * untuk setiap page.
 */
public final class InsetsHelper {

    private InsetsHelper() {
    }

    /** Panggil SEBELUM setContentView(). Ikon status bar putih, nav bar terang. */
    public static void enableEdgeToEdge(AppCompatActivity activity) {
        EdgeToEdge.enable(activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
    }

    /** Panggil SELEPAS setContentView(). */
    public static void setupScreen(AppCompatActivity activity, boolean showBack) {
        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        if (showBack && activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        View root = activity.findViewById(R.id.screenRoot);
        View appBar = activity.findViewById(R.id.appBar);
        View content = activity.findViewById(R.id.screenContent);

        final int left = content.getPaddingLeft();
        final int top = content.getPaddingTop();
        final int right = content.getPaddingRight();
        final int bottom = content.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());

            // Toolbar biru memanjang ke belakang status bar
            appBar.setPadding(bars.left, bars.top, bars.right, 0);

            // Kandungan tak terlindung oleh nav bar atau keyboard
            content.setPadding(left + bars.left, top, right + bars.right,
                    bottom + Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
