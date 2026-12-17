package dev.portal.opensettings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    // Portal Settings (exported=true, sin permiso). OJO: sin acción propia se cierra sola
    // ("SettingsActivity: Handled intent action - finishing Activity").
    static final String PKG = "com.facebook.alohaapps.settings";
    static final String CLS = "com.facebook.aloha.system.settings.SettingsActivity";
    static final String ACT_DEBUG_TAB = "com.facebook.aloha.system.settings.DEBUG_TAB";

    void openSettings() {
        boolean ok = false;
        // 1) pestaña Depurar (interruptor ADB Enabled)
        try {
            Intent i = new Intent(ACT_DEBUG_TAB);
            i.setClassName(PKG, CLS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            ok = true;
        } catch (Throwable t) { ok = false; }
        // 2) fallback: acción estándar de Ajustes que también acepta SettingsActivity
        if (!ok) {
            try {
                Intent i = new Intent("android.settings.SETTINGS");
                i.setClassName(PKG, CLS);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Throwable t2) { /* ignora */ }
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setGravity(Gravity.CENTER);
        int p = (int)(24 * getResources().getDisplayMetrics().density);
        ll.setPadding(p, p, p, p);

        TextView tv = new TextView(this);
        tv.setText("Abrir Ajustes del Portal\n\nPulsa el botón. En Ajustes ve a la pestaña \"Depurar\"\n" +
                "y activa \"ADB Enabled\" (o Ajustes > Sistema > Información >\ntoca 'Número de compilación' 7 veces).");
        tv.setTextSize(16);
        ll.addView(tv);

        Button btn = new Button(this);
        btn.setText("ABRIR AJUSTES");
        btn.setOnClickListener(v -> openSettings());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = p;
        ll.addView(btn, lp);

        setContentView(ll);
        openSettings(); // intenta abrir automáticamente al lanzar
    }
}
