package com.example.individualproject;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DetailActivity extends AppCompatActivity {

    DatabaseHelper db;
    TextView detailMonth, detailUnits, detailTotal, detailRebate, detailFinal;
    Button buttonEdit, buttonDelete;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ Bill Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);


        billId = getIntent().getIntExtra("BILL_ID", -1);


        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotal = findViewById(R.id.detailTotal);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinal = findViewById(R.id.detailFinal);
        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);

        loadDetails();


        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, MainActivity.class);
            intent.putExtra("EDIT_ID", billId);
            startActivity(intent);
            finish();
        });


        buttonDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete this record?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        boolean deleted = db.deleteBill(billId);
                        if (deleted) {
                            Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Delete failed.", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void loadDetails() {
        Cursor cursor = db.getBillById(billId);
        if (cursor != null && cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int units = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            double finalC = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

            detailMonth.setText(month);
            detailUnits.setText(units + " kWh");
            detailTotal.setText(String.format("RM %.2f", total));
            detailRebate.setText(rebate + "%");
            detailFinal.setText(String.format("RM %.2f", finalC));

            cursor.close();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}