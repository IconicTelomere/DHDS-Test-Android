package com.dhds.dhdsTracking.data.ViewModel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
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
import com.dhds.dhdsTracking.Database.Activity.PartDAO;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.PartEntity;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.ContentValues.TAG;

public class PartViewModel extends AndroidViewModel {
    private PartEntity part = new PartEntity();
    private PartDAO partDAO;
    private LiveData<List<PartEntity>> allParts;
    private Core core;
    private PartEntity partEntity;
    private JsonRequestWrapper jsonRequestWrapper;
    private Database database;

    public PartViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        partDAO = database.partDAO();
        allParts = partDAO.getAllParts();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }

    public PartEntity getPartEntity() {
        return partEntity;
    }

    public void setPartEntity(PartEntity partEntity) {
        this.partEntity = partEntity;
    }

    public LiveData<List<PartEntity>> getAllParts() {
        return allParts;
    }
    public LiveData<PartEntity> getSinglePartUsingIdLiveData(int partId){
        return partDAO.getPartUsingId(partId);
    }



    public LiveData<PartEntity> getSinglePart(int id) {
        return partDAO.getPartUsingId(id);
    }

    public void refreshPartData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler) {
        final AppCompatActivity activity = appCompatActivity;
        final Tracking tracking = (Tracking) activity;
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        final SharedPreferences mprefs = core.getSharedPreferences(context,application.getResources().getString(R.string.tokenSharedprefrences));
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress + context.getResources().getString(R.string.getAllParts);
        RequestQueue queue = Volley.newRequestQueue(context);
        try {
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<PartEntity> partEntityList = new ArrayList<PartEntity>();
                    for (int i = 0; i < response.length(); i++) {
                        PartEntity partEntity = new PartEntity();
                        try {
                            partEntity.setId(response.getJSONObject(i).getInt("id"));
                            partEntity.setName(response.getJSONObject(i).getString("name"));
                            if (response.getJSONObject(i).getString("unitName") != null){
                                partEntity.setUnit(response.getJSONObject(i).getString("unitName"));
                            }
                            partEntityList.add(partEntity);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!partEntityList.isEmpty()) {
                        updatePartData(partEntityList, appCompatActivity);
                    }
                    tracking.ShowRefreshCompleteNotification();
                    // tokenLoginSuccesful(activityEntity);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch part, will continue using offline data", errorHandler);
        } catch (Exception e) {
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context,"Failed to fetch part, will continue using offline data",Toast.LENGTH_LONG);
        }
    }

    public void updatePartData(List<PartEntity> partEntityList, AppCompatActivity appCompatActivity) {
        deleteAndInsertParts(partEntityList);
    }


    public void deleteAndInsertParts(List<PartEntity> allParts) {
        new DeletePartAsyncTask(partDAO, allParts).execute();
    }

    private class InsertPartAsyncTask extends AsyncTask<Void, Void, Void> {
        PartDAO partDAOsync;
        List<PartEntity> partEntities;

        public InsertPartAsyncTask(PartDAO partDAO, List<PartEntity> partEntityList) {
            partEntities = partEntityList;
            partDAOsync = partDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            for (PartEntity part : partEntities
            ) {
                partDAOsync.insert(part);
            }
            return null;
        }
    }

    private class DeletePartAsyncTask extends AsyncTask<Void, Void, Void> {
        PartDAO partDAOAsync;
        List<PartEntity> allParts;

        public DeletePartAsyncTask(PartDAO partDAO, List<PartEntity> allPartList) {
            partDAOAsync = partDAO;
            allParts = allPartList;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            partDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertPartAsyncTask(partDAO, allParts).execute();

        }
    }

}


