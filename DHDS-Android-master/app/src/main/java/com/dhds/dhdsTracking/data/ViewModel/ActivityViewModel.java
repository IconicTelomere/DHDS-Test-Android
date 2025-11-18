package com.dhds.dhdsTracking.data.ViewModel;

import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.text.InputType;
import android.text.Layout;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.loader.content.AsyncTaskLoader;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.dhds.Volley.JsonRequestWrapper;
import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.Database.Activity.ActivityDAO;
import com.dhds.dhdsTracking.Database.Activity.ClientDAO;
import com.dhds.dhdsTracking.Database.Activity.Database;
import com.dhds.dhdsTracking.Database.Activity.MachineConsumablesDAO;
import com.dhds.dhdsTracking.Database.Activity.MachineDAO;
import com.dhds.dhdsTracking.Database.Activity.MachinePartDAO;
import com.dhds.dhdsTracking.Database.Activity.PartDAO;
import com.dhds.dhdsTracking.Database.Activity.ProductDAO;
import com.dhds.dhdsTracking.Database.Activity.TaskDAO;
import com.dhds.dhdsTracking.Database.Activity.WorkerDAO;
import com.dhds.dhdsTracking.DeliveringProductsListFragment;
import com.dhds.dhdsTracking.MachinePartsAndConsumableExpandableListFragment;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.ReceivingPartsListFragment;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.DeliveringConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.DeliveringProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;
import com.dhds.dhdsTracking.data.model.ReceivedConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedMachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedPartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ReceivedProductQuantityEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.WorkerEntity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.ContentValues.TAG;
import static android.os.Parcelable.PARCELABLE_WRITE_RETURN_VALUE;

public class ActivityViewModel extends AndroidViewModel {
    public ActivityEntity currentActivityEntity = new ActivityEntity();
    private Database database;
    private ActivityDAO activityDAO;
    private TaskDAO taskDAO;
    private MachinePartDAO machinePartDAO;
    private PartDAO partDAO;
    private ProductDAO productDAO;
    private MachineConsumablesDAO machineConsumablesDAO;
    private LiveData<List<ActivityEntity>> allOpenActivities;
    public List<MachinePartsAndConsumables> machinePartsAndConsumablesListForMachine;
    public TaskEntity currentTaskEntity;
    public List<AllPartsReceived> allPartListForMachine;
    public List<AllPartsDelivered> allProdctListForMachine;
    private boolean isActivityStopped = false;
    private Tracking tracking;
    public   ActivityEntity activityEntityGlobal;
    public List<TaskEntity> taskEntityListGlobal;
    public String fragmentNameGlobal;
    public View viewGlobal;
    public int machinePartsConsumablesOrBoth = 2;
    private JsonRequestWrapper jsonRequestWrapper;
    //MachinePartsOnly =0
    //ConsumablesOnly =1
    //Both =2
    public static  HashMap<String,String> listOfGroupAndChildValue = new HashMap<>();

    public ActivityViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        activityDAO = database.activityDAO();
        partDAO = database.partDAO();
        machinePartDAO = database.machinePartDAO();
        taskDAO = database.taskDAO();
        allOpenActivities = activityDAO.getAllOpenActivities();
        productDAO = database.productDAO();
        jsonRequestWrapper =new JsonRequestWrapper();
    }

    public void start(ActivityEntity activityEntity, Tracking tracking) {
        this.tracking = tracking;
        new StartActivityAsyncTask(activityDAO).execute(activityEntity);
    }

    public void resetActivity() {
        currentActivityEntity = new ActivityEntity();
    }

    public void stop(ActivityEntity activityEntity, Tracking tracking) {
        this.tracking = tracking;
        WorkerDAO workerDAO = database.workerDAO();
        ClientDAO clientDAO = database.clientDAO();
        MachineDAO machineDAO = database.machineDAO();
        TaskDAO taskDAO = database.taskDAO();
        ProductDAO productDAO = database.productDAO();

        new StopActivityAsyncTask(activityDAO, workerDAO, clientDAO, machineDAO, taskDAO, productDAO).execute(activityEntity);
    }

    public LiveData<ActivityEntity> getSingleActivity(int id) {
        return activityDAO.getActivityUsingId(id);
    }

    public LiveData<List<MachinePartsAndConsumables>> getAllMachinePartsAndConsumablesForMachine(int machineId) {
        return machinePartDAO.getMachinePartConsumableLiveData(machineId);
    }

    public LiveData<List<MachinePartsAndConsumables>> getAllMachinePartsForMachine(int machineId) {
        return machinePartDAO.getMachinePartForMachine(machineId);
    }
    public LiveData<List<MachinePartsAndConsumables>> getAllConsumablesForMachine(int machineId) {
        return machinePartDAO.getConsumablesForMachine(machineId);
    }
    public LiveData<List<ActivityEntity>> getAllOpenActivities() {
        return allOpenActivities;
    }

    public void setActivityViewModel(ActivityEntity activityEntity) {
        currentActivityEntity = activityEntity;
    }

    public ActivityEntity getCurrentActivityEntity() {
        return currentActivityEntity;
    }

    public void stopActivityButtonClicked(int buttonId, final View view,
                                          final String fragmentName,
                                          final List<TaskEntity> taskEntityList) {
        final Tracking tracking = (Tracking) view.getContext();
        this.tracking = tracking;
        final TaskViewModel taskViewModel = new TaskViewModel(tracking.getApplication());
        final ProductViewModel productViewModel = tracking.productViewModel;

        final LiveData<ActivityEntity> activityLiveData = getSingleActivity(buttonId);
        activityLiveData.observeForever(new Observer<ActivityEntity>() {
            @Override
            public void onChanged(final ActivityEntity activityEntity) {
                final Observer observer = this;

                if (activityEntity != null && activityEntity.getProductId() != -1) {
                    final LiveData<ProductEntity> productEntityLiveData = productViewModel.getSingleProductUsingIdLiveData(activityEntity.getProductId());
                    productEntityLiveData.observeForever(new Observer<ProductEntity>() {
                        @Override
                        public void onChanged(ProductEntity productEntity) {
                            LayoutInflater inflater = tracking.getLayoutInflater();

                            final Observer productObserver = this;
                            final AlertDialog.Builder builder = new AlertDialog.Builder(view.getContext());
                            builder.setTitle("Enter the number of Products produced");

                            final LinearLayout upperLayout = new LinearLayout(view.getContext());
                            LinearLayout.LayoutParams params =  new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT);
                            upperLayout.setLayoutParams(params);
                            upperLayout.setOrientation(LinearLayout.VERTICAL);

                            LinearLayout layout = new LinearLayout(view.getContext());
                            layout.setLayoutParams(params);
                            layout.setOrientation(LinearLayout.HORIZONTAL);

                            TextView unitProduct = new TextView(view.getContext());
                            unitProduct.setText(productEntity.getUnit());
                            final EditText productCountText = new EditText(view.getContext());
                            productCountText.setInputType(InputType.TYPE_CLASS_NUMBER);
                            productCountText.setHint("Number of Products produced ");
                            productCountText.setText("");
                            productCountText.requestFocus();
                            InputMethodManager imm = (InputMethodManager) view.getContext().getSystemService(view.getContext().INPUT_METHOD_SERVICE);
                            imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
                            layout.addView(productCountText);
                            layout.addView(unitProduct);
                            upperLayout.addView(layout);
                            final EditText customDescription = new EditText(view.getContext());
                            customDescription.setHint("Task Description");

                            final LiveData<TaskEntity> tasksFromId = tracking.taskViewModel.getSingleTask(activityEntity.getTaskId());
                            tasksFromId.observeForever(new Observer<TaskEntity>() {
                                                          @Override
                                                          public void onChanged(TaskEntity taskEntity) {
                                                              tasksFromId.removeObserver(this);
                                                              final Observer taskObserver = this;
                                                              if (taskEntity.EnableDescription){
                                                                             upperLayout.addView(customDescription);
                                                              }
                                                              tasksFromId.removeObserver(taskObserver);
                                                          }
                            }
                                                              );

                            builder.setView(upperLayout);
                            builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                }
                            });
                            builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    if (productCountText.getText() != null && productCountText.getText().toString() != null &&
                                            productCountText.getText().toString().trim() != null) {
                                        if (productCountText.getText().toString().trim().length() > 0) {
                                            activityEntity.setCountOfProduct(Double.parseDouble(productCountText.getText().toString()));
                                        } else {
                                            activityEntity.setCountOfProduct(Double.parseDouble("0"));
                                        }
                                    }
                                    {if (customDescription.getText() != null && customDescription.getText().toString()!= null &&
                                    customDescription.getText().toString().trim() != null){
                                        activityEntity.setCustomDescription(customDescription.getText().toString());
                                    }
                                    }
                                    final LiveData<TaskEntity> taskFromId = tracking.taskViewModel.getSingleTask(activityEntity.getTaskId());
                                    taskFromId.observeForever(new Observer<TaskEntity>() {
                                        @Override
                                        public void onChanged(TaskEntity taskEntity) {
                                            taskFromId.removeObserver(this);
                                            final Observer taskObserver = this;
                                            if (taskEntity != null &&
                                                    taskEntity.isShowMachinePartsAndConsumableModal() == true){

                                                activityEntityGlobal = activityEntity;
                                                fragmentNameGlobal = fragmentName;
                                                taskEntityListGlobal = taskEntityList;
                                                currentTaskEntity = taskEntity;
                                                viewGlobal = view;
                                                if (taskEntity.showMachinePartsAndConsumableModal){
                                                    ShowMachinePartsAndConsumbales(taskEntity);
                                                }
                                                else if (taskEntity != null && taskEntity.EnableDescription){
                                                    activityEntityGlobal = activityEntity;
                                                    fragmentNameGlobal = fragmentName;
                                                    taskEntityListGlobal = taskEntityList;
                                                    viewGlobal = view;
                                                    currentTaskEntity = taskEntity;
                                                    showModalForCustomDescription(tracking);
                                                }
                                                else{
                                                    tracking.activityViewModel.insertMachinePartsAndConsumablesAndStopActivity(tracking,null,null,null);
                                                }
                                            }
                                            else {
                                                productEntityLiveData.removeObserver(productObserver);
                                                activityLiveData.removeObserver(observer);
                                                taskFromId.removeObserver(taskObserver);
                                                ActivityEntity newActivityEntity = new ActivityEntity();
                                                if (activityEntity != null) {
                                                    newActivityEntity.setMachineId(activityEntity.getMachineId());
                                                    newActivityEntity.setWorkerId(activityEntity.getWorkerId());
                                                    newActivityEntity.setClientId(activityEntity.getClientId());
                                                    activityLiveData.removeObserver(observer);
                                                    new RefreshActivityAndStop(activityEntity,tracking).execute();
                                                    //activityEntity.setEndDateTime(Calendar.getInstance().getTime());
                                                    //stop(activityEntity, tracking);
                                                    setActivityViewModel(newActivityEntity);
                                                }
                                                tracking.taskViewModel.setTask(null);
                                                tracking.refreshTaskButtons();
                                                taskFromId.removeObserver(taskObserver);

                                                switch (fragmentName) {
                                                    case "Task":
                                                        taskViewModel.setupButtons(view, fragmentName, taskEntityList);
                                                        return;
                                                    default:
                                                        return;
                                                }
                                            }
                                            taskFromId.removeObserver(taskObserver);
                                        }
                                    });
                                }
                            });
                            builder.show();

                            productEntityLiveData.removeObserver(this);
                        }
                    }

                    );

                } else {
                    final LiveData<TaskEntity> taskFromIdWithoutProduct = tracking.taskViewModel.getSingleTask(activityEntity.getTaskId());
                    taskFromIdWithoutProduct.observeForever(new Observer<TaskEntity>() {
                        //HERE for description
                        @Override
                        public void onChanged(TaskEntity taskEntity) {
                            if (taskEntity != null && taskEntity.isShowMachinePartsAndConsumableModal() == true) {

                                activityEntityGlobal = activityEntity;
                                fragmentNameGlobal = fragmentName;
                                taskEntityListGlobal = taskEntityList;
                                viewGlobal = view;
                                if (taskEntity.showMachinePartsAndConsumableModal) {
                                    currentTaskEntity = taskEntity;
                                    ShowMachinePartsAndConsumbales(taskEntity);
                                }
                            }
                            else if (taskEntity != null && taskEntity.IsReceivingShipment == true){
                                activityEntityGlobal = activityEntity;
                                fragmentNameGlobal = fragmentName;
                                taskEntityListGlobal = taskEntityList;
                                viewGlobal = view;
                                currentTaskEntity = taskEntity;
                                ShowShipmentItems(activityEntity.getMachineId(),taskEntity);
                            }
                            else if(taskEntity != null && taskEntity.IsDeliveringShipment == true){
                                activityEntityGlobal = activityEntity;
                                fragmentNameGlobal = fragmentName;
                                taskEntityListGlobal = taskEntityList;
                                viewGlobal = view;
                                currentTaskEntity = taskEntity;
                                ShowDeliveringItems(activityEntity.getMachineId(),activityEntity.getClientId());
                            }
                            else if (taskEntity != null && taskEntity.EnableDescription){
                                activityEntityGlobal = activityEntity;
                                fragmentNameGlobal = fragmentName;
                                taskEntityListGlobal = taskEntityList;
                                viewGlobal = view;
                                currentTaskEntity = taskEntity;
                                showModalForCustomDescription(tracking);
                            }
                            else{
                                ActivityEntity newActivityEntity = new ActivityEntity();
                                if (activityEntity != null){
                                    newActivityEntity.setMachineId(activityEntity.getMachineId());
                                    newActivityEntity.setWorkerId(activityEntity.getWorkerId());
                                    newActivityEntity.setClientId(activityEntity.getClientId());
                                    activityEntity.setEndDateTime(Calendar.getInstance().getTime());
                                    new RefreshActivityAndStop(activityEntity,tracking).execute();
                                    //stop(activityEntity, tracking);
                                    setActivityViewModel(newActivityEntity);
                                }
                                tracking.taskViewModel.setTask(null);
                                tracking.refreshTaskButtons();
                                switch (fragmentName) {
                                    case "Task":
                                        taskViewModel.setupButtons(view, fragmentName, taskEntityList);
                                        return;
                                    default:
                                        return;
                                }
                            }
                            taskFromIdWithoutProduct.removeObserver(this);
                        }
                    });
                   }
                activityLiveData.removeObserver(this);
            }
        });
    }

    public void showModalForCustomDescription(final Tracking tracking){
        AlertDialog.Builder builder = new AlertDialog.Builder(viewGlobal.getContext());
        builder.setTitle("Enter task Description");

        LinearLayout layout = new LinearLayout(viewGlobal.getContext());
        LinearLayout.LayoutParams params =  new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.MATCH_PARENT);
        layout.setLayoutParams(params);
        layout.setOrientation(LinearLayout.VERTICAL);
        final EditText customDescription = new EditText(viewGlobal.getContext());
        customDescription.setHint("Task Description");
        layout.addView(customDescription);
        builder.setView(layout);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                tracking.activityViewModel.insertMachinePartsAndConsumablesAndStopActivity(tracking,
                        null,
                        null,
                        customDescription.getText().toString());
            }
        });
        builder.show();
    }

    public void ShowDeliveringItems(int machineId,int clientId){
        productDAO = database.productDAO();
        final LiveData<List<AllPartsDelivered>> allProductList = productDAO.getAllProductsForDeliveringForMachine();
        allProductList.observeForever(new Observer<List<AllPartsDelivered>>() {
            @Override
            public void onChanged(List<AllPartsDelivered> allProductsToDeliver) {
                allProdctListForMachine = allProductsToDeliver;
                FragmentManager fragmentManager = tracking.getSupportFragmentManager();
                DeliveringProductsListFragment deliveringProductsListFragment = new DeliveringProductsListFragment();
                deliveringProductsListFragment.setStyle(DialogFragment.STYLE_NORMAL,R.style.CustomDialog);
                deliveringProductsListFragment.show(fragmentManager,"Test");
                deliveringProductsListFragment.setCancelable(false);

                allProductList.removeObserver(this);
            }
        });
    }

    public void ShowShipmentItems(int machineId,TaskEntity taskEntity){
        machinePartDAO = database.machinePartDAO();
        partDAO = database.partDAO();
        machineConsumablesDAO = database.machineConsumablesDAO();
        final LiveData<List<AllPartsReceived>> allPartsList = partDAO.getAllPartsLiveData();
        allPartsList.observeForever(new Observer<List<AllPartsReceived>>() {
            @Override
            public void onChanged(List<AllPartsReceived> allPartToShips) {
                allPartListForMachine = allPartToShips;
                FragmentManager fragmentManager = tracking.getSupportFragmentManager();
                ReceivingPartsListFragment receivingPartsListFragment = new ReceivingPartsListFragment();
                receivingPartsListFragment.setStyle(DialogFragment.STYLE_NORMAL,R.style.CustomDialog);
                receivingPartsListFragment.show(fragmentManager,"Test");
                receivingPartsListFragment.setCancelable(false);
                allPartsList.removeObserver(this);
            }
        });
    }

        public void ShowMachinePartsAndConsumbales(TaskEntity taskEntity){
        machinePartDAO = database.machinePartDAO();
        machineConsumablesDAO = database.machineConsumablesDAO();
        if (taskEntity.ShowConsumablesModal && taskEntity.ShowMachinePartsModal)
        {
            showMachinePartsAndConsumablesModalTogether();
        }
        else if(taskEntity.ShowMachinePartsModal && !taskEntity.ShowConsumablesModal){
            showMachinePartsModalOnly();
        }
        else{
            showConsumablesModalOnly();
        }
        }


    public void  showMachinePartsAndConsumablesModalTogether(){
        this.machinePartsConsumablesOrBoth = 2;
        final LiveData<List<MachinePartsAndConsumables>> machinePartsAndConsumableList =getAllMachinePartsAndConsumablesForMachine(activityEntityGlobal.getMachineId());
        machinePartsAndConsumableList.observeForever(new Observer<List<MachinePartsAndConsumables>>() {
            @Override
            public void onChanged(List<MachinePartsAndConsumables> machinePartsAndConsumables) {
                machinePartsAndConsumablesListForMachine = machinePartsAndConsumables;
                FragmentManager fragmentManager = tracking.getSupportFragmentManager();
                MachinePartsAndConsumableExpandableListFragment machinePartsAndConsumablesListFragment = new MachinePartsAndConsumableExpandableListFragment();
                machinePartsAndConsumablesListFragment.setStyle(DialogFragment.STYLE_NORMAL,R.style.CustomDialog);
                machinePartsAndConsumablesListFragment.show(fragmentManager,"Machine Parts And Consumable");
                machinePartsAndConsumableList.removeObserver(this);
            }
        });
    }

    public void  showMachinePartsModalOnly(){
        this.machinePartsConsumablesOrBoth = 0;
        final LiveData<List<MachinePartsAndConsumables>> machinePartsAndConsumableList =getAllMachinePartsForMachine(activityEntityGlobal.getMachineId());
        machinePartsAndConsumableList.observeForever(new Observer<List<MachinePartsAndConsumables>>() {
            @Override
            public void onChanged(List<MachinePartsAndConsumables> machinePartsAndConsumables) {
                machinePartsAndConsumablesListForMachine = machinePartsAndConsumables;
                FragmentManager fragmentManager = tracking.getSupportFragmentManager();
                MachinePartsAndConsumableExpandableListFragment machinePartsAndConsumablesListFragment = new MachinePartsAndConsumableExpandableListFragment();
                machinePartsAndConsumablesListFragment.setStyle(DialogFragment.STYLE_NORMAL,R.style.CustomDialog);
                machinePartsAndConsumablesListFragment.show(fragmentManager,"Machine Parts");
                machinePartsAndConsumableList.removeObserver(this);
            }
        });
    }

    public void  showConsumablesModalOnly(){
        this.machinePartsConsumablesOrBoth = 1;
        final LiveData<List<MachinePartsAndConsumables>> machinePartsAndConsumableList =getAllConsumablesForMachine(activityEntityGlobal.getMachineId());
        machinePartsAndConsumableList.observeForever(new Observer<List<MachinePartsAndConsumables>>() {
            @Override
            public void onChanged(List<MachinePartsAndConsumables> machinePartsAndConsumables) {
                machinePartsAndConsumablesListForMachine = machinePartsAndConsumables;
                FragmentManager fragmentManager = tracking.getSupportFragmentManager();
                MachinePartsAndConsumableExpandableListFragment machinePartsAndConsumablesListFragment = new MachinePartsAndConsumableExpandableListFragment();
                machinePartsAndConsumablesListFragment.setStyle(DialogFragment.STYLE_NORMAL,R.style.CustomDialog);
                machinePartsAndConsumablesListFragment.show(fragmentManager,"Consumable");
                machinePartsAndConsumableList.removeObserver(this);
            }
        });
    }

    public void stopActivityInServer(final ActivityEntity activityEntity, List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntities,
                                     List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntities,
                                     List<ReceivedPartQuantityEntity> receivedPartQuantityEntities,
                                     List<ReceivedProductQuantityEntity> receivedProductQuantityEntities,
                                     List<DeliveringProductQuantityEntity> deliveringProductQuantityEntityList,
                                     List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityList,
                                     List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityList,
                                     List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntityList){
        final Application application = getApplication();
        machinePartDAO = database.machinePartDAO();
        machineConsumablesDAO = database.machineConsumablesDAO();
        partDAO = database.partDAO();
        productDAO =database.productDAO();
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url =serverAddress+ context.getResources().getString(R.string.stopActivity);

        try {
            JSONObject activityJSON =  convertActivityToJSON(activityEntity,false
                    ,receivedConsumablesQuantityEntities
                    ,receivedMachinePartQuantityEntities
                    ,receivedPartQuantityEntities
                    ,receivedProductQuantityEntities
                    ,deliveringProductQuantityEntityList,
                    deliveringPartQuantityEntityList,
                    deliveringConsumablesQuantityEntityList,
                    deliveringMachinePartQuantityEntityList);
            Response.Listener<JSONObject> action = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    new UpdateActivityStatus(activityDAO, ActivityEntity.ActivityStatus.StoppedInServer,activityEntity).execute();
                    new DeleteActivity(activityDAO,activityEntity).execute();
                    new DeleteItemsIfRequired(activityEntity,machinePartDAO,partDAO,machineConsumablesDAO,productDAO).execute();
                }
            };
            jsonRequestWrapper.MakeJsonObjectRequestToServer(application,null,1,action,null,false,activityJSON,Request.Method.POST,url);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void startActivityInServer(final ActivityEntity activityEntity, List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntities,
                                      List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntities,
                                      List<ReceivedPartQuantityEntity> receivedPartQuantityEntities,
                                      List<ReceivedProductQuantityEntity> receivedProductQuantityEntities,
                                      List<DeliveringProductQuantityEntity> deliveringProductQuantityEntityList,
                                      List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityList,
                                      List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityList,
                                      List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntityList) {
        final Application application = getApplication();
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url= serverAddress+ context.getResources().getString(R.string.createActivity);
        Core core = new Core();

        try {
            JSONObject activityJSON = null;
            if (isActivityStopped){
                final ActivityEntity newActivityEntity = new ActivityEntity(activityEntity.getAndroidId(),activityEntity.getServerId(),
                        activityEntity.getMachineId(),activityEntity.getWorkerId(),activityEntity.getClientId(),activityEntity.getTaskId(),
                        activityEntity.getProductId(),activityEntity.isCustomTask(),activityEntity.getStartDateTime(),
                        null,activityEntity.getActivityStatus());
                newActivityEntity.setInvoiceId(activityEntity.getInvoiceId());
                activityJSON = convertActivityToJSON(newActivityEntity,true,receivedConsumablesQuantityEntities,receivedMachinePartQuantityEntities,receivedPartQuantityEntities,receivedProductQuantityEntities,deliveringProductQuantityEntityList,deliveringPartQuantityEntityList,deliveringConsumablesQuantityEntityList,deliveringMachinePartQuantityEntityList);
            }
            else{
                activityJSON =  convertActivityToJSON(activityEntity,true,null,null,null,null,null,null,null,null);
            }
            RequestQueue queue = Volley.newRequestQueue(context);
            Response.Listener<JSONObject> action = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    //  d      new UpdateActivityStatus(activityDAO, ActivityEntity.ActivityStatus.StartedInServer,activityEntity).execute();
                    ActivityEntity activityEntityResponse = activityEntity;
                    try {
                        int serverId = response.getInt("id");
                        activityEntityResponse.setServerId(serverId);
                        activityEntityResponse.setActivityStatus(ActivityEntity.ActivityStatus.StartedInServer);
                        new UpdateActivity(activityDAO,activityEntity).execute();
                        if (activityEntity.getEndDateTime() != null && activityEntity.getServerId() != -1){
                            stop(activityEntity,tracking);
                            //stopActivityInServer(activityEntity,null,null,null,null);
                            isActivityStopped = false;
                        } else if (currentTaskEntity.isAutoStop()) {
                            activityEntityGlobal = activityEntityResponse;

                            stopActivityButtonClicked(activityEntity.getAndroidId(),
                                    viewGlobal,"Task",taskEntityListGlobal);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            };
            jsonRequestWrapper.MakeJsonObjectRequestToServer(application,null,1,action,null,false,activityJSON,Request.Method.POST,url);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private JSONObject convertActivityToJSON(ActivityEntity activityEntity
                                            ,boolean startingActivity
                                            , List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntities,
                                             List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntities,
                                             List<ReceivedPartQuantityEntity> receivedPartQuantityEntities,
                                             List<ReceivedProductQuantityEntity> receivedProductQuantityEntities,
                                             List<DeliveringProductQuantityEntity> deliveredProductQuantityEntities,
                                             List<DeliveringPartQuantityEntity>deliveringPartQuantityEntities,
                                             List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntities,
                                             List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntities) throws JSONException {
    try{
        JSONObject activityObject = new JSONObject();
        activityObject.put("id",activityEntity.getServerId());
        Context context = getApplication().getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.instancePref),Context.MODE_PRIVATE);
        activityObject.put("uniqueInstanceId",sharedPreferences.getString(context.getResources().getString(R.string.instanceID),null));
        activityObject.put("androidId",activityEntity.getAndroidId());
        if (startingActivity){
            activityObject.put("worker",tracking.workerViewModel.getWorkerEntity().getName());
            activityObject.put("machine",tracking.machineViewModel.getMachine().getName());
            activityObject.put("client",tracking.clientViewModel.getClient().getName());
            activityObject.put("task",tracking.taskViewModel.getTask().getName());
            if ( tracking.productViewModel != null && tracking.productViewModel.getProductEntity() != null){
                activityObject.put("product",tracking.productViewModel.getProductEntity().getName());
            }
            else {
                activityObject.put("product",null);
            }
            if (activityEntity.getInvoiceId() != null && activityEntity.getInvoiceId() != ""){
                activityObject.put("invoiceId",activityEntity.getInvoiceId());
            }
        }
        else{
            JSONArray receivedMachinePartJsonArray = new JSONArray();
            JSONArray receivedPartJsonArray = new JSONArray();
            JSONArray receivedConsumablesJsonArray = new JSONArray();
            JSONArray receivedProductJsonArray = new JSONArray();
            JSONArray deliveredProductsJsonArray = new JSONArray();
            JSONArray deliveredPartsJsonArray = new JSONArray();
            JSONArray deliveredConsumablesJsonArray = new JSONArray();
            JSONArray deliveredMachinePartsJsonArray = new JSONArray();
            if (receivedMachinePartQuantityEntities != null && receivedMachinePartQuantityEntities.size()>0){
                for (ReceivedMachinePartQuantityEntity receivedMachinePartQuantityEntity:
                        receivedMachinePartQuantityEntities){
                    JSONObject receivedMachinePartQty = new JSONObject();
                    receivedMachinePartQty.put("machinePartId",receivedMachinePartQuantityEntity.getMachinePartId());
                    receivedMachinePartQty.put("quantity",receivedMachinePartQuantityEntity.getQuantity());
                    receivedMachinePartJsonArray.put(receivedMachinePartQty);
                }
                activityObject.put("receivedMachinePartList",receivedMachinePartJsonArray);
            }
            if (receivedPartQuantityEntities != null && receivedPartQuantityEntities.size()>0 ){
                for (ReceivedPartQuantityEntity receivedPartQuantityEntity:
                        receivedPartQuantityEntities){
                    JSONObject receivedPartQty = new JSONObject();
                    receivedPartQty.put("partId",receivedPartQuantityEntity.getPartId());
                    receivedPartQty.put("quantity",receivedPartQuantityEntity.getQuantity());
                    receivedPartJsonArray.put(receivedPartQty);
                }
                activityObject.put("receivedPartList",receivedPartJsonArray);
            }
            if (receivedConsumablesQuantityEntities != null && receivedConsumablesQuantityEntities.size()>0){
                for (ReceivedConsumablesQuantityEntity receivedConsumablesQuantityEntity:
                        receivedConsumablesQuantityEntities){
                    JSONObject receivedConsumablesQty = new JSONObject();
                    receivedConsumablesQty.put("consumablesId",receivedConsumablesQuantityEntity.getConsumablesId());
                    receivedConsumablesQty.put("quantity",receivedConsumablesQuantityEntity.getQuantity());
                    receivedConsumablesJsonArray.put(receivedConsumablesQty);
                }
                activityObject.put("receivedConsumablesList",receivedConsumablesJsonArray);
            }
            if (receivedProductQuantityEntities != null && receivedProductQuantityEntities.size()>0){
                for (ReceivedProductQuantityEntity receivedProductQuantityEntity:
                        receivedProductQuantityEntities){
                    JSONObject receivedProductQty = new JSONObject();
                    receivedProductQty.put("productId",receivedProductQuantityEntity.getProductId());
                    receivedProductQty.put("quantity",receivedProductQuantityEntity.getQuantity());
                    receivedProductJsonArray.put(receivedProductQty);
                }
                activityObject.put("receivedProductList",receivedProductJsonArray);
            }

            if (deliveredProductQuantityEntities != null && deliveredProductQuantityEntities.size()>0){
                for (DeliveringProductQuantityEntity deliveringProductQuantityEntity:
                        deliveredProductQuantityEntities){
                    JSONObject deliveredProductsQty = new JSONObject();
                    deliveredProductsQty.put("productId",deliveringProductQuantityEntity.getProductId());
                    deliveredProductsQty.put("quantity",deliveringProductQuantityEntity.getQuantity());
                    deliveredProductsJsonArray.put(deliveredProductsQty);
                }
                activityObject.put("deliveredProductList",deliveredProductsJsonArray);
            }
            if (deliveringPartQuantityEntities != null && deliveringPartQuantityEntities.size()>0){
                for (DeliveringPartQuantityEntity deliveringPartQuantityEntity:
                        deliveringPartQuantityEntities){
                    JSONObject deliveredPartsQty = new JSONObject();
                    deliveredPartsQty.put("partId",deliveringPartQuantityEntity.getPartId());
                    deliveredPartsQty.put("quantity",deliveringPartQuantityEntity.getQuantity());
                    deliveredPartsJsonArray.put(deliveredPartsQty);
                }
                activityObject.put("deliveredPartList",deliveredPartsJsonArray);
            }
            if (deliveringConsumablesQuantityEntities != null && deliveringConsumablesQuantityEntities.size()>0){
                for (DeliveringConsumablesQuantityEntity deliveringConsumablesQuantityEntity:
                        deliveringConsumablesQuantityEntities){
                    JSONObject deliveredConsumablesQty = new JSONObject();
                    deliveredConsumablesQty.put("consumablesId",deliveringConsumablesQuantityEntity.getConsumablesId());
                    deliveredConsumablesQty.put("quantity",deliveringConsumablesQuantityEntity.getQuantity());
                    deliveredConsumablesJsonArray.put(deliveredConsumablesQty);
                }
                activityObject.put("deliveredConsumablesList",deliveredConsumablesJsonArray);
            }
            if (deliveringMachinePartQuantityEntities != null && deliveringMachinePartQuantityEntities.size()>0){
                for (DeliveringMachinePartQuantityEntity deliveringMachinePartQuantityEntity:
                        deliveringMachinePartQuantityEntities){
                    JSONObject deliveredMachinePartsQty = new JSONObject();
                    deliveredMachinePartsQty.put("machinePartId",deliveringMachinePartQuantityEntity.getMachinePartId());
                    deliveredMachinePartsQty.put("quantity",deliveringMachinePartQuantityEntity.getQuantity());
                    deliveredMachinePartsJsonArray.put(deliveredMachinePartsQty);
                }
                activityObject.put("deliveredMachinePartList",deliveredMachinePartsJsonArray);
            }

            if (activityEntity.getCustomDescription() != null && activityEntity.getCustomDescription() != "") {
                activityObject.put("customDescription",activityEntity.getCustomDescription().toString());
            }
        }
        activityObject.put("active",true);

        String datePattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
        SimpleDateFormat inputDateFormat = new SimpleDateFormat(datePattern);
        try {
            activityObject.put("startDateTime",inputDateFormat.format(activityEntity.getStartDateTime()));
            if (activityEntity.getEndDateTime() != null){
                activityObject.put("endDateTime",inputDateFormat.format(activityEntity.getEndDateTime()));
                if (activityEntity.getCountOfProduct() >0){
                    activityObject.put("productCount",activityEntity.getCountOfProduct());
                }
                if (tracking.machineViewModel.machinePartQuantityEntityList != null &&
                tracking.machineViewModel.machinePartQuantityEntityList.size()>0){
                    JSONArray machinePartQuantityJsonArray =
                            new JSONArray();
                    for (MachinePartQuantityEntity machinePartQuantity:
                         tracking.machineViewModel.machinePartQuantityEntityList) {
                        JSONObject machinePartQty = new JSONObject();
                        machinePartQty.put("machinePartId",machinePartQuantity.getMachinePartId());
                        machinePartQty.put("quantity",machinePartQuantity.getQuantity());
                        machinePartQuantityJsonArray.put(machinePartQty);
                   }
                    activityObject.put("machinePartList",machinePartQuantityJsonArray);
                }
                if (tracking.machineViewModel.machineConsumablesQuantityEntityList != null &&
                        tracking.machineViewModel.machineConsumablesQuantityEntityList.size()>0){
                    JSONArray machineConsumablesQuantityJsonArray =
                            new JSONArray();
                    for (MachineConsumablesQuantityEntity machineConsumablesQuantity:
                            tracking.machineViewModel.machineConsumablesQuantityEntityList) {
                        JSONObject machinePartQty = new JSONObject();
                        machinePartQty.put("consumablesId",machineConsumablesQuantity.getMachineConsumablesId());
                        machinePartQty.put("quantity",machineConsumablesQuantity.getQuantity());
                        machineConsumablesQuantityJsonArray.put(machinePartQty);
                    }
                    activityObject.put("machineConsumablesList",machineConsumablesQuantityJsonArray);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return activityObject;}
    catch (Exception e){
        e.printStackTrace();
        return null;
    }
    }

    public void syncActivityData(Tracking tracking){
        this.tracking = tracking;
        WorkerDAO workerDAO = database.workerDAO();
        ClientDAO clientDAO = database.clientDAO();
        MachineDAO machineDAO = database.machineDAO();
        TaskDAO taskDAO = database.taskDAO();
        ProductDAO productDAO = database.productDAO();

        new GetListOfPendingActivtiesToStart(activityDAO,workerDAO,clientDAO,machineDAO,taskDAO,productDAO).execute();
    }

    private class StartActivityAsyncTask extends AsyncTask<ActivityEntity, Void, Void> {

        ActivityDAO activityDAOSync;

        public StartActivityAsyncTask(ActivityDAO activityDAO) {
            activityDAOSync = activityDAO;
        }

        @Override
        protected Void doInBackground(ActivityEntity... activities) {
            activityDAOSync.insert(activities[0]);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new UpdateActivityIDAsyncTask(activityDAO).execute();
        }
    }

    private class RefreshActivityAndStop extends AsyncTask<Void,Void,Void>{
        private ActivityEntity activityEntity;
        private ActivityEntity currentActivity;
        private Tracking tracking;
        public RefreshActivityAndStop(ActivityEntity activityEntity,Tracking tracking) {
            this.currentActivity = activityEntity;
            this.tracking = tracking;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            this.currentActivity.setEndDateTime(Calendar.getInstance().getTime());
            stop(this.currentActivity, tracking);
            super.onPostExecute(aVoid);
        }

        @Override
        protected Void doInBackground(Void... voids) {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            this.activityEntity = activityDAO.getActivityNonLiveUsingId(currentActivity.getAndroidId());
            this.currentActivity.setActivityStatus(this.activityEntity.activityStatus);
            this.currentActivity.setServerId(this.activityEntity.getServerId());
            return null;
        }
    }


    private class StopActivityAsyncTask extends AsyncTask<ActivityEntity, Void, Void> {
        ActivityDAO activityDAOSync;
        ActivityEntity activityEntity;
        WorkerDAO workerDAO;
        MachineDAO machineDAO;
        TaskDAO taskDAO;
        ClientDAO clientDAO;
        ProductDAO   productDAO;
        TaskEntity taskEntity;
        private List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityListActivity;
        private List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntityListActivity;
        private List<ReceivedPartQuantityEntity> receivedPartQuantityEntityListActivity;
        private List<ReceivedProductQuantityEntity> receivedProductQuantityEntityListActivity;
        private List<DeliveringProductQuantityEntity> deliveringProductQuantityEntityListActivity;
        private List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityListActivity;
        private List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityListActivity;
        private List<DeliveringMachinePartQuantityEntity> deliveringMachinePartsQuantityEntityListActivity;

        public StopActivityAsyncTask(ActivityDAO activityDAO,WorkerDAO workerDAO,ClientDAO clientDAO,MachineDAO machineDAO,TaskDAO
                taskDAO,ProductDAO productDAO) {
            activityDAOSync = activityDAO;
            this.workerDAO = workerDAO;
            this.clientDAO = clientDAO;
            this.machineDAO = machineDAO;
            this.taskDAO = taskDAO;
            this.productDAO = productDAO;
        }

        @Override
        protected Void doInBackground(ActivityEntity... activities) {
            activityDAO.updateActivity(activities[0]);
            activityEntity = activities[0];
            receivedPartQuantityEntityListActivity = partDAO.getAllReceivedPartForActivity(activityEntity.getAndroidId());
            if (machineConsumablesDAO != null){
                receivedConsumablesQuantityEntityListActivity = machineConsumablesDAO.getAllReceivedConsumablesForActivity(activityEntity.getAndroidId());
            }
            if (machinePartDAO != null){
                receivedMachinePartQuantityEntityListActivity = machinePartDAO.getAllReceivedMachinePartForActivity(activityEntity.getAndroidId());
                deliveringPartQuantityEntityListActivity = machinePartDAO.getAllDeliveredPartForActivity(activityEntity.getAndroidId());
                deliveringMachinePartsQuantityEntityListActivity = machinePartDAO.getAllDeliveredMachinePartForActivity(activityEntity.getAndroidId());
                deliveringConsumablesQuantityEntityListActivity = machinePartDAO.getAllDeliveredConsumablesForActivity(activityEntity.getAndroidId());
            }
            if (productDAO != null){
                receivedProductQuantityEntityListActivity = productDAO.getAllReceivedProductForActivity(activityEntity.getAndroidId());
            }
            WorkerEntity workerEntity = workerDAO.getSingleWorkerUsingId(activityEntity.getWorkerId());
            ClientEntity clientEntity = clientDAO.getSingleClientUsingId(activityEntity.getClientId());
            MachineEntity machineEntity = machineDAO.getSingleMachineUsingId(activityEntity.getMachineId());
            TaskEntity taskEntity = taskDAO.getSingleTaskUsingId(activityEntity.getTaskId());
            this.taskEntity = taskEntity;
            ProductEntity productEntity = productDAO.getSingleProductUsingId(activityEntity.getProductId());
            deliveringProductQuantityEntityListActivity = productDAO.getAllDeliveringProductForActivity(activityEntity.getAndroidId());
            List<MachinePartQuantityEntity> machinePartQuantityEntityList = machineDAO.getAllMachinePartQuantityForActivity(activityEntity.getAndroidId());
            List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList = machineDAO.getAllMachineConsumablesQuantityForActivity(activityEntity.getAndroidId());
            tracking.workerViewModel.setWorkerEntity(workerEntity);
            tracking.taskViewModel.setTask(taskEntity);
            tracking.clientViewModel.setClient(clientEntity);
            tracking.machineViewModel.setMachine(machineEntity);
            tracking.productViewModel.setProductEntity(productEntity);
            tracking.machineViewModel.machineConsumablesQuantityEntityList = machineConsumablesQuantityEntityList;
            tracking.machineViewModel.machinePartQuantityEntityList = machinePartQuantityEntityList;
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            if (activityEntity.getServerId() != -1){
                stopActivityInServer(activityEntity,
                        receivedConsumablesQuantityEntityListActivity,
                        receivedMachinePartQuantityEntityListActivity,
                        receivedPartQuantityEntityListActivity,
                        receivedProductQuantityEntityListActivity,
                        deliveringProductQuantityEntityListActivity,
                        deliveringPartQuantityEntityListActivity,
                        deliveringConsumablesQuantityEntityListActivity,
                        deliveringMachinePartsQuantityEntityListActivity);
            }
            else{
                isActivityStopped = true;
                startActivityInServer(activityEntity,
                        receivedConsumablesQuantityEntityListActivity,
                        receivedMachinePartQuantityEntityListActivity,
                        receivedPartQuantityEntityListActivity,
                        receivedProductQuantityEntityListActivity,
                        deliveringProductQuantityEntityListActivity,
                        deliveringPartQuantityEntityListActivity,
                        deliveringConsumablesQuantityEntityListActivity,
                        deliveringMachinePartsQuantityEntityListActivity);
            }
        }
    }

    private class UpdateActivityIDAsyncTask extends AsyncTask<Void, Void, Void> {
        ActivityDAO activityDAO;
        public UpdateActivityIDAsyncTask(ActivityDAO activityDAO) {
            this.activityDAO = activityDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            ActivityEntity latestActivityEntity = activityDAO.getLatestActivity();
            currentActivityEntity.setAndroidId(latestActivityEntity.getAndroidId());
            Core core = new Core();
            if (core.isDeviceConnectedToTheWifi(getApplication().getApplicationContext())){
                startActivityInServer(currentActivityEntity,null,null,null,null,null,null,null,null);
            }
            return null;
        }
    }

    public class UpdateActivity extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        ActivityEntity activityEntity;

        public UpdateActivity(ActivityDAO activityDAO, ActivityEntity activityEntity) {
            this.activityDAO = activityDAO;
            this.activityEntity = activityEntity;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            activityDAO.updateActivity(activityEntity);
            return null;
        }
    }


    public class UpdateActivityStatus extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        ActivityEntity.ActivityStatus activityStatus;
        ActivityEntity activityEntity;

        public UpdateActivityStatus(ActivityDAO activityDAO, ActivityEntity.ActivityStatus activityStatus, ActivityEntity activityEntity) {
            this.activityDAO = activityDAO;
            this.activityStatus = activityStatus;
            this.activityEntity = activityEntity;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            activityEntity.setActivityStatus(activityStatus);
            activityDAO.updateActivity(activityEntity);
            return null;
        }
    }

    public class DeleteItemsIfRequired extends AsyncTask<Void,Void,Void>{
        ActivityEntity activityEntity;
        MachinePartDAO machinePartDAO;
        PartDAO partDAO;
        ProductDAO productDAO;
        MachineConsumablesDAO machineConsumablesDAO;


        public DeleteItemsIfRequired(ActivityEntity activityEntity, MachinePartDAO machinePartDAO,
                                     PartDAO partDAO,
                                     MachineConsumablesDAO machineConsumablesDAO,
                                     ProductDAO productDAO)
        {
            this.activityEntity = activityEntity;
            this.machinePartDAO = machinePartDAO;
            this.partDAO = partDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.productDAO = productDAO;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
        }

        @Override
        protected Void doInBackground(Void... voids) {
            partDAO.DeleteReceivedPartQuantityForActivity(activityEntity.getAndroidId());
            machinePartDAO.DeleteReceivedMachinePartQuantityForActivity(activityEntity.getAndroidId());
            machinePartDAO.DeleteMachinePartCount(activityEntity.getAndroidId());
            machineConsumablesDAO.DeleteMachineConsumablesCount(activityEntity.getAndroidId());
            machineConsumablesDAO.DeleteReceivedConsumablesQuantityForActivity(activityEntity.getAndroidId());
            productDAO.getAllDeliveringProductForActivity(activityEntity.getAndroidId());
            productDAO.DeleteDeliveredProductQuantityForActivity(activityEntity.getAndroidId());
            return null;
        }
    }

    public class DeleteActivity extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        ActivityEntity activityEntity;

        public DeleteActivity(ActivityDAO activityDAO, ActivityEntity activityEntity) {
            this.activityDAO = activityDAO;
            this.activityEntity = activityEntity;
        }
        @Override
        protected Void doInBackground(Void... voids) {
            if (activityEntity.activityStatus == ActivityEntity.ActivityStatus.StoppedInServer){
                activityDAO.deleteActivity(activityEntity);
            }
            return null;
        }
    }

    public class GetListOfPendingActivtiesToStart extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        WorkerDAO workerDAO;
        MachineDAO machineDAO;
        TaskDAO taskDAO;
        ClientDAO clientDAO;
        ProductDAO   productDAO;

        List<ActivityEntity> activityEntities;

        public GetListOfPendingActivtiesToStart(ActivityDAO activityDAO,WorkerDAO workerDAO,ClientDAO clientDAO,MachineDAO machineDAO,TaskDAO
                taskDAO,ProductDAO productDAO) {
            this.activityDAO = activityDAO;
            this.workerDAO = workerDAO;
            this.clientDAO = clientDAO;
            this.machineDAO = machineDAO;
            this.taskDAO = taskDAO;
            this.productDAO = productDAO;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new StartPendingActivitiesInServer(activityDAO,activityEntities,workerDAO, clientDAO, machineDAO,
                    taskDAO, productDAO).execute();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            activityEntities = activityDAO.getActivitiesNotStartedInServer();
            return null;
        }
    }
    public class StartPendingActivitiesInServer extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        WorkerDAO workerDAO;
        List<ActivityEntity> activityEntities;
        Core core = new Core();
        MachineDAO machineDAO;
        TaskDAO taskDAO;
        ClientDAO clientDAO;
        ProductDAO   productDAO;
        @Override
        protected void onPostExecute(Void aVoid) {
            new GetListOfPendingActivtiesToStop(activityDAO,workerDAO, clientDAO, machineDAO,
                    taskDAO, productDAO).execute();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (core.isDeviceConnectedToTheWifi(getApplication().getApplicationContext())){
                for (ActivityEntity activity:
                 activityEntities) {
                    WorkerEntity workerEntity = workerDAO.getSingleWorkerUsingId(activity.getWorkerId());
                    ClientEntity clientEntity = clientDAO.getSingleClientUsingId(activity.getClientId());
                    MachineEntity machineEntity = machineDAO.getSingleMachineUsingId(activity.getMachineId());
                    TaskEntity taskEntity = taskDAO.getSingleTaskUsingId(activity.getTaskId());
                    ProductEntity productEntity = productDAO.getSingleProductUsingId(activity.getProductId());
                    tracking.workerViewModel.setWorkerEntity(workerEntity);
                    tracking.taskViewModel.setTask(taskEntity);
                    tracking.clientViewModel.setClient(clientEntity);
                    tracking.machineViewModel.setMachine(machineEntity);
                    tracking.productViewModel.setProductEntity(productEntity);
                    startActivityInServer(activity,null,null,null,null,null,null,null,null);
                }
            }
            return null;
        }

        public StartPendingActivitiesInServer(ActivityDAO activityDAO, List<ActivityEntity> activityEntities,WorkerDAO workerDAO,ClientDAO clientDAO,MachineDAO machineDAO,TaskDAO
                taskDAO,ProductDAO productDAO) {
            this.activityDAO = activityDAO;
            this.activityEntities = activityEntities;
            this.workerDAO = workerDAO;
            this.clientDAO = clientDAO;
            this.machineDAO = machineDAO;
            this.taskDAO = taskDAO;
            this.productDAO = productDAO;
        }
    }

    public class GetListOfPendingActivtiesToStop extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        List<ActivityEntity> activityEntities;
        MachineDAO machineDAO;
        TaskDAO taskDAO;
        ClientDAO clientDAO;
        ProductDAO   productDAO;
        WorkerDAO workerDAO;


        @Override
        protected void onPostExecute(Void aVoid) {
            for (ActivityEntity activity:
                 activityEntities) {
                new StopActivity(activityDAO,activity,workerDAO, clientDAO, machineDAO,
                        taskDAO, productDAO).execute();
            }
        }

        @Override
        protected Void doInBackground(Void... voids) {
            activityEntities = activityDAO.getActivitesNotStoppedInServer();
            return null;
        }

        public GetListOfPendingActivtiesToStop(ActivityDAO activityDAO,WorkerDAO workerDAO,ClientDAO clientDAO,MachineDAO machineDAO,TaskDAO
                taskDAO,ProductDAO productDAO) {
            this.activityDAO = activityDAO;
            this.workerDAO = workerDAO;
            this.clientDAO = clientDAO;
            this.machineDAO = machineDAO;
            this.taskDAO = taskDAO;
            this.productDAO = productDAO;
        }
    }

    public void insertDeliveringItemsAndStopActivity(Tracking tracking,
                                                     List<DeliveringProductQuantityEntity> deliveringProductQuantityEntityList,
                                                     List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityList,
                                                     List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityList,
                                                     List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntityList,
                                                     String customDescription){
        productDAO = this.database.productDAO();
        activityDAO = this.database.activityDAO();
        new InsertDeliveringProductQuantityAndStop(productDAO,activityDAO,
                deliveringProductQuantityEntityList,
                deliveringPartQuantityEntityList,
                deliveringConsumablesQuantityEntityList,
                deliveringMachinePartQuantityEntityList,
                tracking,
                customDescription).execute();
    }

    public void insertReceivedItemsAndStopActivity(Tracking tracking,
                                                   List<ReceivedPartQuantityEntity> receivedPartQuantityEntities,
                                                   List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntities,
                                                   List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntities,
                                                   List<ReceivedProductQuantityEntity> receivedProductQuantityEntities,
                                                   String customDescription){
        machinePartDAO = this.database.machinePartDAO();
        partDAO = this.database.partDAO();
        activityDAO = this.database.activityDAO();
        machineConsumablesDAO = this.database.machineConsumablesDAO();
        new InsertReceivedPartsQuantityAndStop(partDAO,activityDAO,machinePartDAO,machineConsumablesDAO,receivedPartQuantityEntities,
                receivedMachinePartQuantityEntities,receivedConsumablesQuantityEntities,receivedProductQuantityEntities,tracking,customDescription).execute();
    }

    public void insertMachinePartsAndConsumablesAndStopActivity(Tracking trackingActivity,
                                                                List<MachinePartQuantityEntity> machinePartQuantityEntityList,
                                                                List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList,
                                                                String customDescription){
        machinePartDAO = this.database.machinePartDAO();
        machineConsumablesDAO = this.database.machineConsumablesDAO();
        new InsertMachinePartQuantityThenConsumablesAndStop(machinePartDAO,machineConsumablesDAO,trackingActivity,machineConsumablesQuantityEntityList,
                machinePartQuantityEntityList,customDescription).execute();
    }
    public class InsertMachinePartQuantityThenConsumablesAndStop extends  AsyncTask<Void,Void,Void>{
        MachinePartDAO machinePartDAO;
        MachineConsumablesDAO machineConsumablesDAO;
        List<MachinePartQuantityEntity> machinePartQuantityEntityList;
        List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList;
        Tracking trackingActivity;
        String customDescription;

        public InsertMachinePartQuantityThenConsumablesAndStop(MachinePartDAO machinePartDAO,MachineConsumablesDAO machineConsumablesDAO,Tracking tracking,
                                                               List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList,
                                                               List<MachinePartQuantityEntity> machinePartQuantityEntityList,
                                                               String customDescription) {
            this.machinePartDAO = machinePartDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.machinePartQuantityEntityList = machinePartQuantityEntityList;
            this.trackingActivity = tracking;
            this.machineConsumablesQuantityEntityList = machineConsumablesQuantityEntityList;
            this.customDescription = customDescription;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (machinePartQuantityEntityList != null){
                for (MachinePartQuantityEntity machinePartQuantity:
                        machinePartQuantityEntityList) {
                    machinePartDAO.insert(machinePartQuantity);
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
           new InsertMachineConsumablesQuantity(machineConsumablesDAO,
                   trackingActivity,machineConsumablesQuantityEntityList,customDescription).execute();
        }
    }

    public class InsertReceivedConsumablesQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        MachineConsumablesDAO machineConsumablesDAO;
        PartDAO partDAO;
        MachinePartDAO machinePartDAO;
        ActivityDAO activityDAO;
        List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList;
        List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList;
        Tracking tracking;
        ActivityEntity activityEntity;
        String customDescription;

        public InsertReceivedConsumablesQuantityAndStop(PartDAO partDAO,
                                                        ActivityDAO activityDAO,
                                                        MachinePartDAO machinePartDAO,
                                                        MachineConsumablesDAO machineConsumablesDAO,
                                                        List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList,
                                                        List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList,
                                                        Tracking tracking,
                                                        String customDescription) {
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.receivedConsumablesQuantityEntityList = receivedConsumablesQuantityEntityList;
            this.receivedProductQuantityEntityList = receivedProductQuantityEntityList;
            this.tracking = tracking;
            this.partDAO = partDAO;
            this.machinePartDAO = machinePartDAO;
            this.activityDAO = activityDAO;
            this.customDescription = customDescription;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertReceivedProductQuantityAndStop(machineConsumablesDAO,activityDAO,
                    receivedProductQuantityEntityList,tracking,customDescription).execute();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (receivedConsumablesQuantityEntityList !=null){
                for (ReceivedConsumablesQuantityEntity receivedConsumablesQuantityEntity :
                        receivedConsumablesQuantityEntityList){
                    machineConsumablesDAO.insert(receivedConsumablesQuantityEntity);
                }
            }
            return null;
        }
    }

    public class InsertReceivedProductQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        MachineConsumablesDAO machineConsumablesDAO;
        PartDAO partDAO;
        MachinePartDAO machinePartDAO;
        ActivityDAO activityDAO;
        List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList;
        Tracking tracking;
        ActivityEntity activityEntity;
        String customDescription;

        public InsertReceivedProductQuantityAndStop(MachineConsumablesDAO machineConsumablesDAO,
                                                    ActivityDAO activityDAO,
                                                    List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList,
                                                    Tracking tracking,
                                                    String customDescription) {
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.activityDAO = activityDAO;
            this.receivedProductQuantityEntityList = receivedProductQuantityEntityList;
            this.tracking = tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            //Make sure the activityEntityGlobal is updated
            ActivityEntity newActivityEntity = new ActivityEntity();
            newActivityEntity.setMachineId(this.activityEntity.getMachineId());
            newActivityEntity.setWorkerId(this.activityEntity.getWorkerId());
            newActivityEntity.setClientId(this.activityEntity.getClientId());
            if (customDescription != null && customDescription != ""){
                this.activityEntity.setCustomDescription(customDescription);
            }
            this.activityEntity.setEndDateTime(Calendar.getInstance().getTime());
            stop(this.activityEntity,tracking);
            tracking.activityViewModel.setActivityViewModel(newActivityEntity);
            tracking.taskViewModel.setTask(null);
            tracking.refreshTaskButtons();
            switch (tracking.activityViewModel.fragmentNameGlobal) {
                case "Task":
                    tracking.taskViewModel.setupButtons(tracking.activityViewModel.viewGlobal,
                            tracking.activityViewModel.fragmentNameGlobal, tracking.activityViewModel.taskEntityListGlobal);
                    return;
                default:
                    return;
            }
        }

        @Override
        protected Void doInBackground(Void... voids) {
            this.activityEntity = tracking.activityViewModel.activityEntityGlobal;
            if (receivedProductQuantityEntityList !=null){
                for (ReceivedProductQuantityEntity receivedProductQuantityEntity :
                        receivedProductQuantityEntityList){
                    machineConsumablesDAO.insert(receivedProductQuantityEntity);
                }
            }
            return null;
        }
    }


    public class InsertReceivedMachinePartsQuantityAndStop extends  AsyncTask<Void,Void,Void> {
        MachinePartDAO machinePartDAO;
        PartDAO partDAO;
        ActivityDAO activityDAO;
        MachineConsumablesDAO machineConsumablesDAO;
        List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntityList;
        List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList;
        List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList;
        String customDescription;
        Tracking tracking;

        public InsertReceivedMachinePartsQuantityAndStop(PartDAO partDAO,
                                                         ActivityDAO activityDAO,
                                                         MachinePartDAO machinePartDAO,
                                                         MachineConsumablesDAO machineConsumablesDAO,
                                                         List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntityList,
                                                         List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList,
                                                         List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList,
                                                         Tracking tracking,
                                                         String customDescription) {
            this.machinePartDAO = machinePartDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.activityDAO = activityDAO;
            this.partDAO = partDAO;
            this.receivedMachinePartQuantityEntityList = receivedMachinePartQuantityEntityList;
            this.receivedConsumablesQuantityEntityList = receivedConsumablesQuantityEntityList;
            this.receivedProductQuantityEntityList = receivedProductQuantityEntityList;
            this.tracking = tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertReceivedConsumablesQuantityAndStop(partDAO,
                    activityDAO,
                    machinePartDAO,
                    machineConsumablesDAO,
                    receivedConsumablesQuantityEntityList,
                    receivedProductQuantityEntityList,
                    tracking,
                    customDescription).execute();
            super.onPostExecute(aVoid);
        }
        @Override
        protected Void doInBackground(Void... voids) {
            if (receivedMachinePartQuantityEntityList !=null){
                for (ReceivedMachinePartQuantityEntity receivedMachinePartQuantityEntity :
                        receivedMachinePartQuantityEntityList){
                    machinePartDAO.insert(receivedMachinePartQuantityEntity);
                }
            }
            return null;
        }
    }

    public class InsertDeliveredPartsQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        MachinePartDAO machinePartDAO;
        PartDAO partDAO;
        ActivityDAO activityDAO;
        MachineConsumablesDAO machineConsumablesDAO;
        List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList;
        List<DeliveringPartQuantityEntity> deliveredPartQuantityEntityList;
        String customDescription;
        Tracking tracking;

        public InsertDeliveredPartsQuantityAndStop(PartDAO partDAO,
                                                          ActivityDAO activityDAO,
                                                          MachinePartDAO machinePartDAO,
                                                          MachineConsumablesDAO machineConsumablesDAO,
                                                          List<DeliveringPartQuantityEntity> deliveredPartQuantityEntityList,
                                                          List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList,
                                                          Tracking tracking,
                                                          String customDescription) {
            this.machinePartDAO = machinePartDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.activityDAO = activityDAO;
            this.partDAO = partDAO;
            this.deliveredConsumablesQuantityEntityList=deliveredConsumablesQuantityEntityList;
            this.deliveredPartQuantityEntityList = deliveredPartQuantityEntityList;
            this.tracking = tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (deliveredPartQuantityEntityList !=null){
                for (DeliveringPartQuantityEntity deliveringPartQuantityEntity :
                        deliveredPartQuantityEntityList){
                    machinePartDAO.insert(deliveringPartQuantityEntity);
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertDeliveredConsumablesQuantityAndStop(partDAO,
                    activityDAO,
                    machinePartDAO,
                    machineConsumablesDAO,
                    deliveredConsumablesQuantityEntityList,
                    tracking,
                    customDescription).execute();
            super.onPostExecute(aVoid);
        }
    }


    public class InsertDeliveredConsumablesQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        MachinePartDAO machinePartDAO;
        PartDAO partDAO;
        ActivityDAO activityDAO;
        MachineConsumablesDAO machineConsumablesDAO;
        List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList;
        String customDescription;
        Tracking tracking;
        ActivityEntity activityEntity;

        public InsertDeliveredConsumablesQuantityAndStop(PartDAO partDAO,
                                                          ActivityDAO activityDAO,
                                                          MachinePartDAO machinePartDAO,
                                                          MachineConsumablesDAO machineConsumablesDAO,
                                                          List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList,
                                                          Tracking tracking,
                                                          String customDescription) {
            this.machinePartDAO = machinePartDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.activityDAO = activityDAO;
            this.partDAO = partDAO;
            this.deliveredConsumablesQuantityEntityList=deliveredConsumablesQuantityEntityList;
            this.tracking = tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            this.activityEntity = tracking.activityViewModel.activityEntityGlobal;
            if (deliveredConsumablesQuantityEntityList !=null){
                for (DeliveringConsumablesQuantityEntity deliveringConsumablesQuantityEntity :
                        deliveredConsumablesQuantityEntityList){
                    machinePartDAO.insert(deliveringConsumablesQuantityEntity);
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            ActivityEntity activityEntity = this.activityEntity;
            ActivityEntity newActivityEntity = new ActivityEntity();
            newActivityEntity.setMachineId(activityEntity.getMachineId());
            newActivityEntity.setWorkerId(activityEntity.getWorkerId());
            newActivityEntity.setClientId(activityEntity.getClientId());
            if (customDescription != null && customDescription != "") {
                activityEntity.setCustomDescription(customDescription);
            }
            activityEntity.setEndDateTime(Calendar.getInstance().getTime());
            tracking.activityViewModel.stop(activityEntity, tracking);
            tracking.activityViewModel.setActivityViewModel(newActivityEntity);
            tracking.taskViewModel.setTask(null);
            tracking.refreshTaskButtons();
            switch (tracking.activityViewModel.fragmentNameGlobal) {
                case "Task":
                    tracking.taskViewModel.setupButtons(tracking.activityViewModel.viewGlobal,
                            tracking.activityViewModel.fragmentNameGlobal, tracking.activityViewModel.taskEntityListGlobal);
                    return;
                default:
                    return;
            }
        }
    }


        public class InsertDeliveredMachinePartsQuantityAndStop extends  AsyncTask<Void,Void,Void>{
            MachinePartDAO machinePartDAO;
            PartDAO partDAO;
            ActivityDAO activityDAO;
            MachineConsumablesDAO machineConsumablesDAO;
            List<DeliveringMachinePartQuantityEntity> deliveredMachinePartQuantityEntityList;
            List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList;
            List<DeliveringPartQuantityEntity> deliveredPartQuantityEntityList;
            String customDescription;
            Tracking tracking;

            public InsertDeliveredMachinePartsQuantityAndStop(PartDAO partDAO,
                                                             ActivityDAO activityDAO,
                                                             MachinePartDAO machinePartDAO,
                                                             MachineConsumablesDAO machineConsumablesDAO,
                                                              List<DeliveringPartQuantityEntity> deliveredPartQuantityEntityList,
                                                              List<DeliveringConsumablesQuantityEntity> deliveredConsumablesQuantityEntityList,
                                                              List<DeliveringMachinePartQuantityEntity> deliveredMachinePartQuantityEntityList,
                                                             Tracking tracking,
                                                             String customDescription) {
                this.machinePartDAO = machinePartDAO;
                this.machineConsumablesDAO = machineConsumablesDAO;
                this.activityDAO = activityDAO;
                this.partDAO = partDAO;
                this.deliveredMachinePartQuantityEntityList = deliveredMachinePartQuantityEntityList;
                this.deliveredConsumablesQuantityEntityList=deliveredConsumablesQuantityEntityList;
                this.deliveredPartQuantityEntityList = deliveredPartQuantityEntityList;
                this.tracking = tracking;
                this.customDescription = customDescription;
            }

            @Override
            protected Void doInBackground(Void... voids) {
                if (deliveredMachinePartQuantityEntityList !=null){
                    for (DeliveringMachinePartQuantityEntity deliveringMachinePartQuantityEntity :
                            deliveredMachinePartQuantityEntityList){
                        machinePartDAO.insert(deliveringMachinePartQuantityEntity);
                    }
                }
                return null;
            }

            @Override
            protected void onPostExecute(Void aVoid) {
                new InsertDeliveredPartsQuantityAndStop(partDAO,
                        activityDAO,
                        machinePartDAO,
                        machineConsumablesDAO,
                        deliveredPartQuantityEntityList,
                        deliveredConsumablesQuantityEntityList,
                        tracking,
                        customDescription).execute();
                super.onPostExecute(aVoid);
            }
    }

    public class InsertDeliveringProductQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        ProductDAO productDAO;
        ActivityDAO activityDAO;
        ActivityEntity activityEntity;
        List<DeliveringProductQuantityEntity> deliveringProductQuantityEntities;
        List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntities;
        List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntities;
        List<DeliveringPartQuantityEntity> deliveringPartQuantityEntities;
        Tracking tracking;

        String customDescription ;
        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertDeliveredMachinePartsQuantityAndStop(partDAO,
                    activityDAO,
                    machinePartDAO,
                    machineConsumablesDAO,
                    deliveringPartQuantityEntities,
                    deliveringConsumablesQuantityEntities,
                    deliveringMachinePartQuantityEntities,
                    tracking,
                    customDescription).execute();

        }

        @Override
        protected Void doInBackground(Void... voids) {

            if (deliveringProductQuantityEntities !=null){
                for (DeliveringProductQuantityEntity deliveringProductQuantityEntity :
                        deliveringProductQuantityEntities){
                    this.productDAO.insert(deliveringProductQuantityEntity);
                }
            }
            return null;
        }

        public InsertDeliveringProductQuantityAndStop(ProductDAO productDAO,ActivityDAO activityDAO,
                                                      List<DeliveringProductQuantityEntity> deliveringProductQuantityEntities,
                                                      List<DeliveringPartQuantityEntity> deliveringPartQuantityEntityList,
                                                      List<DeliveringConsumablesQuantityEntity> deliveringConsumablesQuantityEntityList,
                                                      List<DeliveringMachinePartQuantityEntity> deliveringMachinePartQuantityEntityList,
                                                      Tracking tracking,String customDescription) {
            this.productDAO = productDAO;
            this.activityDAO = activityDAO;
            this.deliveringProductQuantityEntities = deliveringProductQuantityEntities;
            this.tracking = tracking;
            this.customDescription = customDescription;
            this.deliveringConsumablesQuantityEntities = deliveringConsumablesQuantityEntityList;
            this.deliveringMachinePartQuantityEntities = deliveringMachinePartQuantityEntityList;
            this.deliveringPartQuantityEntities = deliveringPartQuantityEntityList;
        }
    }

    public class InsertReceivedPartsQuantityAndStop extends  AsyncTask<Void,Void,Void>{
        PartDAO partDAO;

        MachinePartDAO machinePartDAO;
        MachineConsumablesDAO machineConsumablesDAO;
        ActivityDAO activityDAO;
        List<ReceivedPartQuantityEntity> receivedPartQuantityEntityList;
        List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntityList;
        List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList;
        List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList;
        Tracking tracking;
        String customDescription;

        public InsertReceivedPartsQuantityAndStop(PartDAO partDAO,
                                                  ActivityDAO activityDAO,
                                                  MachinePartDAO machinePartDAO,
                                                  MachineConsumablesDAO machineConsumablesDAO,
                                                  List<ReceivedPartQuantityEntity> receivedPartQuantityEntityList,
                                                  List<ReceivedMachinePartQuantityEntity> receivedMachinePartQuantityEntityList,
                                                  List<ReceivedConsumablesQuantityEntity> receivedConsumablesQuantityEntityList,
                                                  List<ReceivedProductQuantityEntity> receivedProductQuantityEntityList,
                                                  Tracking tracking,
                                                  String customDescription) {
            this.partDAO = partDAO;
            this.activityDAO = activityDAO;
            this.receivedPartQuantityEntityList = receivedPartQuantityEntityList;
            this.receivedMachinePartQuantityEntityList = receivedMachinePartQuantityEntityList;
            this.receivedConsumablesQuantityEntityList = receivedConsumablesQuantityEntityList;
            this.receivedProductQuantityEntityList = receivedProductQuantityEntityList;
            this.machinePartDAO = machinePartDAO;
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.tracking = tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertReceivedMachinePartsQuantityAndStop(partDAO,activityDAO,machinePartDAO,machineConsumablesDAO,
                    receivedMachinePartQuantityEntityList,receivedConsumablesQuantityEntityList,receivedProductQuantityEntityList,
                    tracking,customDescription).execute();
            super.onPostExecute(aVoid);
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (receivedPartQuantityEntityList !=null){
                for (ReceivedPartQuantityEntity receivedPartQuantityEntity :
                        receivedPartQuantityEntityList){
                    partDAO.insert(receivedPartQuantityEntity);
                }
            }
            return null;
        }
    }

    public class InsertMachineConsumablesQuantity extends  AsyncTask<Void,Void,Void>{
        MachineConsumablesDAO machineConsumablesDAO;
        List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList;
        Tracking trackingActivity;
        String customDescription;
        ActivityEntity activityEntity;

        public InsertMachineConsumablesQuantity(MachineConsumablesDAO machineConsumablesDAO,Tracking tracking,List<MachineConsumablesQuantityEntity> machineConsumablesQuantityEntityList,String customDescription) {
            this.machineConsumablesDAO = machineConsumablesDAO;
            this.machineConsumablesQuantityEntityList = machineConsumablesQuantityEntityList;
            this.trackingActivity =tracking;
            this.customDescription = customDescription;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (machineConsumablesQuantityEntityList != null){
                for (MachineConsumablesQuantityEntity machineConsumablesQuantity:
                        machineConsumablesQuantityEntityList) {
                    machineConsumablesDAO.insert(machineConsumablesQuantity);
                }
            }
            this.activityEntity = trackingActivity.activityViewModel.activityEntityGlobal;
            if (this.trackingActivity.activityViewModel != null &&
            this.trackingActivity.activityViewModel.activityEntityGlobal != null && this.trackingActivity.activityViewModel.activityEntityGlobal.getAndroidId() >-1){
                if (this.trackingActivity.activityViewModel.activityEntityGlobal.getCountOfProduct() >0){
                    this.activityEntity.setCountOfProduct(this.trackingActivity.activityViewModel.activityEntityGlobal.getCountOfProduct());
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {

            ActivityEntity activityEntity = this.activityEntity;
            ActivityEntity newActivityEntity = new ActivityEntity();
            newActivityEntity.setMachineId(activityEntity.getMachineId());
            newActivityEntity.setWorkerId(activityEntity.getWorkerId());
            newActivityEntity.setClientId(activityEntity.getClientId());

            activityEntity.setEndDateTime(Calendar.getInstance().getTime());
            if (customDescription != null && customDescription != ""){
                activityEntity.setCustomDescription(customDescription);
            }
            trackingActivity.activityViewModel.stop(activityEntity, trackingActivity);
            trackingActivity.activityViewModel.setActivityViewModel(newActivityEntity);
            trackingActivity.taskViewModel.setTask(null);
            trackingActivity.refreshTaskButtons();
            switch (trackingActivity.activityViewModel.fragmentNameGlobal) {
                case "Task":
                    trackingActivity.taskViewModel.setupButtons(trackingActivity.activityViewModel.viewGlobal,
                            trackingActivity.activityViewModel.fragmentNameGlobal, trackingActivity.activityViewModel.taskEntityListGlobal);
                    return;
                default:
                    return;
            }
        }
    }


    public class StopActivity extends AsyncTask<Void,Void,Void>{
        ActivityDAO activityDAO;
        ActivityEntity activity;
        MachineDAO machineDAO;
        TaskDAO taskDAO;
        ClientDAO clientDAO;
        ProductDAO   productDAO;
        WorkerDAO workerDAO;

        public StopActivity(ActivityDAO activityDAO, ActivityEntity activityEntity,WorkerDAO workerDAO,ClientDAO clientDAO,MachineDAO machineDAO,TaskDAO
                taskDAO,ProductDAO productDAO) {
            this.activityDAO = activityDAO;
            this.activity = activityEntity;
            this.workerDAO = workerDAO;
            this.clientDAO = clientDAO;
            this.machineDAO = machineDAO;
            this.taskDAO = taskDAO;
            this.productDAO = productDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            if (activity.getServerId() == -1){
                WorkerEntity workerEntity = workerDAO.getSingleWorkerUsingId(activity.getWorkerId());
                ClientEntity clientEntity = clientDAO.getSingleClientUsingId(activity.getClientId());
                MachineEntity machineEntity = machineDAO.getSingleMachineUsingId(activity.getMachineId());
                TaskEntity taskEntity = taskDAO.getSingleTaskUsingId(activity.getTaskId());
                ProductEntity productEntity = productDAO.getSingleProductUsingId(activity.getProductId());
                tracking.workerViewModel.setWorkerEntity(workerEntity);
                tracking.taskViewModel.setTask(taskEntity);
                tracking.clientViewModel.setClient(clientEntity);
                tracking.machineViewModel.setMachine(machineEntity);
                tracking.productViewModel.setProductEntity(productEntity);
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new StopActivityAsyncTask(activityDAO,workerDAO,clientDAO,machineDAO,taskDAO,productDAO).execute(activity);
        }
    }

    public static  class AllProductsDelivered{
        public int productId=-1;
        public String productName;
        public int productType =-1;
        public String unitName;

        public int getProductId() {
            return productId;
        }

        public void setProductId(int productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public int getProductType() {
            return productType;
        }

        public void setProductType(int productType) {
            this.productType = productType;
        }

        public String getUnitName() {
            return unitName;
        }

        public void setUnitName(String unitName) {
            this.unitName = unitName;
        }

        public AllProductsDelivered(int productId, String productName, int productType, String unitName) {
            this.productId = productId;
            this.productName = productName;
            this.productType = productType;
            this.unitName = unitName;
        }
    }
    public static class AllPartsDelivered {
        //Part Type :1 = MachineParts
        //Part Type: 2 = Parts
        //Part Type: 3 = Consumbales . Need to set up
        //Part Type: 4 = Product
        public int partId=-1;
        public String partName;
        public int partType =-1;
        public String unitName;

        public AllPartsDelivered(int partId, String partName, int partType, String unitName) {
            this.partId = partId;
            this.partName = partName;
            this.partType = partType;
            this.unitName = unitName;
        }

        public int getPartId() {
            return partId;
        }

        public void setPartId(int partId) {
            this.partId = partId;
        }

        public String getPartName() {
            return partName;
        }

        public void setPartName(String partName) {
            this.partName = partName;
        }

        public int getPartType() {
            return partType;
        }

        public void setPartType(int partType) {
            this.partType = partType;
        }

        public String getUnitName() {
            return unitName;
        }

        public void setUnitName(String unitName) {
            this.unitName = unitName;
        }
    }

    public static class AllPartsReceived {
        //Part Type :1 = MachineParts
        //Part Type: 2 = Parts
        //Part Type: 3 = Consumbales . Need to set up
        public int partId=-1;
        public String partName;
        public int partType =-1;
        public String unitName;

        public AllPartsReceived(int partId, String partName, int partType, String unitName) {
            this.partId = partId;
            this.partName = partName;
            this.partType = partType;
            this.unitName = unitName;
        }

        public int getPartId() {
            return partId;
        }

        public void setPartId(int partId) {
            this.partId = partId;
        }

        public String getPartName() {
            return partName;
        }

        public void setPartName(String partName) {
            this.partName = partName;
        }

        public int getPartType() {
            return partType;
        }

        public void setPartType(int partType) {
            this.partType = partType;
        }

        public String getUnitName() {
            return unitName;
        }

        public void setUnitName(String unitName) {
            this.unitName = unitName;
        }
    }

    public static class MachinePartsAndConsumables{
        public int itemId =-1;
        public String itemName;
        public int itemType=-1;
        public String unitName;

        public MachinePartsAndConsumables(int itemId, String itemName, int itemType, String unitName) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.itemType = itemType;
            this.unitName = unitName;
        }

        public int getItemId() {

            return itemId;
        }

        public void setItemId(int itemId) {
            this.itemId = itemId;
        }

        public String getItemName() {
            return itemName;
        }

        public void setItemName(String itemName) {
            this.itemName = itemName;
        }

        public int getItemType() {
            return itemType;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }

        public String getUnitName() {
            return unitName;
        }

        public void setUnitName(String unitName) {
            this.unitName = unitName;
        }

    }
    public static class CustomItemExpandable{
        public int GroupPosition;
        public int ChildPosition;
        public int Value;
    }
}



