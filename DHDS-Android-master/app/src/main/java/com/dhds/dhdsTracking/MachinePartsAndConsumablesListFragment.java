package com.dhds.dhdsTracking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.dhds.dhds.MachinePartsAndConsumableListAdapter;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MachinePartsAndConsumablesListFragment extends DialogFragment {
    GridView gridView;
    List<ActivityViewModel.MachinePartsAndConsumables> machinePartsAndConsumablesList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.machine_part_consumable_gridview,null);
        gridView = view.findViewById(R.id.machinePartConsumableGridView);
        Button button = (Button) view.findViewById(R.id.machineListAndConsumableButton);
        EditText customDescription = (EditText) view.findViewById(R.id.customDescription);


        getDialog().setTitle("Select Parts And Consumables");

        final Tracking tracking = (Tracking) getActivity();
        final List<ActivityViewModel.MachinePartsAndConsumables> machinePartsAndConsumablesList =tracking.activityViewModel.machinePartsAndConsumablesListForMachine;
        final MachinePartsAndConsumableListAdapter machinePartsAndConsumableListAdapter = new MachinePartsAndConsumableListAdapter(view.getContext(),machinePartsAndConsumablesList);
        final List<ValueAndPosition> valueAndPositions = new ArrayList<>();
        final List<MachinePartQuantityEntity> machinePartQuantityEntityList = new ArrayList<>();
        final List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList = new ArrayList<>();
        final TaskEntity taskEntity = tracking.activityViewModel.currentTaskEntity;
        if (taskEntity.EnableDescription){
            customDescription.setVisibility(View.VISIBLE);
        }
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (int i=0;i<machinePartsAndConsumableListAdapter.getCount();i++){
                    ViewGroup gridChild = (ViewGroup) gridView.getChildAt(i);
                    EditText valueEditText = (EditText) gridChild.getChildAt(1);
                    if (valueEditText.getText() != null && valueEditText.getText().toString()!=null && valueEditText.getText().toString().trim() != null){
                        String  value = valueEditText.getText().toString();
                        if (Double.parseDouble(value)>0){
                            if (machinePartsAndConsumablesList.get(i).itemType == 1){
                                //Item type 1 is Machine Parts
                                machinePartQuantityEntityList.add(
                                        new MachinePartQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId(),machinePartsAndConsumablesList.get(i).itemId
                                                ,Double.parseDouble(value))
                                );
                            }
                            else {
                                machineConsumablesQuantityEntityList.add(
                                  new MachineConsumablesQuantityEntity(tracking.activityViewModel.activityEntityGlobal.getAndroidId(),machinePartsAndConsumablesList.get(i).itemId,
                                          Double.parseDouble(value))
                                );
                            }
                    }
                    }
                }
                    dismiss();
                    tracking.activityViewModel.insertMachinePartsAndConsumablesAndStopActivity(tracking,machinePartQuantityEntityList,machineConsumablesQuantityEntityList,null);
            }
        });
        gridView.setAdapter(machinePartsAndConsumableListAdapter);

        return view;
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
