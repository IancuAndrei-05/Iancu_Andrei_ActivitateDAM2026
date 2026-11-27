package com.example.laborator8;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VremeActivity extends AppCompatActivity {

    private static final String TAG = "VremeActivity";

    private static final String API_KEY = "zpka_483e6b1b245849f7a7f24412a23129e0_ec0b6534";

    private static final String URL_CAUTARE_ORAS =
            "https://dataservice.accuweather.com/locations/v1/cities/search";
    private static final String URL_PROGNOZA =
            "https://dataservice.accuweather.com/forecasts/v1/daily/";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private EditText etOras;
    private Spinner spinnerZile;
    private Button btnCauta;
    private TextView tvRezultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Insets.aplica(this);
        setContentView(R.layout.activity_vreme);
        Insets.padding(this);

        etOras = findViewById(R.id.etOras);
        spinnerZile = findViewById(R.id.spinnerZile);
        btnCauta = findViewById(R.id.btnCautaVreme);
        tvRezultat = findViewById(R.id.tvRezultatVreme);

        ArrayAdapter<CharSequence> adapterZile = ArrayAdapter.createFromResource(
                this, R.array.optiuni_zile, android.R.layout.simple_spinner_item);
        adapterZile.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerZile.setAdapter(adapterZile);

        btnCauta.setOnClickListener(v -> {
            String oras = etOras.getText().toString().trim();
            if (oras.isEmpty()) {
                etOras.setError(getString(R.string.eroare_oras));
                return;
            }
            String metoda = spinnerZile.getSelectedItemPosition() == 0 ? "1day" : "5day";
            cautaVremea(oras, metoda);
        });
    }

    private void cautaVremea(String oras, String metoda) {
        btnCauta.setEnabled(false);
        tvRezultat.setText(R.string.se_incarca);

        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String linkOras = URL_CAUTARE_ORAS + "?apikey=" + API_KEY
                            + "&q=" + URLEncoder.encode(oras, "UTF-8");
                    String raspunsOras = descarca(linkOras);

                    JSONArray vector = new JSONArray(raspunsOras);
                    if (vector.length() == 0) {
                        afiseaza(getString(R.string.oras_negasit, oras), null);
                        return;
                    }
                    JSONObject obiect = vector.getJSONObject(0);
                    String cheieOras = obiect.getString("Key");
                    String numeOras = obiect.getString("LocalizedName");
                    Log.i(TAG, "Cheie oras " + numeOras + ": " + cheieOras);

                    String linkPrognoza = URL_PROGNOZA + metoda + "/" + cheieOras
                            + "?apikey=" + API_KEY + "&metric=true";
                    String raspunsPrognoza = descarca(linkPrognoza);

                    JSONObject radacina = new JSONObject(raspunsPrognoza);
                    JSONArray zile = radacina.getJSONArray("DailyForecasts");

                    StringBuilder text = new StringBuilder();
                    text.append("Oras: ").append(numeOras).append('\n');
                    text.append("Cheie oras: ").append(cheieOras).append("\n\n");
                    for (int i = 0; i < zile.length(); i++) {
                        JSONObject zi = zile.getJSONObject(i);
                        String data = zi.getString("Date").substring(0, 10);
                        JSONObject temperatura = zi.getJSONObject("Temperature");
                        JSONObject minim = temperatura.getJSONObject("Minimum");
                        JSONObject maxim = temperatura.getJSONObject("Maximum");

                        text.append(data).append(": ")
                                .append("min ").append(minim.getDouble("Value"))
                                .append(minim.getString("Unit"))
                                .append(" / max ").append(maxim.getDouble("Value"))
                                .append(maxim.getString("Unit"))
                                .append('\n');
                    }

                    afiseaza(text.toString(), "Cheie oras: " + cheieOras);
                } catch (Exception e) {
                    Log.e(TAG, "Eroare la apelul API", e);
                    afiseaza(getString(R.string.eroare_api, e.getMessage()), null);
                }
            }
        });
    }

    private String descarca(String link) throws Exception {
        URL url = new URL(link);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        try {
            int cod = conn.getResponseCode();
            if (cod != HttpURLConnection.HTTP_OK) {
                throw new Exception("HTTP " + cod);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder builder = new StringBuilder("");
            String linie;
            while ((linie = reader.readLine()) != null) {
                builder.append(linie);
            }
            reader.close();
            return builder.toString();
        } finally {
            conn.disconnect();
        }
    }

    private void afiseaza(String text, String mesajToast) {
        handler.post(() -> {
            if (isDestroyed()) return;
            tvRezultat.setText(text);
            btnCauta.setEnabled(true);
            if (mesajToast != null) {
                Toast.makeText(this, mesajToast, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
