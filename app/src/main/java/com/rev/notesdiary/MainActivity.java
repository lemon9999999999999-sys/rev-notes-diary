package com.rev.notesdiary;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {
    private DbHelper db;
    private NotesAdapter adapter;
    private EditText searchBox;
    private TextView chipAll, chipNotes, chipDiary, emptyText, countText;
    private int filter = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DbHelper(this);
        searchBox = findViewById(R.id.searchBox);
        chipAll = findViewById(R.id.chipAll);
        chipNotes = findViewById(R.id.chipNotes);
        chipDiary = findViewById(R.id.chipDiary);
        emptyText = findViewById(R.id.emptyText);
        countText = findViewById(R.id.countText);
        ListView list = findViewById(R.id.notesList);

        adapter = new NotesAdapter(this);
        list.setAdapter(adapter);
        list.setEmptyView(emptyText);

        list.setOnItemClickListener((parent, view, position, id) -> openEditor(adapter.getItem(position).id));
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            showOptions(adapter.getItem(position));
            return true;
        });

        chipAll.setOnClickListener(v -> setFilter(-1));
        chipNotes.setOnClickListener(v -> setFilter(Note.TYPE_NOTE));
        chipDiary.setOnClickListener(v -> setFilter(Note.TYPE_DIARY));

        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            Intent i = new Intent(this, EditorActivity.class);
            i.putExtra("type", filter == Note.TYPE_DIARY ? Note.TYPE_DIARY : Note.TYPE_NOTE);
            startActivity(i);
        });

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { reload(); }
        });

        setFilter(-1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void setFilter(int f) {
        filter = f;
        styleChip(chipAll, f == -1);
        styleChip(chipNotes, f == Note.TYPE_NOTE);
        styleChip(chipDiary, f == Note.TYPE_DIARY);
        reload();
    }

    private void styleChip(TextView chip, boolean on) {
        chip.setBackgroundResource(on ? R.drawable.bg_chip_on : R.drawable.bg_chip_off);
        chip.setTextColor(on ? 0xFFFFFFFF : 0xFF1E1B2E);
    }

    private void reload() {
        if (db == null) return;
        String q = searchBox.getText().toString().trim();
        List<Note> notes = db.query(q, filter);
        adapter.setNotes(notes);

        int nNotes = db.count(Note.TYPE_NOTE);
        int nDiary = db.count(Note.TYPE_DIARY);
        countText.setText(nNotes + " ملاحظة  •  " + nDiary + " مذكرة");

        if (!q.isEmpty()) {
            emptyText.setText("لا توجد نتائج لـ «" + q + "» 🔍");
        } else {
            emptyText.setText(R.string.empty_text);
        }
    }

    private void openEditor(long id) {
        Intent i = new Intent(this, EditorActivity.class);
        i.putExtra("id", id);
        startActivity(i);
    }

    private void showOptions(Note n) {
        String[] items = {
                "فتح",
                n.pinned ? "إلغاء التثبيت" : "تثبيت في الأعلى 📌",
                "مشاركة",
                "حذف"
        };
        String title = n.title.trim().isEmpty() ? "بدون عنوان" : n.title.trim();
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        openEditor(n.id);
                    } else if (which == 1) {
                        db.setPinned(n.id, !n.pinned);
                        reload();
                    } else if (which == 2) {
                        share(n);
                    } else {
                        confirmDelete(n);
                    }
                })
                .show();
    }

    private void share(Note n) {
        String text = n.shareText();
        if (text.isEmpty()) {
            Toast.makeText(this, "لا يوجد محتوى للمشاركة", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "مشاركة عبر"));
    }

    private void confirmDelete(Note n) {
        new AlertDialog.Builder(this)
                .setTitle("حذف نهائي؟")
                .setMessage("لن تتمكن من استرجاعها بعد الحذف.")
                .setPositiveButton("حذف", (d, w) -> {
                    db.delete(n.id);
                    reload();
                    Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}
