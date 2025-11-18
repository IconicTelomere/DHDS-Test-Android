package com.dhds.dhds;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;

import java.util.HashMap;
import java.util.List;

public class GridAdapter extends BaseAdapter {
    private Context _context;
    private List<String> _listDataHeader;   //header titles
    //child data in format of header title, child title
    private HashMap<String,List<String>> _listDataChild;
    private LayoutInflater mInflater;
    private List<ActivityViewModel.AllPartsReceived> allPartToShips;

    public GridAdapter(Context _context, List<ActivityViewModel.AllPartsReceived> allPartToShips) {
        this._context = _context;
        this.allPartToShips = allPartToShips;
        mInflater = LayoutInflater.from(_context);
    }

    @Override
    public int getCount() {
        return allPartToShips.size();
    }

    @Override
    public Object getItem(int position) {
        return allPartToShips.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder = null;
        if (convertView == null){
            LayoutInflater inflater = (LayoutInflater) _context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.list_item,parent,false);
            holder = new ViewHolder();
            convertView.setTag(holder);
        }
        else {
            holder = (ViewHolder)convertView.getTag();
        }
        holder.text.setText(allPartToShips.get(position).partName);
        return convertView;
    }
    static class ViewHolder{
        TextView text;
    }
}
