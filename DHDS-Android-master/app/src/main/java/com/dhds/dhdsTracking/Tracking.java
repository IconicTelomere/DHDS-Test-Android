package com.dhds.dhdsTracking;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ExpandableListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import androidx.viewpager.widget.ViewPager;

import com.dhds.Volley.IJsonRequestErrorHandler;
import com.dhds.dhds.Core;
import com.dhds.dhds.ExpandableListAdapter;
import com.dhds.dhds.TabFragmentAdapter;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.ViewModel.ClientViewModel;
import com.dhds.dhdsTracking.data.ViewModel.MachineViewModel;
import com.dhds.dhdsTracking.data.ViewModel.PartViewModel;
import com.dhds.dhdsTracking.data.ViewModel.ProductViewModel;
import com.dhds.dhdsTracking.data.ViewModel.TaskViewModel;
import com.dhds.dhdsTracking.data.ViewModel.WorkerViewModel;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesQuantityEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartQuantityEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.WorkerEntity;
import com.google.android.material.tabs.TabLayout;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class Tracking extends AppCompatActivity implements Machine.MachineFragmentListener, Client.ClientFragmentListener, Worker.WorkerFragmentListener, Task.TaskFragmentListener {
    public ViewPager viewPager;
    //ViewModels stores
    //1) Database Connections
    //2) Variable's states
    public ActivityViewModel activityViewModel;
    public ClientViewModel clientViewModel;
    public WorkerViewModel workerViewModel;
    public MachineViewModel machineViewModel;
    public TaskViewModel taskViewModel;
    public ProductViewModel productViewModel;
    public PartViewModel partViewModel;
    public int clickedTaskId = -1;
    public boolean refreshStarted = false;
    public boolean initialRefreshStarted = false;
    //These two variables are for the Tab layout of the menu
    TabLayout tabLayout;
    //Fragments
    private Machine machineFragment;
    private ActivityEntity activityEntity;

    public ProgressDialog pd;

    private TextView breadCrumbsTextView;
    private FrameLayout breadCrumbsLayout;
    private Core core = new Core();

    //This method is to handle the items selected from the 3 dots on action bar
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.item1:
                Toast.makeText(this, "Succesfully Signed out", Toast.LENGTH_LONG).show();
                SignOut();
                return true;
            case R.id.item2:
                if (core.isDeviceConnectedToTheWifi(getApplicationContext())) {
                    Toast.makeText(this, "Wifi is Connected", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this,"Wifi is not Connected",Toast.LENGTH_LONG).show();
                }
                return  true ;
            case R.id.item3:
                //Refresh teh data
                if (core.isDeviceConnectedToTheWifi(getApplicationContext())){
                    RefreshAllData();
                    //Refresh
                }
                else {
                    Toast.makeText(this,"Wifi is not Connected",Toast.LENGTH_LONG).show();
                }
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("initialRefreshStarted", this.initialRefreshStarted);
    }

    public void RefreshAllData(){
        activityViewModel.syncActivityData(this);
        refreshData();
        //First get the list of activities which hasn't been started in the server
        //Start those activities in the server
        //Get the list of activities which has been stopped locally but not in server
        //Stop those activities in teh server
        //Refresh all other data
    }
    public void ShowRefreshCompleteNotification(){
        pd.dismiss();
    }
    public void ShowRefreshIncompleteCompleteNotification(String message){
        Toast.makeText(this,"Refresh failed: "+message,Toast.LENGTH_LONG).show();

    }

    public void SignOut(){
        MasterKey mainKey = null;
        SharedPreferences mprefs = null;

        try {
            mainKey = new MasterKey.Builder(getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            mprefs = EncryptedSharedPreferences.create(getApplicationContext(),getApplicationContext().getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            SharedPreferences.Editor editor = mprefs.edit();
           editor.clear();
            editor.apply();
            Intent intent = new Intent(this,Login.class);
            startActivity(intent);
        } catch (GeneralSecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null) {
            this.initialRefreshStarted = savedInstanceState.getBoolean("initialRefreshStarted");
        }

        setContentView(R.layout.activity_tracking);

        //setting title and logo in the top action bar
        Toolbar toolbar = findViewById(R.id.toolbarDHDS);
        setSupportActionBar(toolbar);
        SharedPreferences devicePref = getApplicationContext().getSharedPreferences( getApplicationContext().getResources().getString(R.string.devicePref),Context.MODE_PRIVATE);
        String deviceName = devicePref.getString(getApplicationContext().getResources().getString(R.string.deviceName),null);
        getSupportActionBar().setTitle("DHDS - "+deviceName);

        //setting up the Viewpager (Tabbed navigation)
        viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new TabFragmentAdapter(getSupportFragmentManager()));
        tabLayout = findViewById(R.id.tabLayout);
        tabLayout.setupWithViewPager(viewPager);

        //Initialising the fragments
        machineFragment = new Machine();


        //Initialising the ViewModel which will responsible to track all the data
        activityViewModel = new ViewModelProvider(this).get(ActivityViewModel.class);
        machineViewModel = new ViewModelProvider(this).get(MachineViewModel.class);
        clientViewModel = new ViewModelProvider(this).get(ClientViewModel.class);
        workerViewModel = new ViewModelProvider(this).get(WorkerViewModel.class);
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        productViewModel = new ViewModelProvider(this).get(ProductViewModel.class);
        partViewModel = new ViewModelProvider(this).get(PartViewModel.class);
        //Initialising BreadCrumbs
        breadCrumbsTextView = findViewById(R.id.breadcrumbs);
        breadCrumbsLayout = findViewById(R.id.breadcrumbLayout);
        //Initialising the activityEntity

        core = new Core();
        updateBreadCrumbs();

        //RefreshData() is the method which makes api call to the server and refreshes the data if wifi is available
        if (!this.initialRefreshStarted) {
            RefreshAllData();
        }

        //Listener which is triggered when User navigates to another page
        viewPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override
            public void onPageSelected(int position) {
                ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
                final Context context = getApplication().getApplicationContext();
                //This is the logic which prevents user from moving to another page unless the pre-requisite values are selected
                super.onPageSelected(position);
                int targetPosition = position;
                if (position != 4) {
                    if (position > 0) {
                        if (activityEntity.getMachineId() < 0) {
                            Toast.makeText(context, "Please select a Machine before proceeding to next step", Toast.LENGTH_LONG).show();
                            targetPosition = 0;
                        } else {
                            if (position > 1) {
                                if (activityEntity.getWorkerId() < 0) {
                                    Toast.makeText(context, "Please select a Worker before proceeding to next step", Toast.LENGTH_LONG).show();
                                    targetPosition = 1;
                                }
                                if (position > 2) {
                                    if (activityEntity.getClientId() < 0) {
                                        Toast.makeText(context, "Please select a Client before proceeding to next step", Toast.LENGTH_LONG).show();
                                        targetPosition = 2;
                                    }
                                }
                            }
                        }
                    }
                }
                breadCrumbsLayout.setVisibility(FrameLayout.VISIBLE);
                breadCrumbsLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
                viewPager.setCurrentItem(targetPosition);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
            }
        });
    }


    //Refresh all the tables if the device is connected to the wifi
    public void refreshData() {
        Context context = getApplicationContext();
        if (core.isDeviceConnectedToTheWifi(context)) {
            pd = ProgressDialog.show(this, "Please wait..", "Refreshing data", true,
                    false);

            refreshStarted = true;
            initialRefreshStarted = true;

            if (activityViewModel != null && activityViewModel.currentActivityEntity != null ){

                machineViewModel.setMachine(null);
                clientViewModel.setClient(null);
                taskViewModel.setTask(null);
                productViewModel.setProductEntity(null);
                workerViewModel.setWorkerEntity(null);
                resetActivity();
            }

            IJsonRequestErrorHandler errorHandler = () -> pd.dismiss();
            //This will start a chain of Refreshing data
            machineViewModel.refreshMachineData(this, errorHandler);
        }
        else {
            ShowRefreshIncompleteCompleteNotification("Wifi is not Connected");
        }
    }

    //this is to handle the back button click
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK){
            int currentPage = viewPager.getCurrentItem();
            //if user is in machine page then minimize the app
            if (currentPage == 0){
                this.moveTaskToBack(true);
            }
            //else go back to the other page
            else{
                int backPage = currentPage-1;
                viewPager.setCurrentItem(backPage);
            }
            return true;
        }
        else {
            return super.onKeyDown(keyCode, event);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.actionbar,menu);
        return  true;
    }


    //Listener which will be triggered when Machine button is clicked
    @Override
    public void onMachineSelected(int machineId,String machineName) {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        if (activityEntity != null && activityEntity.getMachineId() != machineId) {
            activityEntity.setMachineId(machineId);
            MachineEntity machine = new MachineEntity();
            machine.setId(machineId);
            machine.setName(machineName);
            machineViewModel.setMachine(machine);
            clearCurrentWorker();
            activityViewModel.setActivityViewModel(activityEntity);
            updateBreadCrumbs();
        }
        viewPager.setCurrentItem(1);
    }

    public void resetActivity() {
        activityViewModel.currentActivityEntity = new ActivityEntity();
        activityViewModel.activityEntityGlobal  = new ActivityEntity();
        viewPager.setCurrentItem(0);
        updateBreadCrumbs();
    }

    //Listener which will be triggered when Client button is clicked
    @Override
    public void onClientSelected(int clientId, String clientName) {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();

        activityEntity.setClientId(clientId);
        activityViewModel.setActivityViewModel(activityEntity);
        ClientEntity clientEntity = new ClientEntity(clientId, clientName);
        clientViewModel.setClient(clientEntity);
        clearCurrentTask();
        updateBreadCrumbs();
        viewPager.setCurrentItem(3);
    }

    public ExpandableListView GetExpandableListView(List<String> listDataHeader, HashMap<String,List<String>> listDataChild
            ,AppCompatActivity tracking){
        ExpandableListAdapter listAdapter = new ExpandableListAdapter(tracking,listDataHeader,listDataChild);
        LayoutInflater inflater = tracking.getLayoutInflater();
        View view = inflater.inflate(R.layout.expandable_list_view,null,false);
        ExpandableListView expListView = (ExpandableListView) view.findViewById(R.id.lvExp);

        expListView.setAdapter(listAdapter);
        return expListView;
    }

    //Listener which will be triggered when Task button is clicked
    @Override
    public void onTaskSelected(int taskId, String taskName,int productId,String productName,String invoiceId) {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        activityEntity.setAndroidId(0);
        activityEntity.setTaskId(taskId);
        activityEntity.setStartDateTime(Calendar.getInstance().getTime());
        activityEntity.setProductId(productId);
        if (invoiceId != null && invoiceId.trim() !=""){
            activityEntity.setInvoiceId(invoiceId.trim());
        }
        TaskEntity taskEntity = new TaskEntity(taskId, taskName);
        ProductEntity productEntity = new ProductEntity(productId,productName);
        productViewModel.setProductEntity(productEntity);
        taskViewModel.setTask(taskEntity);
        activityViewModel.setActivityViewModel(activityEntity);
        activityViewModel.start(activityEntity,this);
        updateBreadCrumbs();
    }

    public void refreshTaskButtons() {
        viewPager.getAdapter().notifyDataSetChanged();
        updateBreadCrumbs();
    }

    //Listener which will be triggered when Worker button is clicked
    @Override
    public void onWorkerSelected(int workerId, String workerName) {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        activityEntity.setWorkerId(workerId);
        WorkerEntity workerEntity = new WorkerEntity(workerId, workerName);
        workerViewModel.setWorkerEntity(workerEntity);
        clearCurrentClient();
        activityViewModel.setActivityViewModel(activityEntity);
        updateBreadCrumbs();
        viewPager.setCurrentItem(2);
    }

    public void clearCurrentTask() {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        taskViewModel.setTask(null);
        refreshTaskButtons();
        activityEntity.setTaskId(-1);
        activityViewModel.setActivityViewModel(activityEntity);

    }

    public void clearCurrentClient() {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        clientViewModel.setClient(null);
        activityEntity.setClientId(-1);
        clearCurrentTask();
        activityViewModel.setActivityViewModel(activityEntity);
    }

    public void clearCurrentWorker() {
        ActivityEntity activityEntity = activityViewModel.getCurrentActivityEntity();
        workerViewModel.setWorkerEntity(null);
        activityEntity.setWorkerId(-1);
        clearCurrentClient();
        activityViewModel.setActivityViewModel(activityEntity);
    }

    public String getBreadCrumbString() {
        StringBuilder str = core.getBreadCrumbStringName(machineViewModel.getMachine(), clientViewModel.getClient(), workerViewModel.getWorkerEntity(), taskViewModel.getTask());
        return str.toString();
    }

    public void updateBreadCrumbs() {
        breadCrumbsTextView.setText("   "+getBreadCrumbString());
    }
}

