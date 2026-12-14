package fr.day2day.journal;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.MimeTypeMap;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int REQ_MIC = 1, REQ_EXPORT = 2, REQ_IMPORT = 3, REQ_AUDIO = 4, REQ_AUDIO_EXPORT = 5;
    private static final long MAX_IMPORT = 100L * 1024 * 1024;
    private static final String[][] TEXTS = {
        // key, French, English, Spanish
        {"micFail", "Impossible de démarrer le micro", "Could not start the microphone", "No se pudo iniciar el micrófono"},
        {"micDenied", "Micro refusé : activez-le dans les réglages de l'application", "Microphone denied: allow it in the app settings", "Micrófono denegado: actívalo en los ajustes de la app"},
        {"exported", "Sauvegarde exportée", "Backup exported", "Copia exportada"},
        {"fileFail", "Échec de l'opération sur le fichier", "The file operation failed", "Falló la operación con el archivo"},
        {"importFail", "Import impossible (100 Mo maximum)", "Import failed (100 MB maximum)", "No se pudo importar (máx. 100 MB)"},
        {"audioExported", "Audio exporté", "Audio exported", "Audio exportado"},
        {"audioExportFail", "Échec de l'export audio", "Audio export failed", "Falló la exportación del audio"},
        {"audioMissing", "Fichier audio introuvable", "Audio file not found", "Archivo de audio no encontrado"},
        {"playFail", "Lecture impossible", "Playback failed", "No se puede reproducir"},
        {"saveFail", "Échec de la sauvegarde", "Saving failed", "No se pudo guardar"}
    };
    private volatile int lang = 1;
    private String tr(String key) {
        for (String[] r : TEXTS) if (r[0].equals(key)) return r[1 + lang];
        return key;
    }
    private WebView web;
    private MediaRecorder rec;
    private volatile MediaPlayer player;
    private String recName, playerName, pickFor, exportName;
    private final ExecutorService disk = Executors.newSingleThreadExecutor();
    private final Object saveLock = new Object();
    private String pendingSave;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // No screenshots and no preview in the recent-apps list.
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setBlockNetworkLoads(true);
        web.setBackgroundColor(0xff111418);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return true; }
        });
        web.addJavascriptInterface(new Bridge(), "Native");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private void js(final String code) {
        runOnUiThread(new Runnable() { public void run() { web.evaluateJavascript(code, null); } });
    }
    private void toast(final String msg) {
        runOnUiThread(new Runnable() { public void run() { Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show(); } });
    }
    private File audio(String name) {
        if (name == null || !name.matches("[a-z0-9_]+\\.[a-z0-9]{2,5}")) return null;
        return new File(getFilesDir(), name);
    }
    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        for (int n; (n = in.read(b)) > 0; ) {
            out.write(b, 0, n);
            if (out.size() > 5000000) throw new IOException("too large");
        }
        in.close();
        return out.toString("UTF-8");
    }
    private static void copy(InputStream in, OutputStream out, long limit) throws IOException {
        byte[] b = new byte[65536];
        long total = 0;
        for (int n; (n = in.read(b)) > 0; ) {
            total += n;
            if (total > limit) throw new IOException("too large");
            out.write(b, 0, n);
        }
    }

    private void writeData() {
        String json;
        synchronized (saveLock) { json = pendingSave; pendingSave = null; }
        if (json == null) return;
        try {
            File tmp = new File(getFilesDir(), "data.tmp");
            FileOutputStream out = new FileOutputStream(tmp);
            out.write(json.getBytes("UTF-8"));
            out.getFD().sync();
            out.close();
            if (!tmp.renameTo(new File(getFilesDir(), "data.json"))) throw new IOException("rename");
        } catch (IOException e) { toast(tr("saveFail")); }
    }

    private void startRecording() {
        stopPlayback();
        recName = "debrief_" + System.currentTimeMillis() + ".m4a";
        try {
            rec = new MediaRecorder();
            rec.setAudioSource(MediaRecorder.AudioSource.MIC);
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            rec.setAudioSamplingRate(44100);
            rec.setAudioEncodingBitRate(64000);
            rec.setOutputFile(audio(recName).getAbsolutePath());
            rec.prepare();
            rec.start();
            js("recStarted()");
        } catch (Exception e) {
            if (rec != null) { rec.release(); rec = null; }
            audio(recName).delete();
            toast(tr("micFail"));
        }
    }
    private void finishRecording() {
        if (rec == null) return;
        boolean ok = true;
        try { rec.stop(); } catch (RuntimeException e) { ok = false; }
        rec.release();
        rec = null;
        if (!ok) audio(recName).delete();
        js("recStopped(" + (ok ? "'" + recName + "'" : "null") + ")");
    }
    private void stopPlayback() {
        if (player != null) { player.release(); player = null; playerName = null; js("playStopped()"); }
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] res) {
        if (code != REQ_MIC) return;
        if (res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) startRecording();
        else toast(tr("micDenied"));
    }
    @Override protected void onPause() { super.onPause(); web.evaluateJavascript("flushNotes()", null); }
    @Override protected void onStop() { super.onStop(); finishRecording(); stopPlayback(); }

    @Override public void onBackPressed() {
        web.evaluateJavascript("goBack()", new android.webkit.ValueCallback<String>() {
            public void onReceiveValue(String handled) { if (!"true".equals(handled)) finish(); }
        });
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (code == REQ_AUDIO) { copyAudio(uri, pickFor); return; }
        if (code == REQ_AUDIO_EXPORT) { exportAudioTo(uri, exportName); return; }
        try {
            if (code == REQ_EXPORT) {
                OutputStream out = getContentResolver().openOutputStream(uri);
                out.write(new Bridge().load().getBytes("UTF-8"));
                out.close();
                toast(tr("exported"));
            } else if (code == REQ_IMPORT) {
                String text = read(getContentResolver().openInputStream(uri));
                js("importData(" + org.json.JSONObject.quote(text) + ")");
            }
        } catch (Exception e) { toast(tr("fileFail")); }
    }

    // Keep the original file extension so the file can be exported back as-is.
    private String extensionOf(Uri uri) {
        try (Cursor c = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                int dot = n == null ? -1 : n.lastIndexOf('.');
                if (dot >= 0) {
                    String e = n.substring(dot + 1).toLowerCase();
                    if (e.matches("[a-z0-9]{2,5}")) return e;
                }
            }
        } catch (Exception e) { }
        return "audio";
    }
    private void copyAudio(final Uri uri, final String id) {
        if (id == null) return;
        final String name = "debrief_" + System.currentTimeMillis() + "." + extensionOf(uri);
        js("audioCopying()");
        new Thread(new Runnable() { public void run() {
            File target = audio(name);
            boolean ok = true;
            try (InputStream in = getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(target)) {
                copy(in, out, MAX_IMPORT);
            } catch (Exception e) {
                ok = false;
                target.delete();
                toast(tr("importFail"));
            }
            js("audioPicked('" + id + "'," + (ok ? "'" + name + "'" : "null") + ")");
        }}).start();
    }
    private void exportAudioTo(final Uri uri, String name) {
        final File f = audio(name);
        if (f == null || !f.exists()) return;
        new Thread(new Runnable() { public void run() {
            try (InputStream in = new FileInputStream(f);
                 OutputStream out = getContentResolver().openOutputStream(uri)) {
                copy(in, out, Long.MAX_VALUE);
                toast(tr("audioExported"));
            } catch (Exception e) { toast(tr("audioExportFail")); }
        }}).start();
    }

    class Bridge {
        @JavascriptInterface public void setLang(String l) {
            lang = "fr".equals(l) ? 0 : "es".equals(l) ? 2 : 1;
        }
        @JavascriptInterface public String load() {
            synchronized (saveLock) { if (pendingSave != null) return pendingSave; }
            try { return read(new FileInputStream(new File(getFilesDir(), "data.json"))); }
            catch (IOException e) { return "[]"; }
        }
        // Returns at once; the newest content is written in the background (older pending writes are skipped).
        @JavascriptInterface public boolean save(String json) {
            synchronized (saveLock) { pendingSave = json; }
            disk.execute(new Runnable() { public void run() { writeData(); } });
            return true;
        }
        @JavascriptInterface public void record() {
            runOnUiThread(new Runnable() { public void run() {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
                else if (rec == null) startRecording();
            }});
        }
        @JavascriptInterface public void stopRecord() {
            runOnUiThread(new Runnable() { public void run() { finishRecording(); } });
        }
        @JavascriptInterface public void play(final String name, final int pos) {
            runOnUiThread(new Runnable() { public void run() {
                File f = audio(name);
                if (f == null || !f.exists()) { toast(tr("audioMissing")); return; }
                try {
                    if (player == null || !name.equals(playerName)) {
                        stopPlayback();
                        final MediaPlayer m = new MediaPlayer();
                        m.setDataSource(f.getAbsolutePath());
                        m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            public void onCompletion(MediaPlayer mp) {
                                if (player == mp) { mp.release(); player = null; playerName = null; }
                                js("playEnded()");
                            }
                        });
                        m.prepare();
                        player = m;
                        playerName = name;
                    }
                    player.seekTo(Math.max(0, pos));
                    player.start();
                    js("playStarted()");
                } catch (Exception e) { stopPlayback(); toast(tr("playFail")); }
            }});
        }
        @JavascriptInterface public void pause() {
            runOnUiThread(new Runnable() { public void run() {
                if (player != null && player.isPlaying()) { player.pause(); js("playStopped()"); }
            }});
        }
        @JavascriptInterface public void seek(final int ms) {
            runOnUiThread(new Runnable() { public void run() { if (player != null) player.seekTo(Math.max(0, ms)); } });
        }
        @JavascriptInterface public int position() {
            MediaPlayer p = player;
            if (p == null) return -1;
            try { return p.getCurrentPosition(); } catch (Exception e) { return -1; }
        }
        @JavascriptInterface public int duration(String name) {
            File f = audio(name);
            if (f == null || !f.exists()) return 0;
            MediaMetadataRetriever r = new MediaMetadataRetriever();
            try {
                r.setDataSource(f.getAbsolutePath());
                String d = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                return d == null ? 0 : Integer.parseInt(d);
            } catch (Exception e) { return 0; }
            finally { try { r.release(); } catch (Exception e) { } }
        }
        @JavascriptInterface public void stopPlay() {
            runOnUiThread(new Runnable() { public void run() { stopPlayback(); } });
        }
        @JavascriptInterface public void deleteAudio(String name) {
            File f = audio(name);
            if (f != null) f.delete();
        }
        @JavascriptInterface public void exportData() {
            runOnUiThread(new Runnable() { public void run() {
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("application/json");
                i.putExtra(Intent.EXTRA_TITLE, "day2day-sauvegarde.json");
                startActivityForResult(i, REQ_EXPORT);
            }});
        }
        @JavascriptInterface public void pickImport() {
            runOnUiThread(new Runnable() { public void run() {
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                startActivityForResult(i, REQ_IMPORT);
            }});
        }
        @JavascriptInterface public void pickAudio(final String id) {
            if (id == null || !id.matches("[a-z0-9]+")) return;
            runOnUiThread(new Runnable() { public void run() {
                pickFor = id;
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("audio/*");
                startActivityForResult(i, REQ_AUDIO);
            }});
        }
        @JavascriptInterface public void exportAudio(final String name, String title) {
            File f = audio(name);
            if (f == null || !f.exists()) return;
            String ext = name.substring(name.lastIndexOf('.') + 1);
            String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            String t = title == null ? "" : title.replaceAll("[^A-Za-z0-9_-]", "");
            final String fileName = (t.isEmpty() ? "debrief" : t) + "." + ext;
            final String type = mime == null ? "application/octet-stream" : mime;
            runOnUiThread(new Runnable() { public void run() {
                exportName = name;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(type);
                i.putExtra(Intent.EXTRA_TITLE, fileName);
                startActivityForResult(i, REQ_AUDIO_EXPORT);
            }});
        }
    }
}
