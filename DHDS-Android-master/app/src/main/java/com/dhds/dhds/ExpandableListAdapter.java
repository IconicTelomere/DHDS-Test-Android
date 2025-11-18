package com.dhds.dhds;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseExpandableListAdapter;
import android.widget.EditText;
import android.widget.TextView;

import com.dhds.dhdsTracking.MainActivity;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ExpandableListAdapter extends BaseExpandableListAdapter {
    private Context _context;
    private List<String> _listDataHeader;   //header titles
    //child data in format of header title, child title
    private HashMap<String,List<String>> _listDataChild;
    private LayoutInflater mInflater;
     boolean textChanged = false;

    public EditText editTextValue;
    public EditText lastFocusedEditText;
    public int lastFocusedGroup = -1;
    public int lastFocusedChild =-1;
    public String  lastFocusedValue;
    public List<EditText> listOfEditText  =new ArrayList<>();
    public View globalConvertView;
    public List<Integer> listOfEditTextWithValue = new ArrayList<>();
    public static HashMap<Integer,HashMap<String,String>> listOfGroupAndChildValuePerActivity = new HashMap<>();
    public static HashMap<String,String> listOfGroupAndChildValue = new HashMap<>();
    public int activityId =-1;
    private Tracking tracking;
    public String lastFocusedValueEditText = "";
    public int groupCount = -1;
    public boolean showFocusEditText = false;
    public boolean showFocusEditTextFirstTime = false;
    public boolean storeTextChange = true;
    public ExpandableListAdapter(Context _context, List<String> _listDataHeader, HashMap<String, List<String>> _listDataChild) {
        this._context = _context;
        this._listDataHeader = _listDataHeader;
        this._listDataChild = _listDataChild;
        mInflater = LayoutInflater.from(_context);
        tracking = (Tracking) this._context;
        this.showFocusEditText = true;
        this.activityId = tracking.activityViewModel.activityEntityGlobal.getAndroidId();
        if (listOfGroupAndChildValuePerActivity.get(activityId) != null){
            listOfGroupAndChildValue = listOfGroupAndChildValuePerActivity.get(activityId);
        }
        else{
            listOfGroupAndChildValue = new HashMap<String,String>();
        }
        groupCount = getGroupCount();
    }

    @Override
    public int getGroupCount() {
        return this._listDataHeader.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        if (this._listDataChild != null &&this._listDataHeader.get(groupPosition) != null &&
                this._listDataChild.get(this._listDataHeader.get(groupPosition))  != null){
            return this._listDataChild.get(this._listDataHeader.get(groupPosition)).size();
        }
        return 0;
    }
    //Add Group Position and Group child as an Id, then use that id to get the position and value.
    @Override
    public Object getGroup(int groupPosition) {
        return this._listDataHeader.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return this._listDataChild.get(this._listDataHeader.get(groupPosition))
                .get(childPosition);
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
        //if (convertView == null)
        //{
            LayoutInflater inflater = (LayoutInflater) this._context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            //convertView = inflater.inflate(R.layout.list_group,null);
        convertView = inflater.inflate(R.layout.list_group, parent, false);
        //}
        convertView.setBackgroundColor(Color.parseColor("#FFFFFF"));
        TextView lblListHeader = (TextView) convertView.findViewById(R.id.lblListHeader);
        lblListHeader.setTypeface(null, Typeface.BOLD);
        lblListHeader.setText(headerTitle);
        return convertView;
    }


    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView
            , ViewGroup parent) {
      final String childText = (String) getChild(groupPosition,childPosition);
      //if (convertView == null){
          LayoutInflater inflater = (LayoutInflater) this._context
                  .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
          //convertView = inflater.inflate(R.layout.list_item,null);
        convertView = inflater.inflate(R.layout.list_item, parent, false);
      //}
        this.globalConvertView = convertView;
        TextView txtListChild = (TextView) convertView.findViewById(R.id.lblListItem);
        TextView txtViewChildUnit = (TextView) convertView.findViewById(R.id.lblChildUnit);
        final String[] data = childText.split("--\n");
        editTextValue =  (EditText) convertView.findViewById(R.id.lblItemValue);
        final int groupPos = groupPosition;
        final int chilPos = childPosition;


        editTextValue.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    lastFocusedEditText = ((EditText) v);
                    lastFocusedChild = chilPos;
                    lastFocusedGroup = groupPos;
                } else {
                    String value = ((EditText) v).getText().toString();
                    listOfGroupAndChildValue.put(groupPos + "--\n" + chilPos, value + "--\n" + data[2]);
                    listOfGroupAndChildValuePerActivity.put(activityId, listOfGroupAndChildValue);
                    lastFocusedEditText.clearFocus();
                }
            }
        });

        editTextValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                textChanged = false;
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textChanged = true;
            }

            @Override
            public void afterTextChanged(Editable s) {
                //lastFocusedValueEditText = s.toString();
                if (groupPos == lastFocusedGroup && chilPos == lastFocusedChild && storeTextChange) {
                    listOfGroupAndChildValue.put(groupPos + "--\n" + chilPos, s.toString() + "--\n" + data[2]);
                    listOfGroupAndChildValuePerActivity.put(activityId, listOfGroupAndChildValue);
                }
            }
        });

        //Comment out the following if statment if running in emulator
        if (lastFocusedEditText != null && !showFocusEditTextFirstTime){
            //lastFocusedEditText.clearFocus();
        }
        //if (showFocusEditText && groupPosition == 0 && childPosition == 0){
        //    editTextValue.requestFocus();
        //    InputMethodManager imm = (InputMethodManager) _context.getSystemService(_context.INPUT_METHOD_SERVICE);
        //    imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
        //    showFocusEditText = false;
        //}
        String value = listOfGroupAndChildValue.get(groupPos+"--\n"+chilPos);

        if (value != null){
            final String[] data2 = value.split("--\n");
            storeTextChange = false;
            editTextValue.setText(data2[0]);
            storeTextChange = true;
             //if (lastFocusedGroup == groupPosition && lastFocusedChild == childPosition){
             //   lastFocusedEditText.setText(lastFocusedValueEditText);
            //}
            //this.listOfEditText.add(editTextValue);
            //this.listOfEditTextWithValue.add(0);
        }

        txtListChild.setText(data[0]);
        txtViewChildUnit.setText(data[1]);

        //else {
        //    editTextValue.setText("");
        //}

        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}
