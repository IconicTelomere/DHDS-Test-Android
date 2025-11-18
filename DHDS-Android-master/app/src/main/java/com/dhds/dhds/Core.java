package com.dhds.dhds;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.dhds.dhdsTracking.Client;
import com.dhds.dhdsTracking.Machine;
import com.dhds.dhdsTracking.Task;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.Worker;
import com.dhds.dhdsTracking.data.ViewModel.ActivityViewModel;
import com.dhds.dhdsTracking.data.ViewModel.TaskViewModel;
import com.dhds.dhdsTracking.data.model.ActivityEntity;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;
import com.dhds.dhdsTracking.data.model.WorkerEntity;

import java.io.IOException;
import java.lang.reflect.Method;
import java.security.GeneralSecurityException;
import java.util.Calendar;
import java.util.List;

public class Core {

    public Core(){
    }

    public void ButtonClicked(View view, int buttonId, String fragmentName,String buttonName){
        switch (fragmentName){
            case "Machine":
                Machine.getInstance().MachineButtonClicked(view,buttonId,buttonName);
                return;
            case "Client":
                Client.getInstance().ClientSelected(view,buttonId,buttonName);
                return;
            case "Worker":
                Worker.getInstance().WorkerSelected(view, buttonId, buttonName);
                return;
            case "Task":
                Task.getInstance().TaskSelected(view, buttonId, buttonName);
                return;
            default:
                return;
        }
    }

    public MasterKey getMasterKey(Context context){
        MasterKey mainKey = null;
        try {
             mainKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
        } catch (GeneralSecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return mainKey;
    }

    public SharedPreferences getSharedPreferences(Context context,String name){
        MasterKey mainKey = getMasterKey(context);
        SharedPreferences sharedPreferences = null;
        if (mainKey != null){
            try {
                sharedPreferences = EncryptedSharedPreferences.create(context,"Tokens",mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            } catch (GeneralSecurityException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
       return sharedPreferences;
    }

    public boolean isDeviceConnectedToTheWifi(Context context) {
        ConnectivityManager connManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (mWifi.isConnected() || this.isMobileDataEnabled(context)){
            return true;
        }
         else {
            return false;
        }
    }

    private boolean isMobileDataEnabled(Context context){
        boolean mobileDataEnabled = false;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        try {
            Class cmClass = Class.forName(cm.getClass().getName());
            Method method = cmClass.getDeclaredMethod("getMobileDataEnabled");
            method.setAccessible(true);

            mobileDataEnabled = (Boolean)method.invoke(cm);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mobileDataEnabled;
    }

    public StringBuilder getBreadCrumbStringName(MachineEntity machine, ClientEntity client, WorkerEntity worker, TaskEntity task) {
        StringBuilder str = new StringBuilder();
        if (machine != null && machine.getName() != null && !machine.getName().isEmpty()) {
            str.append(machine.getName());
        }
        if (worker != null && worker.getName() != null && !worker.getName().isEmpty()) {
            str.append(" > " + worker.getName());
        }
        if (client != null && client.getName() != null && !client.getName().isEmpty()) {
            str.append(" > " + client.getName());
        }
        if (task != null && task.getName() != null && !task.getName().isEmpty()) {
            str.append(" > " + task.getName());
        }
        return str;
    }

    public StringBuilder getBreadCrumbString(ActivityEntity activityEntity) {
        StringBuilder str = new StringBuilder();
        if (activityEntity.getMachineId() != -1) {
            str.append(activityEntity.getMachineId());
        }
        if (activityEntity.getWorkerId() != -1) {
            str.append(" > " + activityEntity.getWorkerId());
        }
        if (activityEntity.getClientId() != -1) {
            str.append(" > " + activityEntity.getClientId());
        }
        if (activityEntity.getTaskId() != -1) {
            str.append(" > " + activityEntity.getTaskId());
        }
        return str;
    }
}
