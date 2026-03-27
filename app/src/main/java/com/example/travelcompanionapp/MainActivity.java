package com.example.travelcompanionapp;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory;
    private Spinner spinnerFrom;
    private Spinner spinnerTo;
    private EditText input_value;
    private TextView result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        input_value = findViewById(R.id.input_value);
        Button convert = findViewById(R.id.convert);
        result = findViewById(R.id.result);

        setupCategorySpinner();

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFromSpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateToSpinner();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        convert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performConversion();
            }
        });
    }

    private void setupCategorySpinner() {
        List<String> categories = new ArrayList<>();
        categories.add("Currency");
        categories.add("Fuel");
        categories.add("Temperature");
        setSpinnerData(spinnerCategory, categories);
    }

    private void updateFromSpinner() {
        String category = spinnerCategory.getSelectedItem().toString();
        List<String> fromUnits = new ArrayList<>();

        if (category.equals("Currency")) {
            fromUnits.add("USD");
        } else if (category.equals("Fuel")) {
            fromUnits.add("mpg");
            fromUnits.add("Gallon (US)");
            fromUnits.add("Nautical Mile");
        } else if (category.equals("Temperature")) {
            fromUnits.add("Celsius");
            fromUnits.add("Fahrenheit");
        }

        setSpinnerData(spinnerFrom, fromUnits);
    }

    private void updateToSpinner() {
        String category = spinnerCategory.getSelectedItem().toString();
        String fromUnit = spinnerFrom.getSelectedItem().toString();
        List<String> toUnits = new ArrayList<>();

        if (category.equals("Currency")) {
            if (fromUnit.equals("USD")) {
                toUnits.add("USD");
                toUnits.add("AUD");
                toUnits.add("EUR");
                toUnits.add("JPY");
                toUnits.add("GBP");
            }
        } else if (category.equals("Fuel")) {
            if (fromUnit.equals("mpg")) {
                toUnits.add("mpg");
                toUnits.add("km/L");
            } else if (fromUnit.equals("Gallon (US)")) {
                toUnits.add("Gallon (US)");
                toUnits.add("Liters");
            } else if (fromUnit.equals("Nautical Mile")) {
                toUnits.add("Nautical Mile");
                toUnits.add("Kilometers");
            }
        } else if (category.equals("Temperature")) {
            if (fromUnit.equals("Celsius")) {
                toUnits.add("Celsius");
                toUnits.add("Fahrenheit");
                toUnits.add("Kelvin");
            } else if (fromUnit.equals("Fahrenheit")) {
                toUnits.add("Fahrenheit");
                toUnits.add("Celsius");
            }
        }

        setSpinnerData(spinnerTo, toUnits);
    }

    private void setSpinnerData(Spinner spinner, List<String> items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void performConversion() {
        String inputText = input_value.getText().toString().trim();

        if (inputText.isEmpty()) {
            input_value.setError("Please enter a value");
            return;
        }

        double inputValue;
        try {
            inputValue = Double.parseDouble(inputText);
        } catch (NumberFormatException e) {
            input_value.setError("Please enter a valid number");
            return;
        }

        String category = spinnerCategory.getSelectedItem().toString();
        String fromUnit = spinnerFrom.getSelectedItem().toString();
        String toUnit = spinnerTo.getSelectedItem().toString();

        // Fuel cannot be negative
        if (category.equals("Fuel") && inputValue < 0) {
            Toast.makeText(this, "Fuel values cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        // Currency cannot be negative
        if (category.equals("Currency") && inputValue < 0) {
            Toast.makeText(this, "Currency values cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        // Same conversion return same results
        if (fromUnit.equals(toUnit)) {
            result.setText("Result: " + formatNumber(inputValue) + " " + toUnit);
            Toast.makeText(this, "Same unit selected. Returning same value.", Toast.LENGTH_SHORT).show();
            return;
        }

        double result1;

        try {
            result1 = convertValue(category, fromUnit, toUnit, inputValue);
            result.setText("Result: " + formatNumber(result1) + " " + toUnit);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, "Conversion not supported", Toast.LENGTH_SHORT).show();
        }
    }

    private double convertValue(String category, String fromUnit, String toUnit, double inputValue) {
        if (category.equals("Currency")) {
            if (fromUnit.equals("USD") && toUnit.equals("AUD")) {
                return inputValue * 1.55;
            } else if (fromUnit.equals("USD") && toUnit.equals("EUR")) {
                return inputValue * 0.92;
            } else if (fromUnit.equals("USD") && toUnit.equals("JPY")) {
                return inputValue * 148.50;
            } else if (fromUnit.equals("USD") && toUnit.equals("GBP")) {
                return inputValue * 0.78;
            }
        } else if (category.equals("Fuel")) {
            if (fromUnit.equals("mpg") && toUnit.equals("km/L")) {
                return inputValue * 0.425;
            } else if (fromUnit.equals("Gallon (US)") && toUnit.equals("Liters")) {
                return inputValue * 3.785;
            } else if (fromUnit.equals("Nautical Mile") && toUnit.equals("Kilometers")) {
                return inputValue * 1.852;
            }
        } else if (category.equals("Temperature")) {
            if (fromUnit.equals("Celsius") && toUnit.equals("Fahrenheit")) {
                return (inputValue * 1.8) + 32;
            } else if (fromUnit.equals("Fahrenheit") && toUnit.equals("Celsius")) {
                return (inputValue - 32) / 1.8;
            } else if (fromUnit.equals("Celsius") && toUnit.equals("Kelvin")) {
                return inputValue + 273.15;
            }
        }

        throw new IllegalArgumentException("Invalid conversion");
    }

    // Limit the result's to 2 decimal places
    private String formatNumber(double value) {
        return String.format(Locale.US, "%.2f", value);
    }
}