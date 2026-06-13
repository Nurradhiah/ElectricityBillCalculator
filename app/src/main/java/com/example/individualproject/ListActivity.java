package com.example.individualproject;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {

    DatabaseHelper db;
    ListView listViewBills;
    ArrayList<Integer> billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ Bill Records");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);

        loadRecords();
    }

    private void loadRecords() {
        Cursor cursor = db.getAllBills();
        billIds.clear();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No records yet. Calculate a bill first!", Toast.LENGTH_LONG).show();
            cursor.close();
            return;
        }

        ArrayList<String> displayList = new ArrayList<>();

        while (cursor.moveToNext()) {
            int id       = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            double final_cost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

            displayList.add(month + "     RM " + String.format("%.2f", final_cost));
            billIds.add(id);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayList
        );
        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ListActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", billIds.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}