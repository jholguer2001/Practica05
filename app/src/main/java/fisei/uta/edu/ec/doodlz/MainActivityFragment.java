package fisei.uta.edu.ec.doodlz;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MainActivityFragment extends Fragment {

    private DoodleView doodleView;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);
        doodleView = view.findViewById(R.id.doodleView);
        return view;
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.main_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_color) {
            showColorDialog();
            return true;
        } else if (id == R.id.action_line_width) {
            showWidthDialog();
            return true;
        } else if (id == R.id.action_clear) {
            doodleView.clear();
            return true;
        } else if (id == R.id.action_save) {
            doodleView.saveImage();
            return true;
        } else if (id == R.id.action_print) {
            doodleView.printImage();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showColorDialog() {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        // 🔥 Obtener el color actual guardado
        int currentColor = doodleView.getCurrentColor();
        int currentRed = Color.red(currentColor);
        int currentGreen = Color.green(currentColor);
        int currentBlue = Color.blue(currentColor);

        TextView titleRed = new TextView(getContext());
        titleRed.setText(R.string.red);
        SeekBar seekBarRed = new SeekBar(getContext());
        seekBarRed.setMax(255);
        seekBarRed.setProgress(currentRed); // 🔥 Mostrar valor guardado

        TextView titleGreen = new TextView(getContext());
        titleGreen.setText(R.string.green);
        SeekBar seekBarGreen = new SeekBar(getContext());
        seekBarGreen.setMax(255);
        seekBarGreen.setProgress(currentGreen); // 🔥 Mostrar valor guardado

        TextView titleBlue = new TextView(getContext());
        titleBlue.setText(R.string.blue);
        SeekBar seekBarBlue = new SeekBar(getContext());
        seekBarBlue.setMax(255);
        seekBarBlue.setProgress(currentBlue); // 🔥 Mostrar valor guardado

        View colorPreview = new View(getContext());
        colorPreview.setLayoutParams(new LinearLayout.LayoutParams(200, 100));
        colorPreview.setBackgroundColor(currentColor); // 🔥 Mostrar color actual

        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int r = seekBarRed.getProgress();
                int g = seekBarGreen.getProgress();
                int b = seekBarBlue.getProgress();
                colorPreview.setBackgroundColor(Color.rgb(r, g, b));
            }

            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekBarRed.setOnSeekBarChangeListener(listener);
        seekBarGreen.setOnSeekBarChangeListener(listener);
        seekBarBlue.setOnSeekBarChangeListener(listener);

        layout.addView(titleRed);
        layout.addView(seekBarRed);
        layout.addView(titleGreen);
        layout.addView(seekBarGreen);
        layout.addView(titleBlue);
        layout.addView(seekBarBlue);
        layout.addView(colorPreview);

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.select_color)
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    int color = Color.rgb(seekBarRed.getProgress(), seekBarGreen.getProgress(), seekBarBlue.getProgress());
                    doodleView.setDrawingColor(color);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showWidthDialog() {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        // 🔥 Obtener el grosor actual guardado
        int currentWidth = doodleView.getCurrentLineWidth();

        TextView title = new TextView(getContext());
        title.setText(R.string.line_width);
        SeekBar seekBar = new SeekBar(getContext());
        seekBar.setMax(50);
        seekBar.setProgress(currentWidth); // 🔥 Mostrar valor guardado

        TextView value = new TextView(getContext());
        value.setText(String.valueOf(currentWidth)); // 🔥 Mostrar valor guardado

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                int w = Math.max(1, p);
                value.setText(String.valueOf(w));
                s.setProgress(w);
            }

            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        layout.addView(title);
        layout.addView(seekBar);
        layout.addView(value);

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.brush_width)
                .setView(layout)
                .setPositiveButton("OK", (dialog, which) -> {
                    int width = Math.max(1, seekBar.getProgress());
                    doodleView.setLineWidth(width);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}



