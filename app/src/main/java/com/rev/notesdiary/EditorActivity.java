package com.rev.notesdiary;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class EditorActivity extends Activity {
    private static final int PRIMARY = 0xFF5B4BDB;

    private DbHelper db;
    private long noteId = -1;
    private int type = Note.TYPE_NOTE;
    private int mood = 1;
    private int color = 0;
    private boolean pinned = false;
    private long created;
    private long updated;

    private String savedTitle = "", savedBody = "";
    private int savedType, savedMood, savedColor;

    private EditText editTitle, editBody;
    private TextView chipNote, chipDiary, header, info, moodLabel, btnDelete;
    private LinearLayout moodRow, colorRow;
    private View scroll;
    private final TextView[] moodViews = new TextView[Note.MOODS.length];
    private final View[] colorViews = new View[Note.COLORS.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        db = new DbHelper(this);
        editTitle = findViewById(R.id.editTitle);
        editBody = findViewById(R.id.editBody);
        chipNote = findViewById(R.id.chipTypeNote);
        chipDiary = findViewById(R.id.chipTypeDiary);
        header = findViewById(R.id.editorHeader);
        info = findViewById(R.id.editorInfo);
        moodLabel = findViewById(R.id.moodLabel);
        moodRow = findViewById(R.id.moodRow);
        colorRow = findViewById(R.id.colorRow);
        btnDelete = findViewById(R.id.btnDelete);
        scroll = findViewById(R.id.editorScroll);

        created = System.currentTimeMillis();
        updated = created;
        noteId = getIntent().getLongExtra("id", -1);

        if (noteId >= 0) {
            Note n = db.get(noteId);
            if (n != null) {
                type = n.type;
                mood = n.mood;
                color = n.color;
                pinned = n.pinned;
                created = n.created;
                updated = n.updated;
                editTitle.setText(n.title);
                editBody.setText(n.body);
            } else {
                noteId = -1;
            }
        }
        if (noteId < 0) {
            type = getIntent().getIntExtra("type", Note.TYPE_NOTE);
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            editBody.requestFocus();
        }
        markSaved();

        buildMoods();
        buildColors();
        updateType();
        applyColor();
        updateInfo();

        chipNote.setOnClickListener(v -> { type = Note.TYPE_NOTE; updateType(); });
        chipDiary.setOnClickListener(v -> { type = Note.TYPE_DIARY; updateType(); });

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            autoSave();
            finish();
        });

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            if (saveNote()) {
                Toast.makeText(this, "تم الحفظ ✓", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "اكتب شيئاً أولاً", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        editBody.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { updateInfo(); }
        });
    }

    @Override
    public void onBackPressed() {
        autoSave();
        super.onBackPressed();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void markSaved() {
        savedTitle = editTitle.getText().toString();
        savedBody = editBody.getText().toString();
        savedType = type;
        savedMood = mood;
        savedColor = color;
    }

    private boolean hasChanges() {
        return !savedTitle.equals(editTitle.getText().toString())
                || !savedBody.equals(editBody.getText().toString())
                || savedType != type || savedMood != mood || savedColor != color;
    }

    private boolean isEmpty() {
        return editTitle.getText().toString().trim().isEmpty()
                && editBody.getText().toString().trim().isEmpty();
    }

    private boolean saveNote() {
        if (isEmpty()) return false;
        Note n = new Note();
        n.id = noteId;
        n.title = editTitle.getText().toString().trim();
        n.body = editBody.getText().toString();
        if (n.title.isEmpty() && type == Note.TYPE_DIARY) {
            n.title = Note.formatDay(created);
        }
        n.type = type;
        n.mood = mood;
        n.color = color;
        n.pinned = pinned;
        n.created = created;
        noteId = db.save(n);
        updated = System.currentTimeMillis();
        markSaved();
        return true;
    }

    private void autoSave() {
        if (hasChanges() && !isEmpty()) {
            saveNote();
            Toast.makeText(this, "تم الحفظ تلقائياً", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        if (noteId < 0) {
            if (isEmpty()) {
                finish();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("تجاهل هذه الكتابة؟")
                    .setMessage("لم يتم حفظها بعد.")
                    .setPositiveButton("تجاهل", (d, w) -> finish())
                    .setNegativeButton("إلغاء", null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("حذف نهائي؟")
                .setMessage("لن تتمكن من استرجاعها بعد الحذف.")
                .setPositiveButton("حذف", (d, w) -> {
                    db.delete(noteId);
                    Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void buildMoods() {
        for (int i = 0; i < Note.MOODS.length; i++) {
            final int index = i;
            TextView tv = new TextView(this);
            tv.setText(Note.MOODS[i]);
            tv.setTextSize(26);
            tv.setGravity(Gravity.CENTER);
            tv.setContentDescription(Note.MOOD_NAMES[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(52), dp(52));
            lp.setMarginEnd(dp(6));
            tv.setLayoutParams(lp);
            tv.setOnClickListener(v -> {
                mood = index;
                updateMoods();
                Toast.makeText(this, Note.MOOD_NAMES[index], Toast.LENGTH_SHORT).show();
            });
            moodViews[i] = tv;
            moodRow.addView(tv);
        }
        updateMoods();
    }

    private void updateMoods() {
        for (int i = 0; i < moodViews.length; i++) {
            if (i == mood) {
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(0xFFE9E5FF);
                g.setStroke(dp(2), PRIMARY);
                moodViews[i].setBackground(g);
                moodViews[i].setAlpha(1f);
            } else {
                moodViews[i].setBackground(null);
                moodViews[i].setAlpha(0.55f);
            }
        }
    }

    private void buildColors() {
        for (int i = 0; i < Note.COLORS.length; i++) {
            final int index = i;
            View v = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(38), dp(38));
            lp.setMarginEnd(dp(10));
            v.setLayoutParams(lp);
            v.setOnClickListener(x -> {
                color = index;
                updateColors();
                applyColor();
            });
            colorViews[i] = v;
            colorRow.addView(v);
        }
        updateColors();
    }

    private void updateColors() {
        for (int i = 0; i < colorViews.length; i++) {
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(Note.COLORS[i]);
            boolean sel = i == color;
            g.setStroke(dp(sel ? 3 : 1), sel ? PRIMARY : 0xFFC8C5D6);
            colorViews[i].setBackground(g);
        }
    }

    private void applyColor() {
        scroll.setBackgroundColor(Note.safeColor(color));
    }

    private void updateType() {
        boolean diary = type == Note.TYPE_DIARY;
        chipNote.setBackgroundResource(diary ? R.drawable.bg_chip_off : R.drawable.bg_chip_on);
        chipNote.setTextColor(diary ? 0xFF1E1B2E : 0xFFFFFFFF);
        chipDiary.setBackgroundResource(diary ? R.drawable.bg_chip_on : R.drawable.bg_chip_off);
        chipDiary.setTextColor(diary ? 0xFFFFFFFF : 0xFF1E1B2E);

        moodLabel.setVisibility(diary ? View.VISIBLE : View.GONE);
        moodRow.setVisibility(diary ? View.VISIBLE : View.GONE);

        if (noteId < 0) {
            header.setText(diary ? "مذكرة جديدة" : "ملاحظة جديدة");
        } else {
            header.setText(diary ? "تعديل المذكرة" : "تعديل الملاحظة");
        }
        editTitle.setHint(diary ? Note.formatDay(created) : getString(R.string.title_hint));
        editBody.setHint(diary ? "ماذا حدث اليوم؟ اكتب ما تشعر به…" : "اكتب ملاحظتك هنا…");
    }

    private void updateInfo() {
        String text = editBody.getText().toString().trim();
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        String when = noteId >= 0
                ? "آخر تعديل: " + Note.formatDateTime(updated)
                : Note.formatDateTime(created);
        info.setText(when + "  •  " + words + " كلمة");
    }
}
