package fisei.uta.edu.ec.doodlz;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.provider.MediaStore;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.print.PrintHelper;

import java.util.HashMap;
import java.util.Map;

public class DoodleView extends View {

    private Bitmap bitmap;
    private Canvas canvas;
    private final Paint bitmapPaint;
    private final Paint paintLine;
    private int currentColor = Color.BLACK;
    private int currentLineWidth = 5;
    private final Map<Integer, Path> pathMap = new HashMap<>();
    private final Map<Integer, PointF> previousPointMap = new HashMap<>();

    // 🔥 Clave para SharedPreferences
    private static final String PREFS_NAME = "DoodlePreferences";
    private static final String KEY_COLOR = "drawing_color";
    private static final String KEY_WIDTH = "line_width";

    public DoodleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        bitmapPaint = new Paint(Paint.DITHER_FLAG);

        // 🔥 CARGAR las preferencias guardadas
        loadPreferences();

        paintLine = new Paint();
        paintLine.setAntiAlias(true);
        paintLine.setColor(currentColor);
        paintLine.setStyle(Paint.Style.STROKE);
        paintLine.setStrokeJoin(Paint.Join.ROUND);
        paintLine.setStrokeCap(Paint.Cap.ROUND);
        paintLine.setStrokeWidth(currentLineWidth);
    }

    // 🔥 CARGAR configuraciones guardadas
    private void loadPreferences() {
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        currentColor = prefs.getInt(KEY_COLOR, Color.BLACK); // Color por defecto: negro
        currentLineWidth = prefs.getInt(KEY_WIDTH, 5); // Grosor por defecto: 5
    }

    // 🔥 GUARDAR configuraciones
    private void savePreferences() {
        SharedPreferences prefs = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_COLOR, currentColor);
        editor.putInt(KEY_WIDTH, currentLineWidth);
        editor.apply();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        canvas = new Canvas(bitmap);
        canvas.drawColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawBitmap(bitmap, 0, 0, bitmapPaint);
        for (Integer key : pathMap.keySet()) {
            Path path = pathMap.get(key);
            if (path != null) {
                canvas.drawPath(path, paintLine);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int pointerIndex = event.getActionIndex();

        int pointerId = event.getPointerId(pointerIndex);
        float x = event.getX(pointerIndex);
        float y = event.getY(pointerIndex);

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                touchStarted(x, y, pointerId);
                break;
            case MotionEvent.ACTION_MOVE:
                touchMoved(event);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                touchEnded(pointerId);
                break;
        }

        invalidate();
        return true;
    }

    private void touchStarted(float x, float y, int lineID) {
        Path path;
        PointF point;

        if (pathMap.containsKey(lineID)) {
            path = pathMap.get(lineID);
            if (path != null) {
                path.reset();
            }
            point = previousPointMap.get(lineID);
        } else {
            path = new Path();
            pathMap.put(lineID, path);

            point = new PointF();
            previousPointMap.put(lineID, point);
        }

        if (path != null) {
            path.moveTo(x, y);
        }
        if (point != null) {
            point.x = x;
            point.y = y;
        }
    }

    private void touchMoved(MotionEvent event) {
        for (int i = 0; i < event.getPointerCount(); i++) {
            int pointerId = event.getPointerId(i);

            float newX = event.getX(i);
            float newY = event.getY(i);

            Path path = pathMap.get(pointerId);
            PointF point = previousPointMap.get(pointerId);

            if (path != null && point != null) {
                float deltaX = Math.abs(newX - point.x);
                float deltaY = Math.abs(newY - point.y);

                if (deltaX >= 5 || deltaY >= 5) {
                    path.quadTo(point.x, point.y,
                            (newX + point.x) / 2,
                            (newY + point.y) / 2);

                    point.x = newX;
                    point.y = newY;
                }
            }
        }
    }

    private void touchEnded(int lineID) {
        Path path = pathMap.get(lineID);

        if (path != null) {
            canvas.drawPath(path, paintLine);
            path.reset();
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    public void clear() {
        pathMap.clear();
        previousPointMap.clear();
        bitmap.eraseColor(Color.WHITE);
        invalidate();
    }

    // 🔥 MODIFICADO: Ahora GUARDA el color
    public void setDrawingColor(int color) {
        currentColor = color;
        paintLine.setColor(currentColor);
        savePreferences(); // 🔥 Guardar
    }

    // 🔥 MODIFICADO: Ahora GUARDA el grosor
    public void setLineWidth(int width) {
        currentLineWidth = width;
        paintLine.setStrokeWidth(currentLineWidth);
        savePreferences(); // 🔥 Guardar
    }

    // 🔥 NUEVO: Obtener el color actual (para mostrar en el diálogo)
    public int getCurrentColor() {
        return currentColor;
    }

    // 🔥 NUEVO: Obtener el grosor actual (para mostrar en el diálogo)
    public int getCurrentLineWidth() {
        return currentLineWidth;
    }

    public void saveImage() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "Doodle_" + System.currentTimeMillis() + ".png");
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Doodlz");

                android.net.Uri uri = getContext().getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

                if (uri != null) {
                    java.io.OutputStream outputStream = getContext().getContentResolver().openOutputStream(uri);
                    if (outputStream != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                        outputStream.close();
                        Toast.makeText(getContext(), "¡Imagen guardada en Galería!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Error al abrir stream de salida.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Error al crear URI.", Toast.LENGTH_SHORT).show();
                }
            } else {
                String savedImageURL = MediaStore.Images.Media.insertImage(
                        getContext().getContentResolver(),
                        bitmap,
                        "Doodle_" + System.currentTimeMillis(),
                        "Drawing from Doodlz"
                );

                if (savedImageURL != null) {
                    Toast.makeText(getContext(), "¡Imagen guardada!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Error al guardar la imagen.", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void printImage() {
        PrintHelper printHelper = new PrintHelper(getContext());
        printHelper.setScaleMode(PrintHelper.SCALE_MODE_FIT);
        printHelper.printBitmap("Doodlz Image", bitmap);
    }
}
