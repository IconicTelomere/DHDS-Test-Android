package com.dhds.dhds;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;

import java.util.List;

public class ShipmentPartsListAdapter extends BaseAdapter {
    private final Context mContext;
    private final List<ActivityViewModel.AllPartsReceived> allPartsReceivedList;

    public ShipmentPartsListAdapter(Context mContext, List<ActivityViewModel.AllPartsReceived> allPartsReceivedList) {
        this.mContext = mContext;
        this.allPartsReceivedList = allPartsReceivedList;
    }

    @Override
    public int getCount() {

        return allPartsReceivedList.size();
    }

    @Override
    public Object getItem(int position) {
        return allPartsReceivedList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final ActivityViewModel.AllPartsReceived allPart = allPartsReceivedList.get(position);
        if (convertView == null){
            final LayoutInflater layoutInflater = LayoutInflater.from(mContext);
            convertView = layoutInflater.inflate(R.layout.receiving_item_layout,null);
        }
        final TextView nameTextView = (TextView)convertView.findViewById(R.id.partsNameTextView);
        final TextView unitTextView = (TextView)convertView.findViewById(R.id.partsUnitTextView);
        nameTextView.setText(allPart.partName);
        unitTextView.setText(allPart.unitName);
        return convertView;
    }

    static class ViewHolder {
        TextView text;
    }
}
