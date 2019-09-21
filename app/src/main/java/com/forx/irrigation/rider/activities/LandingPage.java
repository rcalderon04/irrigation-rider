package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;
import com.forx.irrigation.rider.R;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

public class LandingPage extends AppCompatActivity implements View.OnClickListener {

    //Views
    private Button bSignUp, bLogIn;

    //Others
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.landing_page);

        setUp();
        authenticateUser();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();

        bSignUp = findViewById(R.id.bSignUp);
        bLogIn = findViewById(R.id.bLogIn);

        bSignUp.setOnClickListener(this);
        bLogIn.setOnClickListener(this);
    }

    private void authenticateUser() {
        if (auth.getCurrentUser() != null) {
            Intent i = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(i);
            finish();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.bSignUp:
                startActivity(new Intent(getApplicationContext(), SignUp.class));
                finish();
                break;
            case R.id.bLogIn:
                startActivity(new Intent(getApplicationContext(), LogIn.class));
                finish();
                break;
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}