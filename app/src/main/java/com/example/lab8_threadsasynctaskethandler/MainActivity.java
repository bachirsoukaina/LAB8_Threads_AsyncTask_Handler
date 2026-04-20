package com.example.lab8_threadsasynctaskethandler;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView tvMessage;
    private ProgressBar barreProgression;
    private ImageView imageAffichee;
    private Handler handlerUI;

    private static final String URL_IMAGE =
            "https://picsum.photos/id/1015/400/400";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvMessage        = findViewById(R.id.tvMessage);
        barreProgression = findViewById(R.id.barreProgression);
        imageAffichee    = findViewById(R.id.imageAffichee);

        Button btnDemarrerFil  = findViewById(R.id.btnDemarrerFil);
        Button btnTacheAsync   = findViewById(R.id.btnTacheAsync);
        Button btnNotification = findViewById(R.id.btnNotification);

        handlerUI = new Handler(Looper.getMainLooper());

        btnNotification.setOnClickListener(v ->
                Toast.makeText(this, "Interface reactive !", Toast.LENGTH_SHORT).show()
        );

        btnDemarrerFil.setOnClickListener(v -> demarrerChargementFil());

        btnTacheAsync.setOnClickListener(v ->
                new TacheCalculLourde(barreProgression, tvMessage).execute()
        );
    }

    private void demarrerChargementFil() {

        barreProgression.setVisibility(View.VISIBLE);
        barreProgression.setProgress(0);
        tvMessage.setText("Telechargement image en cours...");

        new Thread(() -> {

            Bitmap imageBitmap = null;

            try {
                URL url = new URL(URL_IMAGE);
                HttpURLConnection connexion = (HttpURLConnection) url.openConnection();
                connexion.setDoInput(true);
                connexion.connect();
                InputStream flux = connexion.getInputStream();
                imageBitmap = BitmapFactory.decodeStream(flux);
            } catch (Exception e) {
                Log.e("LAB8", "Erreur telechargement image", e);
            }

            final Bitmap imageFinale = imageBitmap;

            handlerUI.post(() -> {
                if (imageFinale != null) {
                    imageAffichee.setImageBitmap(imageFinale);
                    tvMessage.setText("Image telechargee avec succes !");
                } else {
                    tvMessage.setText("Erreur : image non chargee");
                }
                barreProgression.setVisibility(View.INVISIBLE);
            });

        }).start();
    }

    private static class TacheCalculLourde extends AsyncTask<Void, Integer, Long> {

        private final ProgressBar barre;
        private final TextView message;

        TacheCalculLourde(ProgressBar barre, TextView message) {
            this.barre   = barre;
            this.message = message;
        }

        @Override
        protected void onPreExecute() {
            barre.setVisibility(View.VISIBLE);
            barre.setProgress(0);
            message.setText("Calcul en cours...");
        }

        @Override
        protected Long doInBackground(Void... voids) {
            long total = 0;
            for (int etape = 1; etape <= 100; etape++) {
                for (int j = 0; j < 150000; j++) {
                    total += (etape + j) % 11;
                }
                publishProgress(etape);
            }
            return total;
        }

        @Override
        protected void onProgressUpdate(Integer... valeurs) {
            barre.setProgress(valeurs[0]);
        }

        @Override
        protected void onPostExecute(Long resultat) {
            barre.setVisibility(View.INVISIBLE);
            message.setText("Calcul termine ! Total = " + resultat);
        }
    }
}