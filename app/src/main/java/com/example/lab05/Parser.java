package com.example.lab05;

import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Iterator;

public class Parser {

    public static class CurrencyRate {
        public String code;
        public double rate;

        public CurrencyRate(String code, double rate) {
            this.code = code;
            this.rate = rate;
        }

        @Override
        public String toString() {
            return code + " – " + rate;
        }
    }

    public static ArrayList<CurrencyRate> parse(String json) {
        ArrayList<CurrencyRate> list = new ArrayList<>();

        try {
            JSONObject object = new JSONObject(json);
            Iterator<String> keys = object.keys();

            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject entry = object.getJSONObject(key);

                String code = entry.getString("code");
                double rate = entry.getDouble("rate");

                list.add(new CurrencyRate(code, rate));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}

