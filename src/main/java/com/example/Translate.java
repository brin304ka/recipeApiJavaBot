package com.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import org.json.JSONObject;

public class Translate {

    private static int MAX_CHUNK_SIZE = 300;

    public static String translateLongText(String text, String langFrom, String langTo) throws Exception {
        StringBuilder result = new StringBuilder();

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + MAX_CHUNK_SIZE, text.length());
            String chunk = text.substring(start, end);

            String translatedChunk = translate(chunk, langFrom, langTo);
            result.append(translatedChunk);
            result.append(" "); // добавляем пробел между частями

            start = end;
        }

        return result.toString().trim();
    }

    public static String translate(String text, String langFrom, String langTo) throws Exception {
        // Формируем URL запроса
        String urlStr = "https://api.mymemory.translated.net/get"
                + "?q=" + URLEncoder.encode(text, "UTF-8")
                + "&langpair=" + URLEncoder.encode(langFrom + "|" + langTo, "UTF-8");

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        int responseCode = conn.getResponseCode();

        if (responseCode != 200) {
            throw new RuntimeException("Ошибка при запросе: HTTP " + responseCode);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder responseStrBuilder = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null) {
            responseStrBuilder.append(line);
        }
        in.close();

        String response = responseStrBuilder.toString();

        // Парсим JSON с помощью org.json
        JSONObject jsonObject = new JSONObject(response);

        // Получаем перевод из JSON
        String translatedText = jsonObject
                .getJSONObject("responseData")
                .getString("translatedText");

        return translatedText;
    }
}
