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
import com.dhds.dhdsTracking.Database.Activity.ClientDAO;
import com.dhds.dhdsTracking.Database.Activity.Database;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.MachineClientEntity;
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

public class ClientViewModel extends AndroidViewModel

{
    private ClientEntity clientclient = new ClientEntity();
    private ClientDAO clientDAO;
    private  LiveData<List<ClientEntity>> allClients;
    private Core core;
    private ClientEntity clientEntity;
    private JsonRequestWrapper jsonRequestWrapper;
    private Database database;

    public ClientViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        clientDAO= database.clientDAO();
        allClients = clientDAO.getAllClients();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }

    public ClientEntity getClient() {
        return clientEntity;
    }

    public void setClient(ClientEntity clientclient) {
        this.clientEntity = clientclient;
    }

    public LiveData<List<ClientEntity>> getAllClients(){
        return allClients;
    }

    public LiveData<ClientEntity> getSingleClient(int id){
        return clientDAO.getClientUsingId(id);
    }

    public void insertClientData(List<ClientEntity> clientEntityList, AppCompatActivity appCompatActivity){
        deleteAndInsertClients(clientEntityList);
    }

    public void deleteAndInsertClients(List<ClientEntity> allClients){
        new DeleteClientAsyncTask(clientDAO,allClients).execute();
    }


    public void refreshClientData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler){
        final AppCompatActivity activity = appCompatActivity;
        final Tracking tracking = (Tracking) activity;
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress + context.getResources().getString(R.string.getAllClients);
        try{
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<ClientEntity> clientEntityList = new ArrayList<ClientEntity>();
                    for (int i =0;i<response.length();i++){
                        ClientEntity clientEntity = new ClientEntity();
                        try {
                            clientEntity.setId(response.getJSONObject(i).getInt("id"));
                            clientEntity.setName(response.getJSONObject(i).getString("name"));
                            clientEntityList.add(clientEntity);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!clientEntityList.isEmpty()){
                        insertClientData(clientEntityList,appCompatActivity);
                    }
                    tracking.workerViewModel.refreshWorkerData(appCompatActivity, errorHandler);
                    // tokenLoginSuccesful(activityEntity);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch client, will continue using offline data", errorHandler);
        }
        catch (Exception e){
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context,"Failed to fetch client, will continue using offline data",Toast.LENGTH_LONG);
        }
    }
    public void callAsync(List<MachineClientEntity> machineClientEntityList,View view){
        new GetMachineClientAsyncTask(clientDAO,machineClientEntityList,view).execute();
    }

    public void setupClientButtonsBasedOnName(View view,String fragmentName,List<ClientEntity> clientEntityList ) {
        LinearLayout leftLinearLayout = (LinearLayout) view.findViewById(R.id.leftLinearLayout);
        LinearLayout rightLinearLayout = (LinearLayout) view.findViewById(R.id.rightLinearLayout);
        leftLinearLayout.removeAllViews();
        rightLinearLayout.removeAllViews();

        int buttonId = -1;
        String buttonName = "";
        final String fragName = fragmentName;

        int i = 0;
        for (ClientEntity client : clientEntityList
        ) {
            if (client != null) {

                buttonId = client.getId();
                buttonName = client.getName();
                ContextThemeWrapper newContext = new ContextThemeWrapper(view.getContext(), R.style.Widget_AppCompat_Button);
                final MaterialButton button = new MaterialButton(newContext);
                button.setBackgroundTintList(ContextCompat.getColorStateList(view.getContext(), R.color.smokeWhite));
                button.setTextColor(ContextCompat.getColorStateList(view.getContext(), R.color.colorPrimary));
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
                if (i % 2 == 0) {
                    leftLinearLayout.addView(innerViewLinearLayout);
                } else {
                    rightLinearLayout.addView(innerViewLinearLayout);
                }
                i++;
            }
        }
    }

    private class GetMachineClientAsyncTask extends AsyncTask<Void,Void,Void>{
        ClientDAO clientDAO;
        List<MachineClientEntity> machineClientEntities;
        View view;
        List<ClientEntity> clientEntities = new ArrayList<>();

        public GetMachineClientAsyncTask(ClientDAO clientDAO, List<MachineClientEntity> machineClientEntities, View view) {
            this.clientDAO = clientDAO;
            this.machineClientEntities = machineClientEntities;
            this.view = view;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            setupClientButtonsBasedOnName(view,"Client",clientEntities);
        }

        @Override
        protected Void doInBackground(Void... voids) {
            for (MachineClientEntity machineClient:machineClientEntities
                 ) {
                ClientEntity client = clientDAO.getSingleClientUsingId(machineClient.getClientId());
                clientEntities.add(client);
            }
            return null;
        }
    }

    private class InsertClientAsyncTask extends AsyncTask<Void,Void,Void>{
        ClientDAO clientDAOsync;
        List<ClientEntity> clientEntities;
        public InsertClientAsyncTask(ClientDAO clientDAO,List<ClientEntity> clientEntityList){
            clientEntities=clientEntityList;
            clientDAOsync = clientDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (ClientEntity client: clientEntities
            ) {
                clientDAOsync.insert(client);
            }
            return null;
        }
    }
    private class DeleteClientAsyncTask extends AsyncTask<Void,Void,Void>{
        ClientDAO clientDAOAsync;
        List<ClientEntity> allClients;
        public DeleteClientAsyncTask(ClientDAO clientDAO,List<ClientEntity> allClientList) {
            clientDAOAsync = clientDAO;
            allClients = allClientList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            clientDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertClientAsyncTask(clientDAO,allClients).execute();

        }
    }

}


