package com.dhds.dhdsTracking;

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
import com.dhds.dhdsTracking.data.model.DeliveringConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class DeliveringProductsListFragment extends DialogFragment {
    GridView gridView;
    ExpandableListView expandableListView;
    View view;
    HashMap<String,List<String>> listDataChild = new HashMap<String,List<String>>();
    List<String> listDataHeader = new ArrayList<String>();
    ExpandableListAdapter listAdapter = null;
    TaskEntity taskEntity;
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
        }
        final List<ActivityViewModel.AllPartsDelivered> itemList =tracking.activityViewModel.allProdctListForMachine;


        final List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityList = new ArrayList<>();
        final List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityList = new ArrayList<>();
        final List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntityList = new ArrayList<>();
        final List<DeliveringProductQuantityEntity> receivedProductQuantityEntityList = new ArrayList<>();


        final List<DeliveringProductQuantityEntity> deliveringProductQuantityEntityList = new ArrayList<>();
        button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                InputMethodManager imm = (InputMethodManager)v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                if (listAdapter.lastFocusedEditText != null){
                    listAdapter.lastFocusedEditText.clearFocus();
                }
                for (int i =0;i<listAdapter.getGroupCount();i++){
                    for (int j =0;j<listAdapter.getChildrenCount(i);j++){
                        String value = listAdapter.listOfGroupAndChildValue.get(i+"--\n"+j);
                        if (value != null){
                            String[] data = value.split("--\n");
                            if (data[0]  != null && data[0]!=""
                                    && !data[0].equals(null) && !data[0].equals("")
                                    && Double.parseDouble(data[0]) > 0)
                                if (i == 1){
                                    deliveringPartQuantityEntityList.add(new DeliveringPartQuantityEntity(Integer.parseInt(data[1]),
                                            Double.parseDouble(data[0]),
                                            tracking.activityViewModel.activityEntityGlobal.getAndroidId()));
                                }
                                else if (i == 0){
                                    deliveringMachinePartQuantityEntityList.add(new DeliveringMachinePartQuantityEntity(Integer.parseInt(data[1]),
                                            Double.parseDouble(data[0]),
                                            tracking.activityViewModel.activityEntityGlobal.getAndroidId()));
                                }
                                else if (i==3){
                                    deliveringProductQuantityEntityList.add(new DeliveringProductQuantityEntity(Integer.parseInt(data[1]),
                                            Double.parseDouble(data[0]),
                                            tracking.activityViewModel.activityEntityGlobal.getAndroidId()));
                                }
                                else {
                                    deliveringConsumablesQuantityEntityList.add(new DeliveringConsumablesQuantityEntity(Integer.parseInt(data[1]),
                                            Double.parseDouble(data[0]),tracking.activityViewModel.activityEntityGlobal.getAndroidId()));
                                }
                        }
                    }
                }
                String customDescriptionString = null;
                if (taskEntity.EnableDescription && customDescription.getText() != null && customDescription.getText().toString() != null
                        && customDescription.getText().toString()!= ""){
                    customDescriptionString = customDescription.getText().toString();
                }
                tracking.activityViewModel.insertDeliveringItemsAndStopActivity(
                        tracking,deliveringProductQuantityEntityList,deliveringPartQuantityEntityList
                        ,deliveringConsumablesQuantityEntityList,deliveringMachinePartQuantityEntityList,customDescriptionString);
                listAdapter.listOfGroupAndChildValue =  new HashMap<String,String>();
                listAdapter.lastFocusedChild = -1;
                listAdapter.lastFocusedGroup = -1;
                if (listAdapter.lastFocusedEditText != null){
                    listAdapter.lastFocusedEditText.setText("0");
                }
                for (int i =0;i<itemList.size();i++){
                    listAdapter.listOfGroupAndChildValue.put(0+"--\n","0");
                    listAdapter.listOfGroupAndChildValuePerActivity.put(listAdapter.activityId,listAdapter.listOfGroupAndChildValue);
                }
                    dismiss();
            }
        });

        PrepareAllPartsData(itemList);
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

    public void PrepareAllPartsData(List<ActivityViewModel.AllPartsDelivered> allPartToDeliver){
        listDataHeader.add("Machine Parts");
        listDataHeader.add("Parts");
        listDataHeader.add("Consumables");
        listDataHeader.add("Products");
        List<String> machinePartsName = new ArrayList<>();
        List<String> partName = new ArrayList<>();
        List<String> consumableName = new ArrayList<>();
        List<String> productName = new ArrayList<>();
        for (ActivityViewModel.AllPartsDelivered allpart:
                allPartToDeliver) {
            if (allpart.partType == 1){
                machinePartsName.add(allpart.partName+"--\n"+allpart.unitName+"--\n"+allpart.partId);
            }
            else if (allpart.partType == 2){
                partName.add(allpart.partName+"--\n"+allpart.unitName+"--\n"+allpart.partId);
            }
            else if (allpart.partType == 3){
                consumableName.add(allpart.partName+"--\n"+allpart.unitName+"--\n"+allpart.partId);
            }
            else{
                productName.add(allpart.partName+"--\n"+allpart.unitName+"--\n"+allpart.partId);
            }
        }

        Collections.sort(machinePartsName);
        Collections.sort(partName);
        Collections.sort(productName);
        Collections.sort(consumableName);

        if (machinePartsName.size()<0){
            if (partName.size()<0){
                if (consumableName.size()<0){
                    if (productName.size()>0){
                        editTextGroupToAutoFocus = 3;
                    }
                }
                else {
                    editTextGroupToAutoFocus = 2;
                }
            }
            else{
                editTextGroupToAutoFocus = 1;
            }
        }
        listDataChild.put(listDataHeader.get(0),machinePartsName);
        listDataChild.put(listDataHeader.get(1),partName);
        listDataChild.put(listDataHeader.get(2),consumableName);
        listDataChild.put(listDataHeader.get(3),productName);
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
