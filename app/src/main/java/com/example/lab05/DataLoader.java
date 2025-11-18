package com.example.lab05;

import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class DataLoader extends AsyncTask<String, Void, String> {

    public interface DataLoadedCallback {
        void onDataLoaded(String json);
    }

    private DataLoadedCallback callback;

    public DataLoader(DataLoadedCallback callback) {
        this.callback = callback;
    }

    @Override
    protected String doInBackground(String... params) {
        String currencyCode = params[0];
        String urlString = "https://www.floatrates.com/daily/" + currencyCode + ".json";

        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            InputStream stream = connection.getInputStream();
            reader = new BufferedReader(new InputStreamReader(stream));

            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;

        } finally {
            try { if (reader != null) reader.close(); } catch (Exception ignored) {}
            try { if (connection != null) connection.disconnect(); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onPostExecute(String json) {
        super.onPostExecute(json);

        if (callback != null) {
            callback.onDataLoaded(json);
        }
    }
}

