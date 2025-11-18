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

public class ShipmentProductsListAdapter extends BaseAdapter {
    private final Context mContext;
    private final List<ActivityViewModel.AllProductsDelivered> allProductsDeliveredList;

    public ShipmentProductsListAdapter(Context mContext, List<ActivityViewModel.AllProductsDelivered> allProductsDeliveredList) {
        this.mContext = mContext;
        this.allProductsDeliveredList = allProductsDeliveredList;
    }

    @Override
    public int getCount() {

        return allProductsDeliveredList.size();
    }

    @Override
    public Object getItem(int position) {
        return allProductsDeliveredList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final ActivityViewModel.AllProductsDelivered allProduct = allProductsDeliveredList.get(position);
        if (convertView == null){
            final LayoutInflater layoutInflater = LayoutInflater.from(mContext);
            convertView = layoutInflater.inflate(R.layout.receiving_item_layout,null);
        }
        final TextView nameTextView = (TextView)convertView.findViewById(R.id.partsNameTextView);
        final TextView unitTextView = (TextView)convertView.findViewById(R.id.partsUnitTextView);
        nameTextView.setText(allProduct.productName);
        unitTextView.setText(allProduct.unitName);
        return convertView;
    }

    static class ViewHolder {
        TextView text;
    }
}
