package com.dhds.dhds;

import android.app.Application;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;

import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Summary;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.Converter;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.WorkerEntity;

import java.util.List;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.RecyclerViewHolder> {

    private List<ActivityEntity> allOpenActivities;
    private View sharedview;
    private Core core;
    private Application sharedApplication;
    private Summary sharedSummary;

    @NonNull
    @Override
    public RecyclerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.summarylayout,parent,false);
        sharedview = view;
        RecyclerViewHolder rvh = new RecyclerViewHolder(view);
        core= new Core();
        return rvh;
    }

    public RecyclerViewAdapter(Application application) {
        sharedApplication = application;
    }

    public void setmActivities(List<ActivityEntity> activities, Summary summary) {
        sharedSummary = summary;
        allOpenActivities = activities;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull final RecyclerViewHolder holder, int position) {
        {
            final Tracking tracking = (Tracking) sharedview.getContext();
            final ActivityEntity currentActivityEntity = allOpenActivities.get(position);
            final StringBuilder str = new StringBuilder();
            final StringBuilder machineName = new StringBuilder();
            final StringBuilder workerName = new StringBuilder();
            final StringBuilder clientName = new StringBuilder();
            final StringBuilder taskName = new StringBuilder();
            final LiveData<MachineEntity> machine = tracking.machineViewModel.getSingleMachine(currentActivityEntity.getMachineId());
            machine.observe(sharedSummary.getViewLifecycleOwner(), new Observer<MachineEntity>() {

                @Override
                public void onChanged(MachineEntity machineEntity) {
                    if (machineEntity != null) {
                        machineName.setLength(0);
                        machineName.append(machineEntity.getName());
                        holder.mTextView.setText("" + machineName + workerName + clientName + taskName);
                    }
                }
            });
            final LiveData<WorkerEntity> worker = tracking.workerViewModel.getSingleWorker(currentActivityEntity.getWorkerId());
            worker.observe(sharedSummary.getViewLifecycleOwner(), new Observer<WorkerEntity>() {

                @Override
                public void onChanged(WorkerEntity workerEntity) {
                    if (workerEntity != null) {
                        workerName.setLength(0);

                        workerName.append(" > " + workerEntity.getName());
                        holder.mTextView.setText("" + machineName + workerName + clientName + taskName);
                    }
                }
            });
            final LiveData<ClientEntity> client = tracking.clientViewModel.getSingleClient(currentActivityEntity.getClientId());
            client.observe(sharedSummary.getViewLifecycleOwner(), new Observer<ClientEntity>() {

                @Override
                public void onChanged(ClientEntity clientEntity) {
                    if (clientEntity != null) {
                        clientName.setLength(0);

                        clientName.append(" > " + clientEntity.getName());
                        holder.mTextView.setText("" + machineName + workerName + clientName + taskName);
                    }
                }
            });
            final LiveData<TaskEntity> task = tracking.taskViewModel.getSingleTask(currentActivityEntity.getTaskId());
            task.observe(sharedSummary.getViewLifecycleOwner(), new Observer<TaskEntity>() {

                @Override
                public void onChanged(TaskEntity taskEntity) {
                    if (taskEntity != null) {
                        taskName.setLength(0);

                        taskName.append(" > " + taskEntity.getName());
                        holder.mTextView.setText("" + machineName + workerName + clientName + taskName);
                    }
                }
            });
            //String activityDetail = core.getBreadCrumbString(currentActivityEntity).toString();

            // holder.mTextView.setText(activityDetail);
            holder.stopButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // core.stopActivityButtonClicked(sharedview,currentActivityEntity.getId(),sharedApplication,sharedSummary);
                    tracking.activityViewModel.stopActivityButtonClicked(currentActivityEntity.getAndroidId(),sharedview, "Summary", null);
                }
            });
            Converter converter = new Converter();
            final long timerLong = Converter.dateToTimestamp(currentActivityEntity.getStartDateTime());
            holder.chronometer.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() {
                @Override
                public void onChronometerTick(Chronometer chronometer) {
                    long time = System.currentTimeMillis() - timerLong;

                    long seconds = (time / 1000) % 60;
                    long minutes = (time / (1000 * 60)) % 60;
                    long hours = (time / (1000 * 60 * 60)) % 24;
                    long days = (time / (1000 * 60 * 60 * 24)) % 365;
                    chronometer.setText(String.format("%02d",days)+ ": " + String.format("%02d",hours) + ": " + String.format("%02d",minutes) +
                            ": " + String.format("%02d",seconds));
                }
            });
            holder.chronometer.setBase(SystemClock.elapsedRealtime() - timerLong);
            holder.chronometer.start();
        }
    }

    @Override
    public int getItemCount() {
        if (allOpenActivities != null){
            return allOpenActivities.size();
        }
        else {
            return 0;
        }
    }


    public static class RecyclerViewHolder extends RecyclerView.ViewHolder{
        public TextView mTextView;
        public Chronometer chronometer;
        public Button stopButton;

        public RecyclerViewHolder(@NonNull View itemView) {
            super(itemView);
            mTextView = itemView.findViewById(R.id.summaryTextBox);
            chronometer = itemView.findViewById(R.id.chronometer);
            stopButton= itemView.findViewById(R.id.stopactivity);
        }
    }
}

