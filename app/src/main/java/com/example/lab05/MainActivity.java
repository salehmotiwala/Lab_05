package com.example.lab05;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerBase;
    private Spinner spinnerFilter;
    private Button fetchButton;
    private ListView listView;

    private ArrayList<Parser.CurrencyRate> allRates = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinnerBase = findViewById(R.id.spinnerBaseCurrencies);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        fetchButton = findViewById(R.id.buttonFetch);
        listView = findViewById(R.id.listViewResults);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.base_currencies,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerBase.setAdapter(adapter);
    }

    public void fetchData(View view) {
        fetchButton.setEnabled(false);
        fetchButton.setText("Loading...");

        spinnerFilter.setVisibility(View.GONE);
        listView.setAdapter(null);
        listView.setVisibility(View.GONE);

        String base = spinnerBase.getSelectedItem().toString().toLowerCase();

        new DataLoader(json -> {
            fetchButton.setEnabled(true);
            fetchButton.setText("Fetch Data");

            if (json == null) {
                Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show();
                return;
            }

            allRates = Parser.parse(json);

            updateList(allRates);

            listView.setVisibility(View.VISIBLE);

            setupFilterSpinner();

        }).execute(base);
    }


    private void updateList(ArrayList<Parser.CurrencyRate> rates) {
        ArrayList<String> displayList = new ArrayList<>();

        for (Parser.CurrencyRate r : rates) {
            displayList.add(r.toString());
        }

        listAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listView.setAdapter(listAdapter);
    }

    private void setupFilterSpinner() {
        ArrayList<String> options = new ArrayList<>();
        options.add("All");

        for (Parser.CurrencyRate r : allRates) {
            options.add(r.code);
        }

        spinnerFilter.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                options
        ));

        spinnerFilter.setVisibility(View.VISIBLE);

        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int pos, long id) {

                String selected = options.get(pos);

                if (selected.equals("All")) {
                    updateList(allRates);
                    return;
                }

                ArrayList<Parser.CurrencyRate> filtered = new ArrayList<>();

                for (Parser.CurrencyRate r : allRates) {
                    if (r.code.equalsIgnoreCase(selected)) {
                        filtered.add(r);
                    }
                }

                updateList(filtered);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }
}