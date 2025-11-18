package com.dhds.dhdsTracking;

import android.content.Intent;
import android.os.Bundle;
import com.bugsnag.android.Bugsnag;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bugsnag.start(this);
        setContentView(R.layout.activity_main);
           Intent intent = new Intent(this, Login.class);
              startActivity(intent);

    }
}