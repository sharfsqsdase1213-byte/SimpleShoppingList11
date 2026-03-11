package com.example.simpleshoppinglist;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.simpleshoppinglist.database.DatabaseHelper;
import com.example.simpleshoppinglist.models.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

public class ShoppingItemsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewItems;
    private EditText editTextItem;
    private Button btnAddItem;
    private Toolbar toolbar;

    private int shopId;
    private String shopName;
    private List<ShoppingItem> itemsList;
    private ItemsAdapter itemsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_items);

        // Получение данных из Intent
        shopId = getIntent().getIntExtra("shop_id", -1);
        shopName = getIntent().getStringExtra("shop_name");

        dbHelper = new DatabaseHelper(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(shopName);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewItems = findViewById(R.id.listViewItems);
        editTextItem = findViewById(R.id.editTextItem);
        btnAddItem = findViewById(R.id.btnAddItem);

        itemsList = new ArrayList<>();
        loadItems();

        // Добавление товара
        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String itemName = editTextItem.getText().toString().trim();
                if (!itemName.isEmpty()) {
                    ShoppingItem item = new ShoppingItem(itemName, shopId);
                    long result = dbHelper.addItem(item);
                    if (result != -1) {
                        editTextItem.setText("");
                        loadItems();
                        Toast.makeText(ShoppingItemsActivity.this, "Товар добавлен", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ShoppingItemsActivity.this, "Введите название товара", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Настройка адаптера
        itemsAdapter = new ItemsAdapter();
        listViewItems.setAdapter(itemsAdapter);
    }

    private void loadItems() {
        itemsList.clear();
        itemsList.addAll(dbHelper.getItemsByShop(shopId));
        if (itemsAdapter != null) {
            itemsAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // Кастомный адаптер для списка товаров
    private class ItemsAdapter extends ArrayAdapter<ShoppingItem> {

        public ItemsAdapter() {
            super(ShoppingItemsActivity.this, R.layout.item_shopping, itemsList);
        }

        @Override
        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_shopping, parent, false);
            }

            ShoppingItem item = itemsList.get(position);

            CheckBox checkBoxPurchased = convertView.findViewById(R.id.checkBoxPurchased);
            TextView textViewItemName = convertView.findViewById(R.id.textViewItemName);
            ImageButton btnFavorite = convertView.findViewById(R.id.btnFavorite);
            ImageButton btnDeleteItem = convertView.findViewById(R.id.btnDeleteItem);

            textViewItemName.setText(item.getName());
            checkBoxPurchased.setChecked(item.isPurchased());

            // Установка иконки избранного
            if (item.isFavorite()) {
                btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            } else {
                btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            }

            // Обработка отметки "куплено"
            checkBoxPurchased.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean isChecked = checkBoxPurchased.isChecked();
                    dbHelper.updateItemPurchased(item.getId(), isChecked);
                    item.setPurchased(isChecked);
                }
            });

            // Обработка избранного
            btnFavorite.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean newFavorite = !item.isFavorite();
                    dbHelper.updateItemFavorite(item.getId(), newFavorite);
                    item.setFavorite(newFavorite);
                    notifyDataSetChanged();
                }
            });

            // Удаление товара
            btnDeleteItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(ShoppingItemsActivity.this)
                            .setTitle("Удаление")
                            .setMessage("Удалить товар?")
                            .setPositiveButton("Да", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    dbHelper.deleteItem(item.getId());
                                    itemsList.remove(position);
                                    notifyDataSetChanged();
                                    Toast.makeText(ShoppingItemsActivity.this, "Товар удален", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("Нет", null)
                            .show();
                }
            });

            return convertView;
        }
    }
}