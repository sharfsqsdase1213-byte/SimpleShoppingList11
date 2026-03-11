package com.example.simpleshoppinglist;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.simpleshoppinglist.database.DatabaseHelper;
import com.example.simpleshoppinglist.models.Shop;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewShops;
    private EditText editTextShop;
    private Button btnAddShop, btnGoToFavorites;
    private ArrayAdapter<String> adapter;
    private List<Shop> shopList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация
        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        listViewShops = findViewById(R.id.listViewShops);
        editTextShop = findViewById(R.id.editTextShop);
        btnAddShop = findViewById(R.id.btnAddShop);
        btnGoToFavorites = findViewById(R.id.btnGoToFavorites);

        shopList = new ArrayList<>();

        // Загрузка магазинов
        loadShops();

        // Добавление магазина
        btnAddShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String shopName = editTextShop.getText().toString().trim();
                if (!shopName.isEmpty()) {
                    Shop shop = new Shop(shopName);
                    long result = dbHelper.addShop(shop);
                    if (result != -1) {
                        editTextShop.setText("");
                        loadShops();
                        Toast.makeText(MainActivity.this, "Магазин добавлен", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Введите название магазина", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Клик по магазину
        listViewShops.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Shop selectedShop = shopList.get(position);
                Intent intent = new Intent(MainActivity.this, ShoppingItemsActivity.class);
                intent.putExtra("shop_id", selectedShop.getId());
                intent.putExtra("shop_name", selectedShop.getName());
                startActivity(intent);
            }
        });

        // Переход к избранному
        btnGoToFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, FavoritesActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loadShops() {
        shopList.clear();
        shopList.addAll(dbHelper.getAllShops());

        List<String> shopNames = new ArrayList<>();
        for (Shop shop : shopList) {
            shopNames.add(shop.getName());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, shopNames);
        listViewShops.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadShops();
    }
}