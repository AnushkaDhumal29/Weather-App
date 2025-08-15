package com.v2v.weather;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

public class SecondActivity extends AppCompatActivity {

    EditText cityET;
    ImageView menuButton;
    LinearLayout cityContainer;
    String selectedUnit = "metric";

    ActivityResultLauncher<Intent> cityLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.second_activity);

        menuButton = findViewById(R.id.menuButton);
        cityET = findViewById(R.id.city);
        cityContainer = findViewById(R.id.cityContainer);

        menuButton.setOnClickListener(this::showPopupMenu);

        cityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        String city = data.getStringExtra("city");
                        String temp = data.getStringExtra("temp");
                        String desc = data.getStringExtra("desc");
                        String descText = data.getStringExtra("descText");
                        String high = data.getStringExtra("high");
                        String low = data.getStringExtra("low");

                        saveSearchedCity(city);
                        showWeatherCard(city, temp, desc, descText, high, low);
                    }
                }
        );

        cityET.setOnEditorActionListener((v, actionId, event) -> {
            String city = cityET.getText().toString().trim();
            if (!city.isEmpty()) {
                fetchWeather(city);
            } else {
                Toast.makeText(this, "Enter a city", Toast.LENGTH_SHORT).show();
            }
            return true;
        });

        for (String savedCity : getSearchedCities()) {
            fetchWeather(savedCity);
        }
    }

    private void showPopupMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.weather_menu, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(this::handleMenuClick);
        popupMenu.show();
    }

    private boolean handleMenuClick(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.editlist) {
            cityET.setText("");
            getSharedPreferences("WeatherPrefs", MODE_PRIVATE).edit().remove("cities").apply();
            cityContainer.removeAllViews();
            Toast.makeText(this, "List cleared", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.notification) {
            List<String> cities = getSearchedCities();
            Toast.makeText(this, "Saved: " + cities, Toast.LENGTH_LONG).show();
            return true;
        } else if (id == R.id.celsius) {
            selectedUnit = "metric";
            Toast.makeText(this, "Celsius selected", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.fahrenheit) {
            selectedUnit = "imperial";
            Toast.makeText(this, "Fahrenheit selected", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    private void fetchWeather(String cityName) {
        new Thread(() -> {
            try {
                String apiKey = "7df04f2872716e632153fd2e90af529e";
                String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + cityName +
                        "&appid=" + apiKey + "&units=" + selectedUnit;

                URL url = new URL(urlString);
                HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                int responseCode = con.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                    StringBuilder result = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) result.append(line);
                    reader.close();

                    JSONObject json = new JSONObject(result.toString());
                    JSONObject main = json.getJSONObject("main");
                    JSONArray weatherArray = json.getJSONArray("weather");

                    String temp = String.format("%.1f", main.getDouble("temp"));
                    String high = String.format("%.1f", main.getDouble("temp_max"));
                    String low = String.format("%.1f", main.getDouble("temp_min"));
                    String condition = weatherArray.getJSONObject(0).getString("main");
                    String description = weatherArray.getJSONObject(0).getString("description");
                    String city = json.getString("name");

                    Intent intent = new Intent(SecondActivity.this, SearchActivity.class);
                    intent.putExtra("city", city);
                    intent.putExtra("temp", temp);
                    intent.putExtra("desc", condition);
                    intent.putExtra("descText", description);
                    intent.putExtra("high", high);
                    intent.putExtra("low", low);

                    cityLauncher.launch(intent);

                } else {
                    runOnUiThread(() -> Toast.makeText(this, "City not found", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error fetching weather", Toast.LENGTH_SHORT).show());
                e.printStackTrace();
            }
        }).start();
    }

    private void showWeatherCard(String city, String temp, String condition, String description, String high, String low) {
        String time = new SimpleDateFormat("h:mm a").format(new Date());

        View card = getLayoutInflater().inflate(R.layout.city_card, cityContainer, false);

        ((TextView) card.findViewById(R.id.cityTV)).setText(city);
        ((TextView) card.findViewById(R.id.timeTV)).setText(time);
        ((TextView) card.findViewById(R.id.tempTV)).setText(temp + "°");
        ((TextView) card.findViewById(R.id.descTV)).setText(description);
        ((TextView) card.findViewById(R.id.highLowTV)).setText("H:" + high + "°  L:" + low + "°");

        ImageView cardBg = card.findViewById(R.id.cardBackground);
        condition = condition.toLowerCase();
        if (condition.contains("clear")) cardBg.setImageResource(R.drawable.clear_sky);
        else if (condition.contains("cloud")) cardBg.setImageResource(R.drawable.clouds_bg);
        else if (condition.contains("rain") || condition.contains("drizzle")) cardBg.setImageResource(R.drawable.rain_bg);
        else if (condition.contains("snow")) cardBg.setImageResource(R.drawable.snow_bg);
        else if (condition.contains("thunder")) cardBg.setImageResource(R.drawable.thunder_bg);
        else cardBg.setImageResource(R.drawable.default_bg);

        cityContainer.addView(card);
    }

    private void saveSearchedCity(String city) {
        SharedPreferences prefs = getSharedPreferences("WeatherPrefs", MODE_PRIVATE);
        String existing = prefs.getString("cities", "");
        if (!existing.contains(city)) {
            String updated = existing.isEmpty() ? city : existing + "," + city;
            prefs.edit().putString("cities", updated).apply();
        }
    }

    private List<String> getSearchedCities() {
        SharedPreferences prefs = getSharedPreferences("WeatherPrefs", MODE_PRIVATE);
        String cities = prefs.getString("cities", "");
        if (cities.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(cities.split(",")));
    }
}
