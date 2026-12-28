// language: Java, file: app/src/main/java/com/carid/ObjectClassifier.java
package com.carid;

import android.content.Context;
import android.graphics.Bitmap;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class ObjectClassifier {
    private final Interpreter interpreter;
    private final List<String> labels;
    private static final int INPUT_SIZE = 224;

    public ObjectClassifier(Context ctx) throws IOException {
        interpreter = new Interpreter(FileUtil.loadMappedFile(ctx, "model.tflite"));
        labels = FileUtil.loadLabels(ctx, "labels.txt");
    }

    public static class Result {
        public String label;
        public float confidence;
    }

    public List<Result> classify(Bitmap bmp) {
        Bitmap resized = Bitmap.createScaledBitmap(bmp, INPUT_SIZE, INPUT_SIZE, true);

        ByteBuffer input = ByteBuffer.allocateDirect(INPUT_SIZE * INPUT_SIZE * 3);
        input.order(ByteOrder.nativeOrder());

        int[] pixels = new int[INPUT_SIZE * INPUT_SIZE];
        resized.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE);
        for (int p : pixels) {
            input.put((byte) ((p >> 16) & 0xFF));
            input.put((byte) ((p >> 8) & 0xFF));
            input.put((byte) (p & 0xFF));
        }

        // Выход модели — UINT8, размер 1 x labels.size()
        byte[][] output = new byte[1][labels.size()];
        interpreter.run(input, output);

        List<Result> results = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            Result r = new Result();
            r.label = labels.get(i);
            // uint8 -> вероятность: значение / 255.0
            r.confidence = (output[0][i] & 0xFF) / 255.0f;
            results.add(r);
        }
        results.sort((a, b) -> Float.compare(b.confidence, a.confidence));
        return results.subList(0, Math.min(5, results.size()));
    }
}
