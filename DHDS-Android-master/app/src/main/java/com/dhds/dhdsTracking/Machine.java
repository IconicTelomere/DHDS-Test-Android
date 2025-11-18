package com.dhds.dhdsTracking;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.data.ViewModel.MachineViewModel;
import com.dhds.dhdsTracking.data.model.MachineEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Machine extends Fragment {
    private  static Machine instance;
    private MachineFragmentListener machineListener;
    private Core core;
    View view;
    public Machine() {
        // Required empty public constructor
    }

    public interface MachineFragmentListener{
        void onMachineSelected(int machineId,String machineName);
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view =inflater.inflate(R.layout.fragment_machine, container, false);
        instance =this;

        final MachineViewModel machineViewModel = new MachineViewModel(getActivity().getApplication());


        machineViewModel.getAllMachines().observe(this.getViewLifecycleOwner(), new Observer<List<MachineEntity>>() {
            @Override
            public void onChanged(List<MachineEntity> machineEntityList) {
                core = new Core();
                Set<MachineEntity> machineEntitySet = new HashSet<MachineEntity>(machineEntityList);
                machineEntityList.clear();
                machineEntityList = new ArrayList<>(machineEntitySet);
                Collections.sort(machineEntityList, new Comparator<MachineEntity>() {
                    @Override
                    public int compare(MachineEntity o1, MachineEntity o2) {
                        MachineEntity m1 = (MachineEntity) o1;
                        MachineEntity m2 = (MachineEntity) o2;
                        return Integer.valueOf(m1.getId()).compareTo(m2.getId());
                    }
                });
                machineViewModel.setupMachineButtonsBasedOnName(view,"Machine",machineEntityList);
            }
        });
        return view;
    }


    public static Machine getInstance(){
        return instance;
    }
    public void MachineButtonClicked(View view,int machineId,String machineName){
        //this will call the method where it has been implemented. In our case Tracking activity
        machineListener.onMachineSelected(machineId,machineName);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        //context is activity
        //we are attaching the listener to the ActivityEntity
        super.onAttach(context);
        machineListener = (MachineFragmentListener) context;
    }
}