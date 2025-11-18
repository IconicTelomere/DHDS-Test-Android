package com.dhds.dhds;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;

import java.util.HashMap;
import java.util.List;

public class ExpandableListAdapter2 extends BaseExpandableListAdapter {
    private Context _context;
    private List<String> _listDataHeader;   //header titles
    //child data in format of header title, child title
    private HashMap<String,List<String>> _listDataChild;
    private LayoutInflater mInflater;
    private List<ActivityViewModel.AllPartsReceived> allPartToShips;

    public ExpandableListAdapter2(Context _context, List<String> _listDataHeader,
                                 HashMap<String, List<String>> _listDataChild, List<ActivityViewModel.AllPartsReceived> allPartToShips) {
        this._context = _context;
        this._listDataHeader = _listDataHeader;
        this._listDataChild = _listDataChild;
        mInflater = LayoutInflater.from(_context);
        this.allPartToShips = allPartToShips;
    }

    @Override
    public int getGroupCount() {
        return this._listDataHeader.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return 1;
    }

    @Override
    public Object getGroup(int groupPosition) {
        return this._listDataHeader.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return this._listDataChild.get(this._listDataHeader.get(groupPosition))
                .size();
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        String headerTitle = (String) getGroup(groupPosition);
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.list_group,null);
        }
        TextView lblListHeader = (TextView) convertView.findViewById(R.id.lblListHeader);
        lblListHeader.setTypeface(null, Typeface.BOLD);
        lblListHeader.setText(headerTitle);
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
      final String childText = (String) getChild(groupPosition,childPosition);
      if (convertView == null){
          LayoutInflater inflater = (LayoutInflater) this._context
                  .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
          convertView = mInflater.inflate(R.layout.list_item,null);
      }
      CustomGridView gridView = (CustomGridView) convertView.findViewById(R.id.GridView_toolbar);
      gridView.setNumColumns(3);
      gridView.setHorizontalSpacing(10);
      ShipmentPartsListAdapter adapter = new ShipmentPartsListAdapter(_context, allPartToShips);
      gridView.setAdapter(adapter);
      int totalHeight = 0;
      for (int size =0;size<adapter.getCount();size++){
          RelativeLayout relativeLayout =(RelativeLayout)adapter.getView(size,null,gridView);
          TextView textView = (TextView) relativeLayout.getChildAt(0);
          textView.measure(0,0);
          totalHeight += textView.getMeasuredHeight();
      }
      gridView.SetHeight(totalHeight);

        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}
