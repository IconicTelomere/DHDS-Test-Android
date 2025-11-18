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
import com.dhds.dhdsTracking.Database.Activity.MachineConsumablesDAO;
import com.dhds.dhdsTracking.Database.Activity.MachineDAO;
import com.dhds.dhdsTracking.Database.Activity.MachinePartDAO;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.MachineClientEntity;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskEntity;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static android.content.ContentValues.TAG;

public class MachineViewModel extends AndroidViewModel

{
    private MachineDAO machineDAO;
    private MachinePartDAO machinePartDAO;
    private MachineConsumablesDAO machineConsumablesDAO;
    private  LiveData<List<MachineEntity>> allMachines;
    private Database database;
    private Core core;
    private MachineEntity machineEntity;
    public List<MachinePartQuantityEntity> machinePartQuantityEntityList;
    public List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList;
    public JsonRequestWrapper jsonRequestWrapper;
    public MachineViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        machineDAO= database.machineDAO();
        machinePartDAO = database.machinePartDAO();
        machineConsumablesDAO = database.machineConsumablesDAO();
        allMachines = machineDAO.getAllMachines();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }
    public void setMachine(MachineEntity machineEntity){
       this.machineEntity = machineEntity;
    }
    public MachineEntity getMachine(){
        return machineEntity;
    }
    public LiveData<List<MachineEntity>> getAllMachines(){
        return allMachines;
    }


    public LiveData<MachineEntity> getSingleMachine(int id){
        return machineDAO.getMachineUsingId(id);
    }

    public LiveData<List<MachineTaskClientEntity>> getTasksForMachine(int machineId){
        return machineDAO.getTasksUsingMachineID(machineId);
    }
    public LiveData<List<MachineClientEntity>> getClientsForMachine(int machineId){
        return machineDAO.getClientsUsingMachineID(machineId);
    }
    public LiveData<List<MachineClientProductEntity>> getProductsForMachineAndClients(int machineId,int clientId){
        return machineDAO.getClientProductUsingMachineIDAndClientID(machineId,clientId);
    }

    public void deleteAndInsertMachines(List<MachineEntity> allMachines){
        new DeleteMachineAsyncTask(machineDAO,allMachines).execute();
    }

    public void deleteAndInsertMachineTasks(List<MachineTaskClientEntity> allMachineTasks){
        new DeleteMachineTaskAsyncTask(machineDAO,allMachineTasks).execute();
    }
    public void deleteAndInsertMachineClients(List<MachineClientEntity> allMachineClients){
        new DeleteMachineClientAsyncTask(machineDAO,allMachineClients).execute();
    }

    public void deleteAndInsertMachineClientProducts(List<MachineClientProductEntity> allMachineClientProducts){
        new DeleteMachineClientProductAsyncTask(machineDAO,allMachineClientProducts).execute();
    }
    public void deleteAndInsertMachineParts(List<MachinePartEntity> allMachineMachineParts){
        new DeleteMachinePartsAsyncTask(machinePartDAO,allMachineMachineParts).execute();
    }
    public void deleteAndInsertMachineConsumables(List<MachineConsumablesEntity> allMachineConsumables){
        new DeleteMachineConsumablessAsyncTask(machineConsumablesDAO,allMachineConsumables).execute();
    }

    public void refreshMachineData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler){
        final AppCompatActivity activity = appCompatActivity;
        final Tracking tracking = (Tracking) activity;
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress + context.getResources().getString(R.string.getAllMachines);
        try{
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<MachineEntity> machineEntityList = new ArrayList<MachineEntity>();
                    List<MachineTaskClientEntity> machineTaskClientEntityList = new ArrayList<>();
                    List<MachineTaskClientEntity> machineTaskClientEntityListTrimmed = new ArrayList<>();
                    List<MachineClientEntity> machineClientEntityList = new ArrayList<>();
                    List<MachineTaskEntity> machineTaskEntityList = new ArrayList<>();
                    List<MachineClientProductEntity> machineClientProductEntityList = new ArrayList<>();
                    List<MachinePartEntity> machinePartEntityList = new ArrayList<>();
                    List<MachineConsumablesEntity> machineConsumablesEntityList = new ArrayList<>();
                    for (int i =0;i<response.length();i++){
                        MachineEntity machineEntity = new MachineEntity();
                        try {
                            int machineId =response.getJSONObject(i).getInt("id");
                            machineEntity.setId(machineId);
                            machineEntity.setName(response.getJSONObject(i).getString("name"));
                            machineEntityList.add(machineEntity);

                            JSONArray tasksList = response.getJSONObject(i).getJSONArray("task");
                            for (int j=0;j<tasksList.length();j++){
                                MachineTaskClientEntity machineTaskEntity =
                                        new MachineTaskClientEntity(machineId,tasksList
                                                .getJSONObject(j).getInt("id"),0);
                                machineTaskClientEntityList.add(machineTaskEntity);
                                // machineTaskClientEntityListTrimmed.add(machineTaskEntity);
                            }

                            List<Integer> indexesToRemove = new ArrayList<Integer>();

                            JSONArray taskList = response.getJSONObject(i).getJSONArray("machineTaskClients");
                            for (int j=0;j<taskList.length();j++){
                                int machineTaskClientTaskId  =taskList.getJSONObject(j).getInt("taskId");
                                int machineTaskClientClientId = taskList.getJSONObject(j).getInt("clientId");

                                MachineTaskClientEntity machineTaskEntity = new MachineTaskClientEntity(machineId,machineTaskClientTaskId,machineTaskClientClientId);
                                machineTaskClientEntityListTrimmed.add(machineTaskEntity);

                            }


                            JSONArray clientList = response.getJSONObject(i).getJSONArray("client");
                            for (int j=0;j<clientList.length();j++){
                                MachineClientEntity machineClientEntity = new MachineClientEntity(machineId,clientList.getJSONObject(j).getInt("id"));
                                machineClientEntityList.add(machineClientEntity);
                            }

                            JSONArray productClientList = response.getJSONObject(i).getJSONArray("machineClientProducts");
                            for (int k=0;k<productClientList.length();k++){
                                MachineClientProductEntity machineClientProductEntity = new MachineClientProductEntity(machineId,productClientList.getJSONObject(k).getInt("clientId"),
                                        productClientList.getJSONObject(k).getInt("productId"));
                                machineClientProductEntityList.add(machineClientProductEntity);
                            }
                            JSONArray machinePartList = response.getJSONObject(i).getJSONArray("machine_MachineParts");
                            for (int l=0;l<machinePartList.length();l++){
                                MachinePartEntity machinePartEntity = new MachinePartEntity(machineId,
                                        machinePartList.getJSONObject(l).getInt("machinePartId"),
                                        machinePartList.getJSONObject(l).getString("machinePartName"),
                                        machinePartList.getJSONObject(l).getString("unitName"));
                                machinePartEntityList.add(machinePartEntity);
                            }

                            JSONArray machineConsumableList = response.getJSONObject(i).getJSONArray("machineConsumables");
                            for (int l=0;l<machineConsumableList.length();l++){

                                MachineConsumablesEntity machineConsumablesEntity = new MachineConsumablesEntity(machineId,
                                        machineConsumableList.getJSONObject(l).getInt("consumableId"),
                                        machineConsumableList.getJSONObject(l).getString("consumableName"),
                                        machineConsumableList.getJSONObject(l).getString("unitName"));
                                machineConsumablesEntityList.add(machineConsumablesEntity);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!machineEntityList.isEmpty()){
                        updateMachineData(machineEntityList,appCompatActivity);
                        if (!machineTaskClientEntityList.isEmpty()){
                            updateMachineTaskData(machineTaskClientEntityListTrimmed,appCompatActivity);
                        }
                        if (!machineClientEntityList.isEmpty()){
                            updateMachineClientData(machineClientEntityList,appCompatActivity);
                        }
                        if (!machineClientProductEntityList.isEmpty()){
                            updateMachineClientProductData(machineClientProductEntityList,appCompatActivity);
                        }
                        if (!machinePartEntityList.isEmpty()){
                            updateMachinePartsData(machinePartEntityList,appCompatActivity);
                        }
                        if (!machineConsumablesEntityList.isEmpty()){
                            updateMachineConsumablesData(machineConsumablesEntityList,appCompatActivity);
                        }
                    }
                    tracking.clientViewModel.refreshClientData(appCompatActivity, errorHandler);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch machine, will continue using offline data", errorHandler);
        }
        catch (Exception e){
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context,"Failed to fetch machine, will continue using offline data",Toast.LENGTH_LONG);
        }
    }

    public void setupMachineButtonsBasedOnName(View view,String fragmentName,List<MachineEntity> machineEntityList ){
        LinearLayout leftLinearLayout = (LinearLayout) view.findViewById(R.id.leftLinearLayout) ;
        LinearLayout rightLinearLayout = (LinearLayout) view.findViewById(R.id.rightLinearLayout) ;
        leftLinearLayout.removeAllViews();
        rightLinearLayout.removeAllViews();

        int buttonId=-1;
        String buttonName ="";
        final String fragName = fragmentName;

        int i =0;
        for (MachineEntity machine: machineEntityList
        ) {
            if (machine != null){

            buttonId = machine.getId();
            buttonName = machine.getName();
            ContextThemeWrapper newContext = new ContextThemeWrapper(view.getContext(),R.style.Widget_AppCompat_Button);
            final MaterialButton button = new MaterialButton(newContext);
            button.setBackgroundTintList(ContextCompat.getColorStateList(view.getContext(),R.color.smokeWhite));
            button.setTextColor(ContextCompat.getColorStateList(view.getContext(),R.color.colorPrimary));
            final LinearLayout innerViewLinearLayout = new LinearLayout(view.getContext());
            innerViewLinearLayout.setPadding(7,1,8,1);
            //ContextThemeWrapper newContext = new ContextThemeWrapper(view.getContext(),R.style.Widget_MaterialComponents_Button_OutlinedButton);
           // final MaterialButton button = new MaterialButton(newContext);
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
        }            }

    }

    private void updateMachineTasksData(List<MachineTaskEntity> machineTaskEntityList,AppCompatActivity appCompatActivity){
        new DeleteMachineTasksAsyncTask(machineDAO,machineTaskEntityList).execute();
    }

    private void updateMachineData(List<MachineEntity> machineEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachines(machineEntityList);
    }
    private void updateMachineClientData(List<MachineClientEntity> machineClientEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachineClients(machineClientEntityList);
    }

    private void updateMachineTaskData(List<MachineTaskClientEntity> machineTaskEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachineTasks(machineTaskEntityList);
    }
    private void updateMachineClientProductData(List<MachineClientProductEntity> machineClientProductEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachineClientProducts(machineClientProductEntityList);
    }
    private void updateMachinePartsData(List<MachinePartEntity> machinePartEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachineParts(machinePartEntityList);
    }
    private void updateMachineConsumablesData(List<MachineConsumablesEntity> machineConsumablesEntityList,AppCompatActivity appCompatActivity){
        deleteAndInsertMachineConsumables(machineConsumablesEntityList);
    }


    private class InsertMachineAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineEntity> machineEntities;
        public InsertMachineAsyncTask(MachineDAO machineDAO,List<MachineEntity> machineEntityList){
            machineEntities=machineEntityList;
            machineDAOsync = machineDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (MachineEntity machine: machineEntities
            ) {
                machineDAOsync.insert(machine);
            }
            return null;
        }
    }
    private class DeleteMachineAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOAsync;
        List<MachineEntity> allMachines;
        public DeleteMachineAsyncTask(MachineDAO machineDAO,List<MachineEntity> allMachineList) {
            machineDAOAsync = machineDAO;
            allMachines = allMachineList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machineDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineAsyncTask(machineDAO,allMachines).execute();
        }
    }


    private class InsertMachineClientAsyncTask extends  AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineClientEntity> machineClientEntityList;

        public InsertMachineClientAsyncTask(MachineDAO machineDAOsync, List<MachineClientEntity> machineClientEntityList) {
            this.machineDAOsync = machineDAOsync;
            this.machineClientEntityList = machineClientEntityList;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
        }

        @Override
        protected Void doInBackground(Void... voids) {
            for (MachineClientEntity machineClientEntity:machineClientEntityList){
                machineDAO.insertMachineClient(machineClientEntity);
            }
            return null;
        }
    }
    private class InsertMachineTasksAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineTaskEntity> machineTaskEntityList;
        public InsertMachineTasksAsyncTask(MachineDAO machineDAO,List<MachineTaskEntity> machineTaskEntityList){
            this.machineTaskEntityList=machineTaskEntityList;
            machineDAOsync = machineDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (MachineTaskEntity machineTask: machineTaskEntityList
            ) {
                machineDAOsync.insertMachineTasks(machineTask);
            }
            return null;
        }
    }

    private class InsertMachineTaskAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineTaskClientEntity> machineTaskEntityList;
        public InsertMachineTaskAsyncTask(MachineDAO machineDAO,List<MachineTaskClientEntity> machineTaskEntityList){
            this.machineTaskEntityList=machineTaskEntityList;
            machineDAOsync = machineDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (MachineTaskClientEntity machineTask: machineTaskEntityList
            ) {
                machineDAOsync.insertMachineTask(machineTask);
            }
            return null;
        }
    }
    private class DeleteMachineClientAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineClientEntity> machineClientEntityList;

        public DeleteMachineClientAsyncTask(MachineDAO machineDAOsync, List<MachineClientEntity> machineClientEntityList) {
            this.machineDAOsync = machineDAOsync;
            this.machineClientEntityList = machineClientEntityList;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineClientAsyncTask(machineDAO,machineClientEntityList).execute();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            machineDAOsync.truncateMachineClientTable();
            return null;
        }
    }

    private class DeleteMachineTaskAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOAsync;
        List<MachineTaskClientEntity> machineTaskEntityList;
        public DeleteMachineTaskAsyncTask(MachineDAO machineDAO,List<MachineTaskClientEntity> machineTaskEntityList) {
            machineDAOAsync = machineDAO;
            this.machineTaskEntityList = machineTaskEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machineDAOAsync.truncateMachineTaskTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineTaskAsyncTask(machineDAO,machineTaskEntityList).execute();
        }
    }

    private class DeleteMachineTasksAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOAsync;
        List<MachineTaskEntity> machineTaskEntityList;
        public DeleteMachineTasksAsyncTask(MachineDAO machineDAO,List<MachineTaskEntity> machineTaskEntityList) {
            machineDAOAsync = machineDAO;
            this.machineTaskEntityList = machineTaskEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machineDAOAsync.truncateMachineTasksTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineTasksAsyncTask(machineDAO,machineTaskEntityList).execute();
        }
    }

    private class InsertMachineClientProductAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOsync;
        List<MachineClientProductEntity> machineClientProductEntityList;
        public InsertMachineClientProductAsyncTask(MachineDAO machineDAO,List<MachineClientProductEntity> machineClientProductEntityList){
            this.machineClientProductEntityList=machineClientProductEntityList;
            machineDAOsync = machineDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (MachineClientProductEntity machineClientProduct: machineClientProductEntityList
            ) {
                machineDAOsync.insertMachineClientProduct(machineClientProduct);
            }
            return null;
        }
    }
    private class DeleteMachineClientProductAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineDAO machineDAOAsync;
        List<MachineTaskClientEntity> machineTaskEntityList;
        List<MachineClientProductEntity> machineClientProductEntityList;
        public DeleteMachineClientProductAsyncTask(MachineDAO machineDAO,List<MachineClientProductEntity> machineClientProductEntityList) {
            machineDAOAsync = machineDAO;
            this.machineClientProductEntityList = machineClientProductEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machineDAOAsync.truncateMachineClientProduct();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineClientProductAsyncTask(machineDAO,machineClientProductEntityList).execute();
        }
    }
    private class DeleteMachinePartsAsyncTask extends AsyncTask<Void,Void,Void>{
        MachinePartDAO machinePartDAO;
        List<MachinePartEntity> machinePartEntityList;
        public DeleteMachinePartsAsyncTask(MachinePartDAO machinePartDAO,List<MachinePartEntity> machinePartEntityList) {
            this.machinePartDAO = machinePartDAO;
            this.machinePartEntityList = machinePartEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machinePartDAO.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachinePartAsyncTask(machinePartDAO,machinePartEntityList).execute();
        }
    }
    private class InsertMachinePartAsyncTask extends AsyncTask<Void,Void,Void>{
        MachinePartDAO machinePartDAO;
        List<MachinePartEntity> machinePartEntityList;
        public InsertMachinePartAsyncTask(MachinePartDAO machinePartDAO,List<MachinePartEntity> machinePartEntityList){
            this.machinePartDAO = machinePartDAO;
            this.machinePartEntityList = machinePartEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids){
            for (MachinePartEntity machinePartEntity: machinePartEntityList
            ) {
                machinePartDAO.insert(machinePartEntity);
            }
            return null;
        }
    }
    private class DeleteMachineConsumablessAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineConsumablesDAO machineConsumablesDAO;
        List<MachineConsumablesEntity> machineConsumablesEntityList;
        public DeleteMachineConsumablessAsyncTask(MachineConsumablesDAO machineConsumablesDAO,List<MachineConsumablesEntity> machineConsumablesEntityList) {
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.machineConsumablesEntityList = machineConsumablesEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            machineConsumablesDAO.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertMachineConsumablesAsyncTask(machineConsumablesDAO,machineConsumablesEntityList).execute();
        }
    }
    private class InsertMachineConsumablesAsyncTask extends AsyncTask<Void,Void,Void>{
        MachineConsumablesDAO machineConsumablesDAO;
        List<MachineConsumablesEntity> machineConsumablesEntityList;
        public InsertMachineConsumablesAsyncTask(MachineConsumablesDAO machineConsumablesDAO, List<MachineConsumablesEntity> machineConsumablesEntityList){
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.machineConsumablesEntityList = machineConsumablesEntityList;
        }
        @Override
        protected Void doInBackground(Void... voids){
            for (MachineConsumablesEntity machineConsumablesEntity: machineConsumablesEntityList
            ) {
                machineConsumablesDAO.insert(machineConsumablesEntity);
            }
            return null;
        }
    }
}


