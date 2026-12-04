package com.rev.notesdiary;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Note {
    public static final int TYPE_NOTE = 0;
    public static final int TYPE_DIARY = 1;

    public static final String[] MOODS = {"😄", "🙂", "😐", "😔", "😢"};
    public static final String[] MOOD_NAMES = {"رائع", "جيد", "عادي", "متضايق", "حزين"};

    public static final int[] COLORS = {
            0xFFFFFFFF, 0xFFFFF4C2, 0xFFDDF5E3, 0xFFDCEBFF, 0xFFFFE0EA, 0xFFEBE2FF
    };

    public long id = -1;
    public String title = "";
    public String body = "";
    public int type = TYPE_NOTE;
    public int mood = 1;
    public int color = 0;
    public boolean pinned = false;
    public long created;
    public long updated;

    public static int safeColor(int index) {
        if (index < 0 || index >= COLORS.length) return COLORS[0];
        return COLORS[index];
    }

    public static String safeMood(int index) {
        if (index < 0 || index >= MOODS.length) return MOODS[1];
        return MOODS[index];
    }

    public static String formatDateTime(long time) {
        SimpleDateFormat f = new SimpleDateFormat("EEEE d MMMM yyyy، HH:mm", new Locale("ar"));
        return f.format(new Date(time));
    }

    public static String formatDay(long time) {
        SimpleDateFormat f = new SimpleDateFormat("EEEE d MMMM yyyy", new Locale("ar"));
        return f.format(new Date(time));
    }

    public String shareText() {
        StringBuilder sb = new StringBuilder();
        if (title != null && !title.isEmpty()) sb.append(title).append("\n\n");
        if (body != null) sb.append(body);
        return sb.toString().trim();
    }
}
