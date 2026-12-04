package com.rev.notesdiary;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "notes.db";
    private static final int DB_VERSION = 1;
    private static final String T = "notes";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, body TEXT, type INTEGER, mood INTEGER, color INTEGER, " +
                "pinned INTEGER, created INTEGER, updated INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T);
        onCreate(db);
    }

    private Note fromCursor(Cursor c) {
        Note n = new Note();
        n.id = c.getLong(c.getColumnIndexOrThrow("id"));
        n.title = c.getString(c.getColumnIndexOrThrow("title"));
        n.body = c.getString(c.getColumnIndexOrThrow("body"));
        n.type = c.getInt(c.getColumnIndexOrThrow("type"));
        n.mood = c.getInt(c.getColumnIndexOrThrow("mood"));
        n.color = c.getInt(c.getColumnIndexOrThrow("color"));
        n.pinned = c.getInt(c.getColumnIndexOrThrow("pinned")) == 1;
        n.created = c.getLong(c.getColumnIndexOrThrow("created"));
        n.updated = c.getLong(c.getColumnIndexOrThrow("updated"));
        if (n.title == null) n.title = "";
        if (n.body == null) n.body = "";
        return n;
    }

    public List<Note> query(String search, int typeFilter) {
        List<Note> out = new ArrayList<>();
        StringBuilder where = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (search != null && !search.isEmpty()) {
            where.append(" AND (title LIKE ? OR body LIKE ?)");
            args.add("%" + search + "%");
            args.add("%" + search + "%");
        }
        if (typeFilter >= 0) {
            where.append(" AND type = ?");
            args.add(String.valueOf(typeFilter));
        }
        Cursor c = getReadableDatabase().query(T, null, where.toString(),
                args.toArray(new String[0]), null, null, "pinned DESC, updated DESC");
        try {
            while (c.moveToNext()) out.add(fromCursor(c));
        } finally {
            c.close();
        }
        return out;
    }

    public int count(int typeFilter) {
        String sql = typeFilter >= 0
                ? "SELECT COUNT(*) FROM " + T + " WHERE type = " + typeFilter
                : "SELECT COUNT(*) FROM " + T;
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    public Note get(long id) {
        Cursor c = getReadableDatabase().query(T, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? fromCursor(c) : null;
        } finally {
            c.close();
        }
    }

    public long save(Note n) {
        ContentValues v = new ContentValues();
        v.put("title", n.title);
        v.put("body", n.body);
        v.put("type", n.type);
        v.put("mood", n.mood);
        v.put("color", n.color);
        v.put("pinned", n.pinned ? 1 : 0);
        v.put("updated", System.currentTimeMillis());
        SQLiteDatabase db = getWritableDatabase();
        if (n.id < 0) {
            v.put("created", n.created > 0 ? n.created : System.currentTimeMillis());
            return db.insert(T, null, v);
        } else {
            db.update(T, v, "id = ?", new String[]{String.valueOf(n.id)});
            return n.id;
        }
    }

    public void setPinned(long id, boolean pinned) {
        ContentValues v = new ContentValues();
        v.put("pinned", pinned ? 1 : 0);
        getWritableDatabase().update(T, v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void delete(long id) {
        getWritableDatabase().delete(T, "id = ?", new String[]{String.valueOf(id)});
    }
}
