package com.example.lab1;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Recieve_data extends AppCompatActivity {

    private TextView texttv;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recieve_data);

        texttv = findViewById(R.id.texttv);
        progressBar = findViewById(R.id.progressBar);

        new FetchDataTask().execute("https://abajifartech.com/mad/insert_data.php");
    }

    private class FetchDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            progressBar.setVisibility(View.VISIBLE);
            texttv.setVisibility(View.GONE);
        }

        @Override
        protected String doInBackground(String... params) {
            String urlString = params[0];
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setDoInput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                String postData = "name=" + URLEncoder.encode("TestUser", "UTF-8") +
                        "&email=" + URLEncoder.encode("testuser@example.com", "UTF-8");

                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(postData.getBytes("UTF-8"));
                outputStream.flush();
                outputStream.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line).append("\n");
                }

                reader.close();
                connection.disconnect();

                return response.toString();

            } catch (Exception e) {
                return "Error posting data: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            progressBar.setVisibility(View.GONE);
            texttv.setVisibility(View.VISIBLE);
            if (result != null) {
                texttv.setText(result);
            } else {
                texttv.setText("Failed to receive data");
            }
        }
    }
}
