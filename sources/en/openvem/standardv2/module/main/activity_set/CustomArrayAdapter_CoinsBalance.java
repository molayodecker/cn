package en.openvem.standardv2.module.main.activity_set;

import android.R;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import java.util.List;

/* loaded from: classes3.dex */
public class CustomArrayAdapter_CoinsBalance extends ArrayAdapter<String> {
    private final Context context;
    private final List<String> items;

    public CustomArrayAdapter_CoinsBalance(Context context, List<String> items) {
        super(context, R.layout.simple_list_item_1, items);
        this.context = context;
        this.items = items;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(this.context);
        View rowView = inflater.inflate(R.layout.simple_list_item_1, parent, false);
        TextView textView = (TextView) rowView.findViewById(R.id.text1);
        textView.setText(this.items.get(position));
        textView.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        return rowView;
    }
}
