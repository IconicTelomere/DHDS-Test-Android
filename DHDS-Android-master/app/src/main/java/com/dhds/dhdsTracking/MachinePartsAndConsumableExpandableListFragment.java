package com.dhds.dhdsTracking;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.GridView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.dhds.dhds.ExpandableListAdapter;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class MachinePartsAndConsumableExpandableListFragment extends DialogFragment {
    GridView gridView;
    ExpandableListView expandableListView;
    View view;
    List<ActivityViewModel.AllPartsReceived> allPartsReceivedList;
    HashMap<String,List<String>> listDataChild = new HashMap<String,List<String>>();
    List<String> listDataHeader = new ArrayList<String>();
    TaskEntity taskEntity;
    ExpandableListAdapter listAdapter = null;
    int editTextGroupToAutoFocus = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (view == null){
            view = inflater.inflate(R.layout.parts_receiving_gridview,container,false);
            expandableListView = view.findViewById(R.id.lvExp);
            getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null){
                parent.removeView(view);
            }
        }
        else {
            ViewGroup parent = (ViewGroup) view.getParent();
            if (parent != null){
                parent.removeView(view);
            }
        }
        Button button = (Button) view.findViewById(R.id.partsButton);
        final EditText customDescription = (EditText) view.findViewById(R.id.customDescription);
        getDialog().setTitle("Enter item count");
        getDialog().setCanceledOnTouchOutside(false);
        ViewGroup.LayoutParams params = getDialog().getWindow().getAttributes();
        params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        getDialog().getWindow().setAttributes((WindowManager.LayoutParams) params);

        final Tracking tracking = (Tracking) getActivity();
        taskEntity = tracking.activityViewModel.currentTaskEntity;
        if (taskEntity.EnableDescription){
            customDescription.setVisibility(View.VISIBLE);
            if (tracking.activityViewModel.activityEntityGlobal != null && tracking.activityViewModel.activityEntityGlobal.getAndroidId() > -1){
                if (tracking.activityViewModel.activityEntityGlobal.getCustomDescription() != null && tracking.activityViewModel.activityEntityGlobal.getCustomDescription() != ""){
                    customDescription.setText(tracking.activityViewModel.activityEntityGlobal.getCustomDescription());
                }
            }
        }
        final List<ActivityViewModel.MachinePartsAndConsumables> itemList =tracking.activityViewModel.machinePartsAndConsumablesListForMachine;
        final List<MachinePartQuantityEntity> machinePartQuantityEntityList = new ArrayList<>();
        final List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList = new ArrayList<>();

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                InputMethodManager imm = (InputMethodManager)v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                if (listAdapter.lastFocusedEditText != null) {
                    listAdapter.lastFocusedEditText.clearFocus();
                }
                for (int i =0;i<listAdapter.getGroupCount();i++){
                    for (int j =0;j<listAdapter.getChildrenCount(i);j++){
                        String value = listAdapter.listOfGroupAndChildValue.get(i+"--\n"+j);
                        if (value != null){
                            String[] data = value.split("--\n");
                            if (data[0]  != null && data[0]!=""
                                    && !data[0].equals(null) && !data[0].equals("")
                                    && Double.parseDouble(data[0]) > 0) {
                                switch (tracking.activityViewModel.machinePartsConsumablesOrBoth){
                                    case 0:
                                        machinePartQuantityEntityList.add(new MachinePartQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId(),
                                                Integer.parseInt(data[1]),
                                                Double.parseDouble(data[0])));
                                        break;
                                    case 1:
                                        machineConsumablesQuantityEntityList.add(new MachineConsumablesQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId()
                                                , Integer.parseInt(data[1]),
                                                Double.parseDouble(data[0])));
                                        break;
                                    case 2:
                                        if (i == 0) {
                                            machinePartQuantityEntityList.add(new MachinePartQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId(),
                                                    Integer.parseInt(data[1]),
                                                    Double.parseDouble(data[0])));
                                        } else if (i == 1) {
                                            machineConsumablesQuantityEntityList.add(new MachineConsumablesQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId()
                                                    , Integer.parseInt(data[1]),
                                                    Double.parseDouble(data[0])
                                            ));
                                        }
                                        break;
                                }

                            }
                        }
                    }
                }
                String customDescriptionString = null;
                if (taskEntity.EnableDescription && customDescription.getText() != null && customDescription.getText().toString() != null
                && customDescription.getText().toString()!= ""){
                    customDescriptionString = customDescription.getText().toString();
                }
                tracking.activityViewModel.insertMachinePartsAndConsumablesAndStopActivity(tracking,
                        machinePartQuantityEntityList,machineConsumablesQuantityEntityList,customDescriptionString);
                listAdapter.listOfGroupAndChildValue =  new HashMap<String,String>();
                listAdapter.lastFocusedChild = -1;
                listAdapter.lastFocusedGroup = -1;
                if (listAdapter.lastFocusedEditText != null){
                    listAdapter.lastFocusedEditText.setText("0");
                }
                for (int i =0;i<itemList.size();i++){
                    listAdapter.listOfGroupAndChildValue.put(0+"--\n","0");
                }
                dismiss();
            }
        });

        PrepareAllPartsData(itemList,tracking);
        listAdapter = new ExpandableListAdapter(tracking,listDataHeader,listDataChild);
        ExpandableListView expListView = (ExpandableListView) view.findViewById(R.id.lvExp);
        expListView.setAdapter(listAdapter);
        expListView.expandGroup(editTextGroupToAutoFocus);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        Window window = getDialog().getWindow();
        if(window == null) return;
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = 2000;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        window.setAttributes(params);
    }


    public void PrepareAllPartsData(List<ActivityViewModel.MachinePartsAndConsumables> allParts,Tracking tracking){

        List<String> machinePartsName = new ArrayList<>();
        List<String> consumableName = new ArrayList<>();
        for (ActivityViewModel.MachinePartsAndConsumables allpart:
                allParts) {
            if (allpart.getItemType() == 1){
                machinePartsName.add(allpart.itemName+"--\n"+allpart.unitName+"--\n"+allpart.itemId);
            }
            else if (allpart.getItemType() == 2){
                consumableName.add(allpart.itemName+"--\n"+allpart.unitName+"--\n"+allpart.itemId);
            }
        }

        Collections.sort(machinePartsName);
        Collections.sort(consumableName);

        switch (tracking.activityViewModel.machinePartsConsumablesOrBoth){
            case 0:
                listDataHeader.add("Machine Parts");
                listDataChild.put(listDataHeader.get(0),machinePartsName);
                break;
            case 1:
                listDataHeader.add("Consumables");
                listDataChild.put(listDataHeader.get(0),consumableName);
                break;
            case 2:
                listDataHeader.add("Machine Parts");
                listDataHeader.add("Consumables");
                listDataChild.put(listDataHeader.get(0),machinePartsName);
                listDataChild.put(listDataHeader.get(1),consumableName);
                if (machinePartsName.size()<1 && consumableName.size()>0){
                    editTextGroupToAutoFocus = 1;
                }
                break;
        }
    }

    public static class ValueAndPosition{
        public double value;
        public int position;

        public double getValue() {
            return value;
        }

        public void setValue(double value) {
            this.value = value;
        }

        public int getPosition() {
            return position;
        }

        public void setPosition(int position) {
            this.position = position;
        }

        public ValueAndPosition(double value, int position) {
            this.value = value;
            this.position = position;
        }
    }
}
