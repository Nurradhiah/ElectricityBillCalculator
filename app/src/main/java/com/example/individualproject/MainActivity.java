package com.example.individualproject;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {


    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textViewRebateValue, textViewTotal, textViewFinal;
    Button buttonCalculate;

    // Database
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ Electricity Calculator");
        }


        spinnerMonth        = findViewById(R.id.spinnerMonth);
        editTextUnits       = findViewById(R.id.editTextUnits);
        seekBarRebate       = findViewById(R.id.seekBarRebate);
        textViewRebateValue = findViewById(R.id.textViewRebateValue);
        textViewTotal       = findViewById(R.id.textViewTotal);
        textViewFinal       = findViewById(R.id.textViewFinal);
        buttonCalculate     = findViewById(R.id.buttonCalculate);

        // Initialize database
        db = new DatabaseHelper(this);


        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textViewRebateValue.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        buttonCalculate.setOnClickListener(v -> calculateAndSave());


        int editId = getIntent().getIntExtra("EDIT_ID", -1);
        if (editId != -1) {
            loadForEditing(editId);
        }
    }


    private void loadForEditing(int editId) {
        Cursor cursor = db.getBillById(editId);
        if (cursor != null && cursor.moveToFirst()) {
            String month  = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int units     = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            cursor.close();


            String[] months = getResources().getStringArray(R.array.months);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }


            editTextUnits.setText(String.valueOf(units));
            seekBarRebate.setProgress((int) rebate);
            textViewRebateValue.setText("Rebate: " + (int) rebate + "%");


            buttonCalculate.setText("Update Record");


            buttonCalculate.setOnClickListener(v -> updateRecord(editId));
        }
    }


    private void updateRecord(int editId) {
        String month    = spinnerMonth.getSelectedItem().toString();
        String unitsStr = editTextUnits.getText().toString().trim();
        int rebate      = seekBarRebate.getProgress();


        if (unitsStr.isEmpty()) {
            editTextUnits.setError("Please enter units used");
            editTextUnits.requestFocus();
            return;
        }
        int units = Integer.parseInt(unitsStr);
        if (units < 1 || units > 1000) {
            editTextUnits.setError("Units must be between 1 and 1000");
            editTextUnits.requestFocus();
            return;
        }

        double total     = calculateTotal(units);
        double finalCost = total - (total * rebate / 100.0);


        textViewTotal.setText(String.format("RM %.2f", total));
        textViewFinal.setText(String.format("RM %.2f", finalCost));

        boolean updated = db.updateBill(editId, month, units, total, rebate, finalCost);
        if (updated) {
            Toast.makeText(this, "Record updated for " + month + "!", Toast.LENGTH_SHORT).show();


            buttonCalculate.setText("Calculate & Save");
            buttonCalculate.setOnClickListener(v -> calculateAndSave());
        } else {
            Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show();
        }
    }

    // INSERT: calculate and save a new bill
    private void calculateAndSave() {
        String month    = spinnerMonth.getSelectedItem().toString();
        String unitsStr = editTextUnits.getText().toString().trim();
        int rebate      = seekBarRebate.getProgress();


        if (unitsStr.isEmpty()) {
            editTextUnits.setError("Please enter units used");
            editTextUnits.requestFocus();
            return;
        }
        int units = Integer.parseInt(unitsStr);
        if (units < 1 || units > 1000) {
            editTextUnits.setError("Units must be between 1 and 1000");
            editTextUnits.requestFocus();
            return;
        }

        double total     = calculateTotal(units);
        double finalCost = total - (total * rebate / 100.0);

        // Display results
        textViewTotal.setText(String.format("RM %.2f", total));
        textViewFinal.setText(String.format("RM %.2f", finalCost));

        // Save to database
        long result = db.insertBill(month, units, total, rebate, finalCost);
        if (result != -1) {
            Toast.makeText(this, "Record saved for " + month + "!", Toast.LENGTH_SHORT).show();

            editTextUnits.setText("");
            seekBarRebate.setProgress(0);
        } else {
            Toast.makeText(this, "Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }


    private double calculateTotal(int units) {
        double total = 0;
        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return total;
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        menu.clear();


        menu.add(0, 1, 0, "📋 Records");
        menu.add(0, 2, 1, "ℹ️ About");

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == 1) {

            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            startActivity(intent);
            return true;
        } else if (id == 2) {

            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}