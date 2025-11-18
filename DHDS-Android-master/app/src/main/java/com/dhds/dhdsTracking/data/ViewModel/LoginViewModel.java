package com.dhds.dhdsTracking.data.ViewModel;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.AndroidViewModel;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.dhds.Volley.JsonRequestWrapper;
import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.Database.Activity.Database;
import com.dhds.dhdsTracking.Login;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static android.content.ContentValues.TAG;

public class LoginViewModel extends AndroidViewModel {
    private Database database;
    private Application application;
    private Core core;
    public JsonRequestWrapper jsonRequestWrapper;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        this.application = application;
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }

    public void loginToken(final AppCompatActivity activity) {
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        MasterKey mainKey = null;
        SharedPreferences mprefs = null;

        try {
            mainKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            mprefs = EncryptedSharedPreferences.create(context,context.getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (mprefs!= null && mprefs.getString(application.getResources().getString(R.string.accessToken), null) != null &&
                mprefs.getString(application.getResources().getString(R.string.refreshToken), null) != null)
        {
        if (core.isDeviceConnectedToTheWifi(activity.getApplicationContext())) {
            SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
            String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
            String url = serverAddress + context.getResources().getString(R.string.tokenValidity);
            try {
                Response.Listener<JSONObject> action =
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String responseString = response.getString("valid");
                            if (responseString.equals("true")) {
                                tokenLoginSuccesful(activity);
                            } else {
                                tokenLoginUnsuccesful(activity);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            tokenLoginUnsuccesful(activity);
                        }
                    }
                };
                jsonRequestWrapper.MakeJsonObjectRequestToServer(activity.getApplication(),activity,1,action,null,true,null,Request.Method.GET,url);
            } catch (Exception e) {
                VolleyLog.d(TAG, "Error: " + e.getMessage());
                tokenLoginUnsuccesful(activity);
            }
        }
        else {
            final String accessToken = mprefs.getString(application.getResources().getString(R.string.accessToken), null);
            String refreshToken = mprefs.getString(application.getResources().getString(R.string.refreshToken), null);
            if (!accessToken.isEmpty() && !refreshToken.isEmpty()){
                tokenLoginSuccesful(activity);
            }
            else {
                tokenLoginUnsuccesful(activity);
            }
        }
    }
        else {
            tokenLoginUnsuccesful(activity);
        }
    }
    public void loginAsOfflineMode(AppCompatActivity activity){
        Context context =activity.getApplicationContext();
        MasterKey mainKey = null;
        SharedPreferences mprefs = null;

        try {
            mainKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            mprefs = EncryptedSharedPreferences.create(context,context.getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
            if (mprefs != null){
                final String accessToken = mprefs.getString(application.getResources().getString(R.string.accessToken), null);
                String refreshToken = mprefs.getString(application.getResources().getString(R.string.refreshToken), null);
                if (accessToken != null && refreshToken != null && !accessToken.isEmpty() && !refreshToken.isEmpty()){
                    tokenLoginSuccesful(activity);
                }
            }
        } catch (GeneralSecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void tokenLoginSuccesful(AppCompatActivity appCompatActivity){
        Context context = appCompatActivity.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.instancePref),Context.MODE_PRIVATE);

        Intent intent = new Intent(appCompatActivity, Tracking.class);
        appCompatActivity.startActivity(intent);
    }

    public void tokenLoginUnsuccesful(AppCompatActivity appCompatActivity){
        loginAsOfflineMode(appCompatActivity);
    }

    private void CreateDeviceRecordInServer(UUID instanceId,final Login loginActivity){
        final Application application = getApplication();
        final Context context = application.getApplicationContext();
        JSONObject deviceObject = new JSONObject();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url =serverAddress+ context.getResources().getString(R.string.device);

        try {
            deviceObject.put("UniqueInstanceId",instanceId);
            Response.Listener<JSONObject> action = new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        String deviceName = response.getString("deviceName");
                        SharedPreferences devicePref = context.getSharedPreferences(context.getResources().getString(R.string.devicePref),Context.MODE_PRIVATE);
                        SharedPreferences.Editor editorInstanceID = devicePref.edit();
                        editorInstanceID.putString(context.getString(R.string.deviceName),deviceName);
                        editorInstanceID.apply();
                        loginActivity.loginSuccesful();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            };
            jsonRequestWrapper.MakeJsonObjectRequestToServer(getApplication(),null,2,action,null,false,deviceObject,Request.Method.POST,url);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void login(AppCompatActivity appCompatActivity,String userName, String password, Login login2){
        Map<String, String> params = new HashMap();
        params.put("UserName",userName);
        params.put("Password",password);
        final Login loginActivity = login2;
        final Application application =  login2.getApplication();
        final Context context = application.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress+context.getResources().getString(R.string.loginMethod);
        JSONObject ApplicationUserForLoginDto = new JSONObject(params);
        jsonRequestWrapper = new JsonRequestWrapper();
        Response.Listener<JSONObject> action = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    String accesstoken = response.getString(application.getResources().getString(R.string.accessToken));
                    String refreshToken = response.getString(application.getResources().getString(R.string.refreshToken));
                    String refreshTokenString = refreshToken.substring(refreshToken.indexOf('=')+1,refreshToken.indexOf(';'));
                    try {
                        MasterKey mainKey = new MasterKey.Builder(context)
                                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                                .build();
                        SharedPreferences sharedPreferencesEncrypted = EncryptedSharedPreferences.create(context,context.getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
                        SharedPreferences instancePref = context.getSharedPreferences(context.getResources().getString(R.string.instancePref),Context.MODE_PRIVATE);

                        String deviceId = instancePref.getString(context.getString(R.string.instanceID),null);
                        SharedPreferences.Editor editor = sharedPreferencesEncrypted.edit();
                        editor.putString(application.getResources().getString(R.string.accessToken),accesstoken);
                        editor.putString(application.getResources().getString(R.string.refreshToken),refreshTokenString);
                        editor.apply();
                        if (deviceId == null){
                            SharedPreferences.Editor editorInstanceID = instancePref.edit();
                            UUID instanceID = UUID.randomUUID();
                            editorInstanceID.putString(context.getString(R.string.instanceID),instanceID.toString());
                            editorInstanceID.commit();
                            CreateDeviceRecordInServer(instanceID,loginActivity);
                        }
                        else{
                            loginActivity.loginSuccesful();

                        }
                    } catch (GeneralSecurityException e) {
                        e.printStackTrace();

                    } catch (IOException e) {
                        e.printStackTrace();
                        loginActivity.loginUnsuccesful(e.toString());

                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    loginActivity.loginUnsuccesful(e.toString());
                }
            }
        };
        jsonRequestWrapper.MakeJsonObjectRequestToServer(application,appCompatActivity,1,action,null,true,ApplicationUserForLoginDto,Request.Method.POST,url);
    }
    }
