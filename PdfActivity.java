package com.ficoacademy.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class PdfActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String name = getIntent().getStringExtra("name");
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        setContentView(scroll);
        if (!MainActivity.safeName(name)) { finish(); return; }
        try {
            File f = new File(getCacheDir(), name);
            try (InputStream in = getAssets().open("www/pdf/" + name); OutputStream out = new FileOutputStream(f)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            int width = getResources().getDisplayMetrics().widthPixels;
            try (PdfRenderer r = new PdfRenderer(ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY))) {
                for (int i = 0; i < r.getPageCount(); i++) {
                    try (PdfRenderer.Page p = r.openPage(i)) {
                        Bitmap bm = Bitmap.createBitmap(width, width * p.getHeight() / p.getWidth(), Bitmap.Config.ARGB_8888);
                        bm.eraseColor(Color.WHITE);
                        p.render(bm, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                        ImageView img = new ImageView(this);
                        img.setAdjustViewBounds(true);
                        img.setImageBitmap(bm);
                        img.setPadding(0, 0, 0, 12);
                        list.addView(img);
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not open PDF", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
