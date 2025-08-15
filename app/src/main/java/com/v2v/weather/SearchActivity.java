package com.v2v.weather;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class SearchActivity extends AppCompatActivity {

    TextView cityTV, tempTV, descTV, highLowTV;
    Button cancelBtn, addBtn;
    VideoView videoBackground;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        cityTV = findViewById(R.id.cityTV);
        tempTV = findViewById(R.id.tempTV);
        descTV = findViewById(R.id.descTV);
        highLowTV = findViewById(R.id.highLowTV);
        cancelBtn = findViewById(R.id.cancelBtn);
        addBtn = findViewById(R.id.addBtn);
        videoBackground = findViewById(R.id.videoBackground);

        Intent intent = getIntent();
        String city = intent.getStringExtra("city");
        String temp = intent.getStringExtra("temp");
        String condition = intent.getStringExtra("desc");
        String description = intent.getStringExtra("descText");
        String high = intent.getStringExtra("high");
        String low = intent.getStringExtra("low");

        cityTV.setText(city);
        tempTV.setText(temp + "°");
        descTV.setText(description);
        highLowTV.setText("H: " + high + "°  L: " + low + "°");

        setVideoBackground(condition);

        cancelBtn.setOnClickListener(v -> finish());

        addBtn.setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra("city", city);
            data.putExtra("temp", temp);
            data.putExtra("desc", condition);
            data.putExtra("descText", description);
            data.putExtra("high", high);
            data.putExtra("low", low);
            setResult(RESULT_OK, data);
            finish();
        });
    }

    private void setVideoBackground(String condition) {
        int videoRes = getVideoForCondition(condition);
        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + videoRes);
        videoBackground.setVideoURI(uri);
        videoBackground.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            mp.setVolume(0, 0);
        });
        videoBackground.start();
    }

    private int getVideoForCondition(String condition) {
        condition = condition.toLowerCase();
        if (condition.contains("clear")) return R.raw.clear_sky;
        else if (condition.contains("cloud")) return R.raw.clouds;
        else if (condition.contains("rain") || condition.contains("drizzle")) return R.raw.rainy_background;
        else if (condition.contains("snow")) return R.raw.snow;
        else if (condition.contains("thunder")) return R.raw.thunder;
        else return R.raw.default_weather;
    }
}
