package org.openvideotoolkit.demo;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.*;
import org.openvideotoolkit.ExportOptions;
import org.openvideotoolkit.VideoExporter;
import org.openvideotoolkit.VideoProfile;
import androidx.media3.common.util.UnstableApi;
import java.io.*;

@UnstableApi
public final class MainActivity extends Activity {
    private static final int PICK = 10, SAVE = 11;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private VideoExporter exporter;
    private Uri source;
    private File output;
    private boolean copying;
    private TextView status, sourceLabel;
    private Button choose, run, cancel, save, discard;
    private Spinner profile;
    private CheckBox crop, mute;
    private ProgressBar progress;

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            if (!exporter.isRunning()) return;
            int value = exporter.progress();
            progress.setIndeterminate(value < 0);
            if (value >= 0) progress.setProgress(value);
            handler.postDelayed(this, 350);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        exporter = new VideoExporter(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(padding, padding, padding, padding);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Android Video Toolkit"); title.setTextSize(26); root.addView(title);
        sourceLabel = new TextView(this); sourceLabel.setText("Nenhum vídeo selecionado"); root.addView(sourceLabel);
        choose = button(root, "Selecionar vídeo", v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("video/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, PICK);
        });
        profile = new Spinner(this);
        ArrayAdapter<String> profiles = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Vertical econômico • 480 × 854", "Vertical • 720 × 1280",
                        "Vertical • 1080 × 1920", "Horizontal • 1280 × 720", "Horizontal • 1920 × 1080"});
        profiles.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        profile.setAdapter(profiles); profile.setSelection(1); root.addView(profile);
        crop = new CheckBox(this); crop.setText("Preencher tela (cortar bordas)"); root.addView(crop);
        mute = new CheckBox(this); mute.setText("Remover áudio"); root.addView(mute);
        run = button(root, "Exportar MP4", v -> export());
        cancel = button(root, "Cancelar exportação", v -> exporter.cancel());
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); root.addView(progress);
        status = new TextView(this); status.setText("Selecione um vídeo para começar."); root.addView(status);
        save = button(root, "Salvar cópia no aparelho", v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("video/mp4");
            intent.putExtra(Intent.EXTRA_TITLE, "video-toolkit.mp4");
            startActivityForResult(intent, SAVE);
        });
        discard = button(root, "Descartar resultado local", v -> {
            boolean deleted = output != null && (output.delete() || !output.exists());
            if (deleted) {
                output.getParentFile().delete(); output = null;
                status.setText("Resultado descartado.");
            } else status.setText("Não foi possível remover o arquivo.");
            refresh();
        });
        refresh();
    }

    private Button button(LinearLayout root, String title, View.OnClickListener click) {
        Button button = new Button(this); button.setText(title); button.setOnClickListener(click);
        root.addView(button); return button;
    }

    private void refresh() {
        boolean busy = exporter.isRunning() || copying;
        choose.setEnabled(!busy); profile.setEnabled(!busy); crop.setEnabled(!busy); mute.setEnabled(!busy);
        run.setEnabled(source != null && output == null && !busy);
        cancel.setEnabled(exporter.isRunning()); save.setEnabled(output != null && !busy);
        discard.setEnabled(output != null && !busy);
    }

    private void export() {
        ExportOptions options = ExportOptions.builder(VideoProfile.values()[profile.getSelectedItemPosition()])
                .layout(crop.isChecked() ? ExportOptions.Layout.CROP : ExportOptions.Layout.FIT)
                .mute(mute.isChecked()).build();
        progress.setProgress(0); progress.setIndeterminate(true); status.setText("Processando vídeo…");
        try {
            exporter.start(source, options, new VideoExporter.Listener() {
                @Override public void onSuccess(File file) {
                    output = file; finished("Concluído • " + file.length() + " bytes", true);
                }
                @Override public void onError(Exception error) {
                    finished("Falha na exportação: " + error.getMessage(), false);
                }
                @Override public void onCancelled() { finished("Exportação cancelada.", false); }
            });
            if (exporter.isRunning()) handler.post(poll);
        } catch (RuntimeException error) { finished("Não foi possível iniciar: " + error.getMessage(), false); }
        refresh();
    }
    private void finished(String message, boolean success) {
        handler.removeCallbacks(poll);
        progress.setIndeterminate(false); progress.setProgress(success ? 100 : 0);
        status.setText(message); refresh();
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        if (request == PICK) {
            source = data.getData(); sourceLabel.setText("Vídeo selecionado"); refresh();
        } else if (request == SAVE && output != null && !copying) {
            File file = output; Uri destination = data.getData();
            copying = true; status.setText("Salvando…"); refresh();
            new Thread(() -> {
                String message;
                try (InputStream in = new FileInputStream(file);
                     OutputStream out = getContentResolver().openOutputStream(destination, "wt")) {
                    if (out == null) throw new IOException("Destino indisponível");
                    byte[] buffer = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                    out.flush();
                    message = "Cópia salva. Você pode descartar o arquivo local.";
                } catch (IOException | SecurityException error) {
                    message = "Falha ao salvar: " + error.getMessage() + ". O destino pode estar incompleto.";
                }
                String finalMessage = message;
                runOnUiThread(() -> {
                    copying = false;
                    if (!isDestroyed()) { status.setText(finalMessage); refresh(); }
                });
            }, "video-save").start();
        }
    }
    @Override protected void onDestroy() {
        handler.removeCallbacks(poll);
        exporter.cancel();
        super.onDestroy();
    }
}
