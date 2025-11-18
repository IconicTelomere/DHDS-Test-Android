package com.dhds.dhdsTracking;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dhds.dhds.ItemOffSetDecoration;
import com.dhds.dhds.RecyclerViewAdapter;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.model.ActivityEntity;

import java.util.ArrayList;
import java.util.List;

public class Summary extends Fragment {
    private RecyclerView leftrecyclerView;
    private RecyclerView rightrecyclerView;
    private RecyclerViewAdapter leftrecyclerViewAdapter;
    private RecyclerView.LayoutManager leftrecyclerLayoutManager;
    private RecyclerView.LayoutManager rightrecyclerLayoutManager;
    private View instance;
    private Summary instanceSummary;

    public Summary() {
        // Required empty public constructor
    }

    public void test(List<ActivityEntity> activities) {
        List<ActivityEntity> leftActivityEntity = new ArrayList<ActivityEntity>();
        List<ActivityEntity> rightActivityEntity = new ArrayList<ActivityEntity>();
        for (ActivityEntity activityEntity : activities) {
            leftActivityEntity.add(activityEntity);

            if (activityEntity.getAndroidId() % 2 != 0) {
            } else {
                rightActivityEntity.add(activityEntity);
            }
        }
        leftrecyclerViewAdapter.setmActivities(leftActivityEntity, instanceSummary);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_summary, container, false);
        ActivityViewModel activityViewModel = new ActivityViewModel(getActivity().getApplication());
        instanceSummary = this;
        instance = view;
        leftrecyclerView = view.findViewById(R.id.recyclerview);
        leftrecyclerLayoutManager = new GridLayoutManager(view.getContext(),2);
        ItemOffSetDecoration itemDecoration = new ItemOffSetDecoration(this.getContext(),R.dimen.item_offset);
        leftrecyclerView.addItemDecoration(itemDecoration);
        leftrecyclerViewAdapter = new RecyclerViewAdapter(getActivity().getApplication());
        leftrecyclerView.setLayoutManager(leftrecyclerLayoutManager);
        leftrecyclerView.setLayoutManager(leftrecyclerLayoutManager);
        leftrecyclerView.setAdapter(leftrecyclerViewAdapter);


        activityViewModel.getAllOpenActivities().observe(this.getViewLifecycleOwner(), new Observer<List<ActivityEntity>>() {
            @Override
            public void onChanged(List<ActivityEntity> activities) {
                test(activities);
            }
        });
        return view;
    }
}