package com.example.acdimpc;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.HashMap;
import java.util.Map;

public class LoanCalculatorActivity extends AppCompatActivity {

    private MaterialAutoCompleteTextView spLoanType, spMemberType, spTerm;
    private RadioGroup rgMode;
    private EditText etAmount;
    private Button btnCompute, btnClear;
    private TextView tvGross, tvAmort, tvInsurance, tvNet;

    // Base annual interest rates (by loan type + member type)
    private Map<String, Double> baseAnnualRate = new HashMap<>();

    // Insurance rate per loan type
    private Map<String, Double> insurancePercent = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        setContentView(R.layout.activity_loan_calculator);

        spLoanType = findViewById(R.id.spLoanType);
        spMemberType = findViewById(R.id.spMemberType);
        spTerm = findViewById(R.id.spTerm);
        rgMode = findViewById(R.id.rgMode);
        etAmount = findViewById(R.id.etAmount);
        btnCompute = findViewById(R.id.btnCompute);
        btnClear = findViewById(R.id.btnClear);
        tvGross = findViewById(R.id.tvGross);
        tvAmort = findViewById(R.id.tvAmort);
        tvInsurance = findViewById(R.id.tvInsurance);
        tvNet = findViewById(R.id.tvNet);

        prepareRates();
        setupDropdowns();

        // Set item click listeners **after adapters are set**
        spLoanType.setOnItemClickListener((parent, view, position, id) -> {
            String selectedLoan = (String) parent.getItemAtPosition(position);
            // Optional: do something with selectedLoan
        });

        spMemberType.setOnItemClickListener((parent, view, position, id) -> {
            String selectedMember = (String) parent.getItemAtPosition(position);
        });

        spTerm.setOnItemClickListener((parent, view, position, id) -> {
            String selectedTerm = (String) parent.getItemAtPosition(position);
        });

        // Button click listeners
        btnCompute.setOnClickListener(v -> compute());
        btnClear.setOnClickListener(v -> clearResults());
    }

    private void prepareRates() {
        // Base Annual Rate (%) per LoanType|MemberType
        // You can tweak these per your real business rules
        baseAnnualRate.put("Consumption|Default", 12.0);
        baseAnnualRate.put("Consumption|Military Active", 10.0);
        baseAnnualRate.put("Consumption|Pensioner", 11.0);
        baseAnnualRate.put("Consumption|Investor", 9.5);
        baseAnnualRate.put("Car|Default", 9.0);
        baseAnnualRate.put("Car|Military Active", 8.0);
        baseAnnualRate.put("Car|Pensioner", 8.5);
        baseAnnualRate.put("Car|Investor", 7.5);
        baseAnnualRate.put("Back to Back|Default", 10.0);
        baseAnnualRate.put("Back to Back|Military Active", 9.0);
        baseAnnualRate.put("Back to Back|Pensioner", 9.5);
        baseAnnualRate.put("Back to Back|Investor", 8.5);
        baseAnnualRate.put("Livelihood|Default", 11.0);
        baseAnnualRate.put("Livelihood|Military Active", 10.5);
        baseAnnualRate.put("Livelihood|Pensioner", 10.0);
        baseAnnualRate.put("Livelihood|Investor", 9.0);
        baseAnnualRate.put("Real Estate|Default", 8.0);
        baseAnnualRate.put("Real Estate|Military Active", 7.5);
        baseAnnualRate.put("Real Estate|Pensioner", 7.8);
        baseAnnualRate.put("Real Estate|Investor", 7.0);
        // Insurance percentage of gross
        insurancePercent.put("Consumption", 0.005);   // 0.5%
        insurancePercent.put("Back to Back", 0.004);  // 0.4%
        insurancePercent.put("Car", 0.006);           // 0.6%
        insurancePercent.put("Livelihood", 0.005);    // 0.5%
        insurancePercent.put("Real Estate", 0.003);   // 0.3%
    }

    private void setupDropdowns() {
        String[] loans = {"Consumption", "Back to Back", "Car", "Livelihood", "Real Estate"};
        ArrayAdapter<String> loanAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, loans);
        spLoanType.setAdapter(loanAdapter);
        spLoanType.setThreshold(0);
        spLoanType.setOnClickListener(v -> spLoanType.showDropDown());

        String[] members = {"Default", "Military Active", "Pensioner", "Investor"};
        ArrayAdapter<String> memAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, members);
        spMemberType.setAdapter(memAdapter);
        spMemberType.setThreshold(0);
        spMemberType.setOnClickListener(v -> spMemberType.showDropDown());

        String[] terms = {"12", "24", "36", "48", "60", "72","84","96","108","120"};
        ArrayAdapter<String> termAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, terms);
        spTerm.setAdapter(termAdapter);
        spTerm.setThreshold(0);
        spTerm.setOnClickListener(v -> spTerm.showDropDown());
    }


    private void compute() {
        String loanType = spLoanType.getText().toString();
        String memberType = spMemberType.getText().toString();
        int termMonths = Integer.parseInt(spTerm.getText().toString());

        String amountStr = etAmount.getText().toString().trim();
        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Enter amount");
            return;
        }

        double inputAmount;
        try {
            inputAmount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            etAmount.setError("Invalid number");
            return;
        }

        int modeId = rgMode.getCheckedRadioButtonId();
        if (modeId == -1) {
            Toast.makeText(this, "Choose compute mode", Toast.LENGTH_SHORT).show();
            return;
        }

        double annualRatePercent = determineAnnualRatePercent(loanType, memberType);
        double monthlyRate = annualRatePercent / 100.0 / 12.0;
        int n = termMonths;

        double gross = 0.0;
        double amort = 0.0;

        if (modeId == R.id.rbComputeAmort) {
            // Input = Gross Loan → compute Monthly Amortization
            gross = inputAmount;
            amort = computeMonthlyPayment(gross, monthlyRate, n);
        } else {
            // Input = Desired Monthly Amortization → compute Gross Loan
            amort = inputAmount;
            gross = computePrincipalFromPayment(amort, monthlyRate, n);
        }

        double insurePct = insurancePercent.getOrDefault(loanType, 0.005);
        double insurance = round2(gross * insurePct);
        double net = round2(gross - insurance);

        tvGross.setText(String.format("Gross: %,.2f", round2(gross)));
        tvAmort.setText(String.format("Monthly: %,.2f", round2(amort)));
        tvInsurance.setText(String.format("Insurance: %,.2f", insurance));
        tvNet.setText(String.format("Net: %,.2f", net));
    }

    private double computeMonthlyPayment(double P, double r, int n) {
        if (r <= 0.0) return P / n;
        double denom = 1.0 - Math.pow(1.0 + r, -n);
        return P * (r / denom);
    }

    private double computePrincipalFromPayment(double A, double r, int n) {
        if (r <= 0.0) return A * n;
        double factor = (1.0 - Math.pow(1.0 + r, -n)) / r;
        return A * factor;
    }

    private double determineAnnualRatePercent(String loanType, String memberType) {
        String key = loanType + "|" + memberType;
        if (baseAnnualRate.containsKey(key)) {
            return baseAnnualRate.get(key);
        }
        // fallback to default rate for that loan type
        key = loanType + "|Default";
        return baseAnnualRate.getOrDefault(key, 12.0);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private void clearResults() {
        etAmount.setText("");
        tvGross.setText("Gross: -");
        tvAmort.setText("Monthly: -");
        tvInsurance.setText("Insurance: -");
        tvNet.setText("Net: -");
    }
}
