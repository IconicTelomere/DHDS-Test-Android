package com.dhds.dhdsTracking;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.data.ViewModel.WorkerViewModel;
import com.dhds.dhdsTracking.data.model.WorkerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class Worker extends Fragment {
    private static Worker instance;
    private WorkerFragmentListener workerListener;

    public Worker() {
        // Required empty public constructor
    }
    public interface WorkerFragmentListener{
        void onWorkerSelected(int workerId,String workerName);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View view =inflater.inflate(R.layout.fragment_worker, container, false);
        instance = this;
        final WorkerViewModel workerViewModel = new WorkerViewModel(getActivity().getApplication());

        final Core  core = new Core();


        workerViewModel.getAllWorkers().observe(this.getViewLifecycleOwner(), new Observer<List<WorkerEntity>>() {
            @Override
            public void onChanged(List<WorkerEntity> workerEntityList) {
                Set<WorkerEntity> workerEntitySet = new HashSet<WorkerEntity>(workerEntityList);
                workerEntityList.clear();
                workerEntityList = new ArrayList<>(workerEntitySet);
                Collections.sort(workerEntityList, new Comparator<WorkerEntity>() {
                    @Override
                    public int compare(WorkerEntity o1, WorkerEntity o2) {
                        WorkerEntity m1 = (WorkerEntity) o1;
                        WorkerEntity m2 = (WorkerEntity) o2;
                        return Integer.valueOf(m1.getId()).compareTo(m2.getId());
                    }
                });
                workerViewModel.setupWorkerButtonsBasedOnName(view,"Worker",workerEntityList);
            }
        });
        return view;
    }
    public static Worker getInstance(){
        return  instance;
    }
    public void WorkerSelected(View view,int workerId,String workerName){
        workerListener.onWorkerSelected(workerId,workerName);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        workerListener = (WorkerFragmentListener) context;
    }
}