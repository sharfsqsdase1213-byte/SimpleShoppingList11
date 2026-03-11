package com.example.simpleshoppinglist;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.simpleshoppinglist.database.DatabaseHelper;
import com.example.simpleshoppinglist.models.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewFavorites;
    private List<ShoppingItem> favoritesList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewFavorites = findViewById(R.id.listViewFavorites);

        loadFavorites();
    }

    private void loadFavorites() {
        favoritesList = dbHelper.getFavoriteItems();
        List<String> itemNames = new ArrayList<>();

        for (ShoppingItem item : favoritesList) {
            itemNames.add(item.getName());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itemNames);
        listViewFavorites.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }
}