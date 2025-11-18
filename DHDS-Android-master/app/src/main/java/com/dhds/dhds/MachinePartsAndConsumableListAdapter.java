package com.dhds.dhds;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel.MachinePartsAndConsumables;

import java.util.List;

public class MachinePartsAndConsumableListAdapter extends BaseAdapter {
    private final Context mContext;
    private final List<MachinePartsAndConsumables> allItemsListConsumables;

    public MachinePartsAndConsumableListAdapter(Context mContext, List<MachinePartsAndConsumables> allItemsListConsumables) {
        this.mContext = mContext;
        this.allItemsListConsumables = allItemsListConsumables;
    }

    @Override
    public int getCount() {

        return allItemsListConsumables.size();
    }

    @Override
    public Object getItem(int position) {

        return allItemsListConsumables.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final MachinePartsAndConsumables machinePartsAndConsumables = allItemsListConsumables.get(position);
        if (convertView == null){
            final LayoutInflater layoutInflater = LayoutInflater.from(mContext);
            convertView = layoutInflater.inflate(R.layout.machine_parts_and_consumables_layout,null);
        }
        final TextView nameTextView = (TextView)convertView.findViewById(R.id.machinepartsAndConsumablesNameTextView);
        final TextView unitTextView = (TextView)convertView.findViewById(R.id.machinepartsAndConsumablesUnitTextView);
        nameTextView.setText(machinePartsAndConsumables.itemName);
        unitTextView.setText(machinePartsAndConsumables.unitName);
        return convertView;
    }
}
