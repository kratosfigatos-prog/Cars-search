// language: Java, file: app/src/main/java/com/carid/MainActivity.java
package com.carid;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.*;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private ObjectClassifier classifier;
    private ImageView preview;
    private TextView result;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private static final int REQ_PICK = 1001;
    private static final int REQ_CAMERA = 1002;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);

        Button camera = new Button(this);
        camera.setText("Сфоткать машину");
        camera.setOnClickListener(v -> {
            try {
                Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                if (i.resolveActivity(getPackageManager()) != null) {
                    startActivityForResult(i, REQ_CAMERA);
                } else {
                    result.setText("Камера недоступна. Используй галерею.");
                }
            } catch (Exception e) {
                result.setText("Ошибка запуска камеры: " + e.getMessage());
            }
        });

        Button gallery = new Button(this);
        gallery.setText("Выбрать из галереи");
        gallery.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(i, REQ_PICK);
        });

        preview = new ImageView(this);
        result = new TextView(this);
        result.setTypeface(android.graphics.Typeface.MONOSPACE);
        result.setTextSize(16);

        root.addView(camera);
        root.addView(gallery);
        root.addView(preview);
        root.addView(result);
        setContentView(root);

        try {
            classifier = new ObjectClassifier(this);
        } catch (Exception e) {
            result.setText("Ошибка загрузки модели: " + e.getMessage());
        }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null) return;

        Bitmap bmp = null;
        if (req == REQ_PICK) {
            Uri uri = data.getData();
            if (uri != null) {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    bmp = BitmapFactory.decodeStream(in);
                } catch (Exception ignored) {}
            }
        } else if (req == REQ_CAMERA) {
            try {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Object obj = extras.get("data");
                    if (obj instanceof Bitmap) bmp = (Bitmap) obj;
                }
            } catch (Exception ignored) {}
            if (bmp == null) {
                result.setText("Камера не вернула изображение. Используй галерею.");
                return;
            }
        }
        if (bmp == null) return;

        preview.setImageBitmap(bmp);
        final Bitmap finalBmp = bmp;
        new Thread(() -> {
            try {
                List<ObjectClassifier.Result> results = classifier.classify(finalBmp);
                StringBuilder sb = new StringBuilder();
                boolean foundVehicle = false;
                for (ObjectClassifier.Result r : results) {
                    if (!PriceLookup.isVehicle(r.label)) continue;
                    foundVehicle = true;
                    int[] range = PriceLookup.range(r.label);
                    sb.append(String.format(Locale.US,
                        "%s — %.1f%%\n  цена: %,d – %,d ₽\n\n",
                        r.label, r.confidence * 100, range[0], range[1]));
                }
                if (!foundVehicle) {
                    sb.append("На фото не распознана машина.\nПопробуй снять целиком, сбоку или спереди.\n\nТоп классов:\n");
                    for (ObjectClassifier.Result r : results) {
                        sb.append(String.format(Locale.US, "%s — %.1f%%\n",
                            r.label, r.confidence * 100));
                    }
                }
                ui.post(() -> result.setText(sb.toString()));
            } catch (Exception e) {
                ui.post(() -> result.setText("Ошибка классификации: " + e.getMessage()));
            }
        }).start();
    }
}
