package com.rev.notesdiary;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class NotesAdapter extends BaseAdapter {
    private final Context context;
    private final LayoutInflater inflater;
    private List<Note> notes = new ArrayList<>();

    public NotesAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    public void setNotes(List<Note> list) {
        notes = list;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Note getItem(int position) {
        return notes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return notes.get(position).id;
    }

    private static class Holder {
        View card;
        TextView badge, pin, title, body, date;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Holder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            h = new Holder();
            h.card = convertView.findViewById(R.id.noteCard);
            h.badge = convertView.findViewById(R.id.itemBadge);
            h.pin = convertView.findViewById(R.id.itemPin);
            h.title = convertView.findViewById(R.id.itemTitle);
            h.body = convertView.findViewById(R.id.itemBody);
            h.date = convertView.findViewById(R.id.itemDate);
            convertView.setTag(h);
        } else {
            h = (Holder) convertView.getTag();
        }

        Note n = notes.get(position);
        float d = context.getResources().getDisplayMetrics().density;

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(18 * d);
        bg.setColor(Note.safeColor(n.color));
        bg.setStroke((int) Math.max(1, d), 0xFFE6E3F2);
        h.card.setBackground(bg);
        h.card.setElevation(2 * d);

        if (n.type == Note.TYPE_DIARY) {
            h.badge.setText("📔 مذكرة  " + Note.safeMood(n.mood));
        } else {
            h.badge.setText("📝 ملاحظة");
        }
        h.pin.setVisibility(n.pinned ? View.VISIBLE : View.GONE);

        String title = n.title.trim();
        h.title.setText(title.isEmpty() ? "بدون عنوان" : title);

        String body = n.body.trim();
        h.body.setText(body);
        h.body.setVisibility(body.isEmpty() ? View.GONE : View.VISIBLE);

        h.date.setText(Note.formatDateTime(n.updated));
        return convertView;
    }
}
