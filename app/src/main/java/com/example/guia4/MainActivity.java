package com.example.guia4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView btnStart = findViewById(R.id.btnStart);
        btnStart.setOnClickListener(view ->
                startActivity(new Intent(MainActivity.this, RegisterActivity.class))
        );
    }
}
