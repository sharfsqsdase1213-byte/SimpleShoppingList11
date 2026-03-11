package com.example.simpleshoppinglist.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.simpleshoppinglist.models.Shop;
import com.example.simpleshoppinglist.models.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "shopping.db";
    private static final int DATABASE_VERSION = 1;

    // Таблица магазинов
    private static final String TABLE_SHOPS = "shops";
    private static final String COLUMN_SHOP_ID = "id";
    private static final String COLUMN_SHOP_NAME = "name";

    // Таблица товаров - ИСПРАВЛЕНО: было TABLE_ITEMS, исправлено на private static final
    private static final String TABLE_ITEMS = "shopping_items";
    private static final String COLUMN_ITEM_ID = "id";
    private static final String COLUMN_ITEM_NAME = "name";
    private static final String COLUMN_SHOP_ID_FK = "shop_id";
    private static final String COLUMN_IS_PURCHASED = "is_purchased";
    private static final String COLUMN_IS_FAVORITE = "is_favorite";

    // SQL для создания таблиц
    private static final String CREATE_TABLE_SHOPS =
            "CREATE TABLE " + TABLE_SHOPS + "("
                    + COLUMN_SHOP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_SHOP_NAME + " TEXT NOT NULL"
                    + ")";

    private static final String CREATE_TABLE_ITEMS =
            "CREATE TABLE " + TABLE_ITEMS + "("
                    + COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ITEM_NAME + " TEXT NOT NULL,"
                    + COLUMN_SHOP_ID_FK + " INTEGER,"
                    + COLUMN_IS_PURCHASED + " INTEGER DEFAULT 0,"
                    + COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0,"
                    + "FOREIGN KEY(" + COLUMN_SHOP_ID_FK + ") REFERENCES "
                    + TABLE_SHOPS + "(" + COLUMN_SHOP_ID + ")"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_SHOPS);
        db.execSQL(CREATE_TABLE_ITEMS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOPS);
        onCreate(db);
    }

    // CRUD операции для магазинов
    public long addShop(Shop shop) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SHOP_NAME, shop.getName());
        return db.insert(TABLE_SHOPS, null, values);
    }

    public List<Shop> getAllShops() {
        List<Shop> shops = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_SHOPS + " ORDER BY " + COLUMN_SHOP_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                // ИСПРАВЛЕНО: добавлена проверка на -1 для индексов колонок
                int idIndex = cursor.getColumnIndex(COLUMN_SHOP_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_SHOP_NAME);

                if (idIndex != -1 && nameIndex != -1) {
                    Shop shop = new Shop(
                            cursor.getInt(idIndex),
                            cursor.getString(nameIndex)
                    );
                    shops.add(shop);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return shops;
    }

    public void deleteShop(int shopId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Сначала удаляем все товары магазина
        db.delete(TABLE_ITEMS, COLUMN_SHOP_ID_FK + " = ?", new String[]{String.valueOf(shopId)});
        // Затем удаляем магазин
        db.delete(TABLE_SHOPS, COLUMN_SHOP_ID + " = ?", new String[]{String.valueOf(shopId)});
    }

    // CRUD операции для товаров
    public long addItem(ShoppingItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ITEM_NAME, item.getName());
        values.put(COLUMN_SHOP_ID_FK, item.getShopId());
        values.put(COLUMN_IS_PURCHASED, item.isPurchased() ? 1 : 0);
        values.put(COLUMN_IS_FAVORITE, item.isFavorite() ? 1 : 0);
        return db.insert(TABLE_ITEMS, null, values);
    }

    public List<ShoppingItem> getItemsByShop(int shopId) {
        List<ShoppingItem> items = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_ITEMS
                + " WHERE " + COLUMN_SHOP_ID_FK + " = " + shopId
                + " ORDER BY " + COLUMN_IS_PURCHASED + ", " + COLUMN_ITEM_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                // ИСПРАВЛЕНО: добавлена проверка на -1 для индексов колонок
                int idIndex = cursor.getColumnIndex(COLUMN_ITEM_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_ITEM_NAME);
                int shopIdIndex = cursor.getColumnIndex(COLUMN_SHOP_ID_FK);
                int purchasedIndex = cursor.getColumnIndex(COLUMN_IS_PURCHASED);
                int favoriteIndex = cursor.getColumnIndex(COLUMN_IS_FAVORITE);

                if (idIndex != -1 && nameIndex != -1 && shopIdIndex != -1 &&
                        purchasedIndex != -1 && favoriteIndex != -1) {
                    ShoppingItem item = new ShoppingItem(
                            cursor.getInt(idIndex),
                            cursor.getString(nameIndex),
                            cursor.getInt(shopIdIndex),
                            cursor.getInt(purchasedIndex) == 1,
                            cursor.getInt(favoriteIndex) == 1
                    );
                    items.add(item);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    public List<ShoppingItem> getFavoriteItems() {
        List<ShoppingItem> items = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_ITEMS
                + " WHERE " + COLUMN_IS_FAVORITE + " = 1"
                + " ORDER BY " + COLUMN_ITEM_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                // ИСПРАВЛЕНО: добавлена проверка на -1 для индексов колонок
                int idIndex = cursor.getColumnIndex(COLUMN_ITEM_ID);
                int nameIndex = cursor.getColumnIndex(COLUMN_ITEM_NAME);
                int shopIdIndex = cursor.getColumnIndex(COLUMN_SHOP_ID_FK);
                int purchasedIndex = cursor.getColumnIndex(COLUMN_IS_PURCHASED);
                int favoriteIndex = cursor.getColumnIndex(COLUMN_IS_FAVORITE);

                if (idIndex != -1 && nameIndex != -1 && shopIdIndex != -1 &&
                        purchasedIndex != -1 && favoriteIndex != -1) {
                    ShoppingItem item = new ShoppingItem(
                            cursor.getInt(idIndex),
                            cursor.getString(nameIndex),
                            cursor.getInt(shopIdIndex),
                            cursor.getInt(purchasedIndex) == 1,
                            cursor.getInt(favoriteIndex) == 1
                    );
                    items.add(item);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    public void updateItemPurchased(int itemId, boolean isPurchased) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_PURCHASED, isPurchased ? 1 : 0);
        db.update(TABLE_ITEMS, values, COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(itemId)});
    }

    public void updateItemFavorite(int itemId, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_ITEMS, values, COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(itemId)});
    }

    public void deleteItem(int itemId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ITEMS, COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(itemId)});
    }
}