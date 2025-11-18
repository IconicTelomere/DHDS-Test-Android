package com.dhds.dhdsTracking.data.ViewModel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.dhds.Volley.IJsonRequestErrorHandler;
import com.dhds.Volley.JsonRequestWrapper;
import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.Database.Activity.Database;
import com.dhds.dhdsTracking.Database.Activity.WorkerDAO;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.WorkerEntity;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.ContentValues.TAG;

public class WorkerViewModel extends AndroidViewModel

{
    private WorkerEntity workerworker = new WorkerEntity();
    private WorkerDAO workerDAO;
    private  LiveData<List<WorkerEntity>> allWorkers;
    private Core core;
    private WorkerEntity workerEntity;
    private JsonRequestWrapper jsonRequestWrapper;
    private Database database;

    public WorkerViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        workerDAO= database.workerDAO();
        allWorkers = workerDAO.getAllWorkers();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }

    public WorkerEntity getWorkerEntity() {
        return workerEntity;
    }

    public void setWorkerEntity(WorkerEntity workerEntity) {
        this.workerEntity = workerEntity;
    }

    public LiveData<List<WorkerEntity>> getAllWorkers(){
        return allWorkers;
    }

    public LiveData<WorkerEntity> getSingleWorker(int id){
        return workerDAO.getWorkerUsingId(id);
    }

    public void refreshWorkerData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler){
        final AppCompatActivity activity = appCompatActivity;
        final Tracking tracking = (Tracking) activity;
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        final SharedPreferences mprefs = core.getSharedPreferences(context,application.getResources().getString(R.string.tokenSharedprefrences));
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress + context.getResources().getString(R.string.getAllUsers);
        RequestQueue queue = Volley.newRequestQueue(context);
        try{
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<WorkerEntity> workerEntityList = new ArrayList<WorkerEntity>();
                    for (int i =0;i<response.length();i++){
                        WorkerEntity workerEntity = new WorkerEntity();
                        try {
                            boolean isActive = response.getJSONObject(i).getBoolean("active");

                            if (isActive) {
                                workerEntity.setId(response.getJSONObject(i).getInt("id"));
                                workerEntity.setName(response.getJSONObject(i).getString("name"));
                                workerEntityList.add(workerEntity);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!workerEntityList.isEmpty()){
                        updateWorkerData(workerEntityList,appCompatActivity);
                    }
                    tracking.taskViewModel.refreshTaskData(appCompatActivity, errorHandler);
                    // tokenLoginSuccesful(activityEntity);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch client, will continue using offline data", errorHandler);
        }
        catch (Exception e){
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context,"Failed to fetch worker, will continue using offline data",Toast.LENGTH_LONG);
        }
    }

    public void updateWorkerData(List<WorkerEntity> workerEntityList, AppCompatActivity appCompatActivity){
       deleteAndInsertWorkers(workerEntityList);
    }
    public void setupWorkerButtonsBasedOnName(View view, String fragmentName, List<WorkerEntity> workerEntityList ){
        LinearLayout leftLinearLayout = (LinearLayout) view.findViewById(R.id.leftLinearLayout) ;
        LinearLayout rightLinearLayout = (LinearLayout) view.findViewById(R.id.rightLinearLayout) ;
        leftLinearLayout.removeAllViews();
        rightLinearLayout.removeAllViews();

        int buttonId=-1;
        String buttonName ="";
        final String fragName = fragmentName;

        int i =0;
        for (WorkerEntity worker: workerEntityList
        ) {
            if (worker != null){

            buttonId = worker.getId();
            buttonName = worker.getName();
            ContextThemeWrapper newContext = new ContextThemeWrapper(view.getContext(),R.style.Widget_AppCompat_Button);
            final MaterialButton button = new MaterialButton(newContext);
            button.setBackgroundTintList(ContextCompat.getColorStateList(view.getContext(),R.color.smokeWhite));
            button.setTextColor(ContextCompat.getColorStateList(view.getContext(),R.color.colorPrimary));
                final LinearLayout innerViewLinearLayout = new LinearLayout(view.getContext());
                innerViewLinearLayout.setPadding(7,1,8,1);
                button.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 250));
            button.setId(buttonId);
            button.setText(buttonName);
            final int bId = buttonId;
            final String bName = buttonName;
            final View view2 = view;

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    core.ButtonClicked(view2, bId, fragName, bName);
                }
            });
                innerViewLinearLayout.addView(button);
                if (i%2 == 0){
                leftLinearLayout.addView(innerViewLinearLayout);
            }
            else {
                rightLinearLayout.addView(innerViewLinearLayout);
            }
            i++;
        }
    }            }


    public void deleteAndInsertWorkers(List<WorkerEntity> allWorkers){
        new DeleteWorkerAsyncTask(workerDAO,allWorkers).execute();
    }
    private class InsertWorkerAsyncTask extends AsyncTask<Void,Void,Void>{
        WorkerDAO workerDAOsync;
        List<WorkerEntity> workerEntities;
        public InsertWorkerAsyncTask(WorkerDAO workerDAO,List<WorkerEntity> workerEntityList){
            workerEntities=workerEntityList;
            workerDAOsync = workerDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (WorkerEntity worker: workerEntities
            ) {
                workerDAOsync.insert(worker);
            }
            return null;
        }
    }
    private class DeleteWorkerAsyncTask extends AsyncTask<Void,Void,Void>{
        WorkerDAO workerDAOAsync;
        List<WorkerEntity> allWorkers;
        public DeleteWorkerAsyncTask(WorkerDAO workerDAO,List<WorkerEntity> allWorkerList) {
            workerDAOAsync = workerDAO;
            allWorkers = allWorkerList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            workerDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertWorkerAsyncTask(workerDAO,allWorkers).execute();

        }
    }

}


