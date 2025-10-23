package com.example.acdimpc;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageButton;
import android.widget.Toast;

public class Login extends Activity {

    private ImageButton imgBtnHome, imgBtnBranches, imgBtnProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(
                LayoutParams.FLAG_FULLSCREEN,
                LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.login);  // load your menu layout

        ImageButton btnAccountLogin = findViewById(R.id.btnAccountLogin);

        btnAccountLogin.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, AccountLogin.class);
            startActivity(intent);
        });

        // example inside Login.java or MainMenuActivity
        ImageButton btnLoanCalculator = findViewById(R.id.btnLoanCalculator);
        btnLoanCalculator.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, LoanCalculatorActivity.class);
            startActivity(intent);
        });


        // Bind your ImageButtons


        // Set up click events


    }
}
