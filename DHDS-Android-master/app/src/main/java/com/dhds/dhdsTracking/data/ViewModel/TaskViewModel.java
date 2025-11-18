package com.dhds.dhdsTracking.data.ViewModel;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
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
import com.dhds.dhdsTracking.Database.Activity.ActivityDAO;
import com.dhds.dhdsTracking.Database.Activity.Database;
import com.dhds.dhdsTracking.Database.Activity.MachineDAO;
import com.dhds.dhdsTracking.Database.Activity.ProductDAO;
import com.dhds.dhdsTracking.Database.Activity.TaskDAO;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Task;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.Converter;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.TaskScheduleEntity;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.ContentValues.TAG;

public class TaskViewModel extends AndroidViewModel

{
    private TaskDAO taskDAO;
    private ProductDAO productDAO;
    private ActivityDAO activityDAO;
    private MachineDAO machineDAO;
    private  LiveData<List<TaskEntity>> allTasks;
    private Database database;
    private Core core;
    private TaskEntity taskEntity;
    private Task taskFragment;
    private JsonRequestWrapper jsonRequestWrapper;

    private LiveData<List<MachineTaskClientEntity>> machineTasksForMachine;
    private MachineTaskClientEntity machineTaskEntity;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        taskDAO= database.taskDAO();
        productDAO = database.productDAO();
        activityDAO = database.activityDAO();
        allTasks = taskDAO.getAllTasks();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }
    public void setTask(TaskEntity taskEntity){
       this.taskEntity = taskEntity;
    }
    public TaskEntity getTask(){
        return taskEntity;
    }
    public LiveData<List<TaskEntity>> getAllTasks(){
        return allTasks;
    }

    public LiveData<List<MachineTaskClientEntity>> getTasksForMachineWithinSchedule(int machineId,int clientId){
        Date currentDate = new Date();
        long currrentDateInMillis = currentDate.getTime();
        return taskDAO.getTasksForMachine(machineId,currrentDateInMillis,clientId);
    }

    public LiveData<TaskEntity> getSingleTask(int id){
        return taskDAO.getTaskUsingId(id);
    }

    public void deleteAndInsertTasks(List<TaskEntity> allTasks){
        new DeleteTaskAsyncTask(taskDAO,allTasks).execute();
    }

    public void deleteAndInsertTaskSchedule(List<TaskScheduleEntity> allTasksSchedules){
        new DeleteTaskSchedukleAsyncTask(taskDAO,allTasksSchedules).execute();
    }


    public void refreshTaskData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler){
        final AppCompatActivity activity = appCompatActivity;
        final Application application = activity.getApplication();
        final Tracking tracking = (Tracking) activity;
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress+ context.getResources().getString(R.string.getAllTasks);
        RequestQueue queue = Volley.newRequestQueue(context);
        try{
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<TaskEntity> taskEntityList = new ArrayList<TaskEntity>();
                    List<TaskScheduleEntity> taskScheduleEntityList = new ArrayList<TaskScheduleEntity>();
                    for (int i =0;i<response.length();i++){
                        TaskEntity taskEntity = new TaskEntity();
                        try {
                            int taskId =response.getJSONObject(i).getInt("id");
                            taskEntity.setOnGoing(response.getJSONObject(i).getBoolean("onGoing"));
                            taskEntity.setEnableDescription(response.getJSONObject(i).getBoolean("enableDescription"));
                            taskEntity.setId(taskId);
                            taskEntity.setShowMachinePartsModal(response.getJSONObject(i).getBoolean("showMachinePartsModal"));
                            taskEntity.setShowConsumablesModal(response.getJSONObject(i).getBoolean("showConsumablesModal"));
                            taskEntity.setAutoStop(response.getJSONObject(i).getBoolean("autoStop"));
                            taskEntity.setShowInvoiceIdModal(response.getJSONObject(i).getBoolean("showInvoiceIdModal"));
                            taskEntity.setReceivingShipment(response.getJSONObject(i).getBoolean("isReceivingShipmentTask"));
                            taskEntity.setDeliveringShipment(response.getJSONObject(i).getBoolean("isDeliveringShipmentTask"));
                            taskEntity.setShowMachinePartsAndConsumableModal(response.getJSONObject(i).getBoolean("showMachinePartsAndConsumableModal"));
                            taskEntity.setName(response.getJSONObject(i).getString("name"));
                            taskEntity.setShowProductModal(response.getJSONObject(i).getBoolean("showProductModal"));
                            taskEntity.setDescription(response.getJSONObject(i).getString("description"));
                            JSONArray schedules = response.getJSONObject(i).getJSONArray("schedules");
                            for (int j=0;j<schedules.length();j++){
                                Date startDate = new SimpleDateFormat("dd/MM/yyyy").parse(schedules.getJSONObject(j).getString("startDate"));
                                Date endDate = new SimpleDateFormat("dd/MM/yyyy HH:mm").parse(schedules.getJSONObject(j).getString("endDate"));
                                TaskScheduleEntity taskScheduleEntity = new TaskScheduleEntity(taskId,startDate,endDate);
                                taskScheduleEntityList.add(taskScheduleEntity);
                            }
                            taskEntityList.add(taskEntity);

                        } catch (JSONException e) {
                            e.printStackTrace();
                        } catch (ParseException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!taskEntityList.isEmpty()){
                        updateTaskData(taskEntityList,appCompatActivity);
                    }
                    if (!taskScheduleEntityList.isEmpty()){
                        updateTaskScheduleData(taskScheduleEntityList);
                    }
                    tracking.productViewModel.refreshProductData(appCompatActivity, errorHandler);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch task, will continue using offline data", errorHandler);

        } catch (Exception e) {
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context, "Failed to fetch task, will continue using offline data", Toast.LENGTH_LONG);
        }
    }
    public void setupButtons(View view, String fragmentName, List<TaskEntity> taskEntityList)
    {
        new PopulateActiveActivitiesForMachineWorkerAndClient(view,activityDAO,fragmentName,taskEntityList).execute();
    }

    public void setupTaskButtonsBasedOnName(final View view, String fragmentName,
                                            final List<TaskEntity> taskEntityList,
                                            List<ActivityEntity> activeEntityList) {
        LinearLayout leftLinearLayout = (LinearLayout) view.findViewById(R.id.leftLinearLayout);
        LinearLayout rightLinearLayout = (LinearLayout) view.findViewById(R.id.rightLinearLayout);
        leftLinearLayout.removeAllViews();
        rightLinearLayout.removeAllViews();

        final View view2 = view;

        final Tracking tracking = (Tracking) view2.getContext();

        int buttonId = -1;
        String buttonName = "";
        final String fragName = fragmentName;

        int i = 0;
        if (taskEntityList != null) {
            for (TaskEntity task : taskEntityList
            ) {
                if (task != null) {

                    buttonId = task.getId();
                    buttonName = task.getName();
                    ContextThemeWrapper newContext = new ContextThemeWrapper(view.getContext(), R.style.Widget_AppCompat_Button);
                    View ll = LayoutInflater.from(view.getContext()).inflate(R.layout.task_cardview, (ViewGroup) view.getParent(), false);
                    final LinearLayout cardViewLinearLayout = new LinearLayout(ll.getContext());
                    cardViewLinearLayout.setPadding(7, 10, 7, 5);
                    final CardView cardview = ll.findViewById(R.id.cardViewTask);
                    LinearLayout cardInner = new LinearLayout(new ContextThemeWrapper(view.getContext(), R.style.Widget_MaterialComponents_CardView));
                    final MaterialButton button = cardview.findViewById(R.id.button);
                    final ImageView imageView = ll.findViewById(R.id.imageView);
                    if (task.getDescription().isEmpty() || task.getDescription().equals("null")) {
                        imageView.setVisibility(View.INVISIBLE);
                    }
                    Chronometer chronometer = null;
                    button.setId(buttonId);
                    button.setText(buttonName);

                    final int bId = buttonId;
                    final String bName = buttonName;
                    final List<TaskEntity> taskEntityList1 = taskEntityList;
                    boolean isAStopButton = false;
                    imageView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            displayTaskInfo(bId, view);
                        }
                    });


                    if (activeEntityList != null && activeEntityList.size() > 0) {
                        for (final ActivityEntity activityEntity :
                                activeEntityList) {
                            if (activityEntity.getTaskId() == bId) {

                                isAStopButton = true;
                                if (task.isAutoStop()) {
                                    button.setEnabled(false);
                                }
                                button.setBackgroundTintList(ContextCompat.getColorStateList(view.getContext(), R.color.red));
                                button.setTextColor(ContextCompat.getColorStateList(view.getContext(), R.color.white));
                                button.setText("STOP");
                                chronometer = new Chronometer(view.getContext());
                                chronometer.setGravity(Gravity.BOTTOM);
                                final long timerLong = Converter.dateToTimestamp(activityEntity.getStartDateTime());
                                chronometer.setOnChronometerTickListener(new Chronometer.OnChronometerTickListener() {
                                    @Override
                                    public void onChronometerTick(Chronometer chronometer) {
                                        long time = System.currentTimeMillis() - timerLong;
                                        long seconds = (time / 1000) % 60;
                                        long minutes = (time / (1000 * 60)) % 60;
                                        long hours = (time / (1000 * 60 * 60)) % 24;
                                        long days = (time / (1000 * 60 * 60 * 24)) % 365;
                                        chronometer.setText(String.format("%02d", days) + ": " + String.format("%02d", hours) + ": " + String.format("%02d", minutes) +
                                                ": " + String.format("%02d", seconds));
                                    }
                                });
                                chronometer.setTextSize(25);
                                chronometer.setBase(SystemClock.elapsedRealtime() - timerLong);
                                chronometer.start();
                                button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        tracking.clickedTaskId = -1;
                                        Button button = (Button) v;
                                        int taskIdClicked = button.getId();
                                        String taskName = button.getText().toString();
                                        TaskEntity taskEntity = new TaskEntity(taskIdClicked, taskName);
                                        tracking.taskViewModel.setTask(taskEntity);
                                        tracking.activityViewModel.stopActivityButtonClicked(activityEntity.getAndroidId(),
                                                view2, fragName, taskEntityList);
                                    }
                                });

                                if (tracking.clickedTaskId != -1) {
                                    tracking.taskViewModel.setTask(task);
                                    tracking.activityViewModel.viewGlobal = view2;
                                    tracking.activityViewModel.currentTaskEntity = task;
                                }
                                break;
                            }
                        }
                    }
                    if (!isAStopButton) {
                        button.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                tracking.clickedTaskId = bId;
                                core.ButtonClicked(view2, bId, fragName, bName);
                            }
                        });
                    }
                    if (i % 2 == 0) {
                        cardview.addView(cardInner);
                        if (chronometer != null) {
                            cardview.addView(chronometer);
                        }
                        cardViewLinearLayout.addView(cardview);
                        leftLinearLayout.addView(cardViewLinearLayout);
                    } else {
                        cardview.addView(cardInner);
                        if (chronometer != null) {
                            cardview.addView(chronometer);
                        }
                        cardViewLinearLayout.addView(cardview);
                        rightLinearLayout.addView(cardViewLinearLayout);
                    }
                    i++;
                }
            }
        }
    }

    public void showDescriptionDialog(String description,View view){
        AlertDialog.Builder builder= new AlertDialog.Builder(view.getContext());
        builder.setTitle("Description");
        builder.setMessage(description);
        builder.setPositiveButton("Dismiss", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }
    private void displayTaskInfo(int taskId,View view){
        new PopulateDescriptionForTask(view,taskDAO,taskId).execute();
    }

    private void updateTaskData(List<TaskEntity> taskEntityList, AppCompatActivity appCompatActivity) {
        deleteAndInsertTasks(taskEntityList);
    }
    private void updateTaskScheduleData(List<TaskScheduleEntity> taskScheduleEntityList){
        deleteAndInsertTaskSchedule(taskScheduleEntityList);
    }

    public void callAsync(List<MachineTaskClientEntity> machineTaskEntityList, View view) {
        new GetMachineTasksAsyncTask(taskDAO, machineTaskEntityList, view).execute();
    }

    private class GetMachineTasksAsyncTask extends AsyncTask<Void, Void, Void> {
        TaskDAO taskDAOSync;
        List<MachineTaskClientEntity> machineTaskEntities;
        View view;
        List<TaskEntity> taskEntities = new ArrayList<>();

        @Override
        protected Void doInBackground(Void... voids) {
            for (MachineTaskClientEntity machineTask : machineTaskEntities
            ) {
                TaskEntity task = taskDAOSync.getSingleTaskUsingId(machineTask.getTaskId());
                taskEntities.add(task);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            PopulateButton(taskEntities,view);
        }

        public GetMachineTasksAsyncTask(TaskDAO taskDAOSync, List<MachineTaskClientEntity> machineTaskEntities,View view) {
            this.taskDAOSync = taskDAOSync;
            this.machineTaskEntities = machineTaskEntities;
            this.view = view;
        }
    }


    private void PopulateButton(List<TaskEntity> taskList,View view){
        setupButtons(view,"Task",taskList);
    }

    private class InsertTaskAsyncTask extends AsyncTask<Void,Void,Void>{
        TaskDAO taskDAOsync;
        List<TaskEntity> taskEntities;
        public InsertTaskAsyncTask(TaskDAO taskDAO,List<TaskEntity> taskEntityList){
            taskEntities=taskEntityList;
            taskDAOsync = taskDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (TaskEntity task: taskEntities
            ) {
                taskDAOsync.insert(task);
            }
            return null;
        }
    }

    private class InsertTaskScheduleAsyncTask extends AsyncTask<Void,Void,Void>{
        TaskDAO taskDAOsync;
        List<TaskScheduleEntity> taskScheduleEntities;
        public InsertTaskScheduleAsyncTask(TaskDAO taskDAO,List<TaskScheduleEntity> taskScheduleEntityList){
            taskScheduleEntities=taskScheduleEntityList;
            taskDAOsync = taskDAO;}
        @Override
        protected Void doInBackground(Void... voids){
            for (TaskScheduleEntity taskScheduleEntity: taskScheduleEntities
            ) {
                taskDAOsync.insert(taskScheduleEntity);
            }
            return null;
        }
    }

    private class DeleteTaskSchedukleAsyncTask extends AsyncTask<Void,Void,Void>{
        TaskDAO taskDAOAsync;
        List<TaskScheduleEntity> allTaskSchedules;
        public DeleteTaskSchedukleAsyncTask(TaskDAO taskDAO,List<TaskScheduleEntity> allTaskSchedules) {
            taskDAOAsync = taskDAO;
            this.allTaskSchedules = allTaskSchedules;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            taskDAOAsync.truncateTaskScheduleTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertTaskScheduleAsyncTask(taskDAO,allTaskSchedules).execute();
        }
    }



    private class DeleteTaskAsyncTask extends AsyncTask<Void,Void,Void>{
        TaskDAO taskDAOAsync;
        List<TaskEntity> allTasks;
        public DeleteTaskAsyncTask(TaskDAO taskDAO,List<TaskEntity> allTaskList) {
            taskDAOAsync = taskDAO;
            allTasks = allTaskList;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            taskDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertTaskAsyncTask(taskDAO,allTasks).execute();
        }
    }
    public void populateProductRadioButtonsIfRequired(int machineId, int clientId,int taskID,
                                       String taskName,Task taskFragment){
        new ShowProductModalIfRequired(taskDAO,machineId,clientId,taskID,taskName,taskFragment,productDAO).execute();
    }

    public class ShowProductModalIfRequired extends AsyncTask<Void,Void,Void>{
        TaskDAO taskDAOAsync;
        TaskEntity taskEntity;
        int machineId;
        int clientId;
        int taskId;
        String taskName;
        Task taskFragment;
        ProductDAO productDAO;
        boolean showProductModal;
        public ShowProductModalIfRequired(TaskDAO taskDAOAsync, int machineId,
                                          int clientId, int taskId,
                                          String taskName, Task taskFragment, ProductDAO productDAO) {
            this.taskDAOAsync = taskDAOAsync;
            this.machineId = machineId;
            this.clientId = clientId;
            this.taskId = taskId;
            this.taskName = taskName;
            this.taskFragment = taskFragment;
            this.productDAO = productDAO;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            showProductModal = taskDAOAsync.showProductModal(taskId);
            taskEntity = taskDAOAsync.getSingleTaskUsingId(taskId);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (showProductModal){
                new PopulateProductListAsyncTask(productDAO,machineId,clientId,taskFragment,taskId,
                        taskName,taskDAOAsync).execute();
            }
            else {
                if (taskEntity.isShowInvoiceIdModal()){
                    taskFragment.showInvoiceIDDialog(taskId,taskName,-1,null);
                }
                else {
                    taskFragment.productSelected(-1,null,taskId,taskName,null);
                }
            }
        }
    }



    private class PopulateProductListAsyncTask extends AsyncTask<Void,Void,Void>{
        ProductDAO productDAO;
        TaskDAO taskDAO;
        int machineId;
        int clientId;
        int taskId;
        String taskName;
        Task taskFragment;
        List<MachineClientProductEntity> machineClientProductEntityList;

        public PopulateProductListAsyncTask(ProductDAO productDAO, int machineId,
                                            int clientId,Task taskFragment,
                                            int taskId,String taskName,
                                            TaskDAO taskDAO) {
            this.productDAO = productDAO;
            this.machineId = machineId;
            this.clientId = clientId;
            this.taskFragment = taskFragment;
            this.taskId  = taskId;
            this.taskName = taskName;
            this.taskDAO = taskDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            machineClientProductEntityList = productDAO.getMachineClientProductUsingIdList(machineId,clientId);
            taskEntity = taskDAO.getSingleTaskUsingId(taskId);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (machineClientProductEntityList != null && machineClientProductEntityList.size()>1){
                new PopulateProductOptionsAsyncTask(productDAO,machineId,clientId,taskFragment,machineClientProductEntityList,taskId,taskName).execute();
            }
            else if( machineClientProductEntityList != null && machineClientProductEntityList.size() == 1){
                new GetProductNameAndRedirect(productDAO,machineClientProductEntityList.get(0).getProductId(),taskId,taskName,taskFragment,taskDAO).execute();
            }
            else {
                if (taskEntity.isShowInvoiceIdModal()){
                    taskFragment.showInvoiceIDDialog(taskId,taskName,-1,null);
                }
                else {
                    taskFragment.productSelected(-1,null,taskId,taskName,null);
                }
            }
        }
    }

    private class GetProductNameAndRedirect extends AsyncTask<Void,Void,Void>{
        ProductDAO productDAO;
        int productId;
        int taskId;
        String taskName;
        Task taskFragment;
        TaskEntity taskEntity;
        ProductEntity productEntity;
        TaskDAO taskDAO;
        public GetProductNameAndRedirect(ProductDAO productDAO,
                                         int productId, int taskId,
                                         String taskName,Task taskFragment,
                                         TaskDAO taskDAO) {
            this.productDAO = productDAO;
            this.productId = productId;
            this.taskId = taskId;
            this.taskName = taskName;
            this.taskFragment = taskFragment;
            this.taskDAO = taskDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
             productEntity = productDAO.getSingleProductUsingId(productId);
             taskEntity = taskDAO.getSingleTaskUsingId(taskId);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (taskEntity.isShowInvoiceIdModal()){
                taskFragment.showInvoiceIDDialog(taskId,taskName,productId,productEntity.getName());
            }
            else{
                taskFragment.productSelected(productId,productEntity.getName(),taskId,taskName,null);
            }
        }
    }

    private class PopulateProductOptionsAsyncTask extends AsyncTask<Void,Void,Void>{
        ProductDAO productDAO;
        int machineId;
        int clientId;
        int taskId;
        String taskName;
        Task taskFragment;
        List<MachineClientProductEntity> machineClientProductEntityList;
        List<Integer> prodID;
        List<String> prodName;

        public PopulateProductOptionsAsyncTask(ProductDAO productDAO, int machineId, int clientId,
                                               Task taskFragment,List<MachineClientProductEntity> machineClientProductEntityList,int taskId,String taskName) {
            this.productDAO = productDAO;
            this.machineId = machineId;
            this.clientId = clientId;
            this.taskFragment = taskFragment;
            this.machineClientProductEntityList = machineClientProductEntityList;
            this.taskId  = taskId;
            this.taskName = taskName;
            prodID = new ArrayList<>();
            prodName = new ArrayList<>();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            for (MachineClientProductEntity clientProd: machineClientProductEntityList                 )
            {
                ProductEntity prod = productDAO.getSingleProductUsingId(clientProd.getProductId());
                prodID.add(prod.getId());
                prodName.add(prod.getName());
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            taskFragment.showProductsDialog(prodID,prodName,taskId,taskName);
        }
    }






    private class PopulateDescriptionForTask extends AsyncTask<Void,Void,Void>{
        View view;
        TaskDAO taskDAO;
        String description;
        TaskEntity taskEntity;
        int taskId;

        public PopulateDescriptionForTask(View view, TaskDAO taskDAO, int taskId) {
            this.view = view;
            this.taskDAO = taskDAO;
            this.taskId = taskId;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (taskEntity.getDescription() != "" && taskEntity.getDescription() != null && !taskEntity.getDescription().equals("null")){
                showDescriptionDialog(taskEntity.getDescription(),view);
            }
        }

        @Override
        protected Void doInBackground(Void... voids) {
            taskEntity = taskDAO.getSingleTaskUsingId(taskId);
            return null;
        }
    }

    private class PopulateActiveActivitiesForMachineWorkerAndClient extends AsyncTask<Void,Void,Void>{
        View view;
        ActivityDAO activityDAO;
        String fragmentName;
        List<TaskEntity> taskEntityList;
        List<ActivityEntity> activityEntityList;

        public PopulateActiveActivitiesForMachineWorkerAndClient(View view, ActivityDAO activityDAO, String fragmentName, List<TaskEntity> taskEntityList) {
            this.view = view;
            this.activityDAO = activityDAO;
            this.fragmentName = fragmentName;
            this.taskEntityList = taskEntityList;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            final Tracking tracking = (Tracking) view.getContext();
            if(tracking.clientViewModel.getClient() != null){
                activityEntityList = activityDAO.getActivityForCurrentMachineWorkerAndClient(tracking.machineViewModel.getMachine().getId(),tracking.workerViewModel.getWorkerEntity().getId(),
                        tracking.clientViewModel.getClient().getId());
            }
            else {
                activityEntityList = null;
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            setupTaskButtonsBasedOnName(view,fragmentName,taskEntityList,activityEntityList);
        }
    }



}


