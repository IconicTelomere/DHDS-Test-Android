package com.dhds.Volley;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.Login;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;

import static android.content.ContentValues.TAG;

public class JsonRequestWrapper {
    Core core;
    public JsonRequestWrapper() {
        core = new Core();
    }
    public  void RefreshTokenAndRetryRequestToServer(final Application application,
                                                     final AppCompatActivity appCompatActivity,
                                                     final int numberOfRetries,
                                                     final Response.Listener<JSONObject> action,
                                                     final Response.Listener<JSONArray> actionArray,
                                                     final boolean isRequestForLogin,
                                                     final JSONObject parameters,
                                                     final int requestType,
                                                     final String url,
                                                     final boolean isRequestArray){
        final Context context = application.getApplicationContext();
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
        SharedPreferences mprefs = null;
        try {
            mprefs = EncryptedSharedPreferences.create(context,context.getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (GeneralSecurityException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        String refreshToken = mprefs.getString(application.getResources().getString(R.string.refreshToken), null);
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        final String urlForRefresh =  serverAddress+context.getResources().getString(R.string.refreshTokenMethod);
        Map<String,String> params = new HashMap<>();
        params.put("RefreshToken",refreshToken);
        RequestQueue queue = Volley.newRequestQueue(context);
        JSONObject refreshTokenDto = new JSONObject(params);

        Response.Listener<JSONObject> refreshAction = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    String accesstoken = response.getString(application.getResources().getString(R.string.accessToken));
                    String refreshToken = response.getString(application.getResources().getString(R.string.refreshToken));
                    String refreshTokenString = refreshToken.substring(refreshToken.indexOf('=')+1,refreshToken.indexOf(';'));
                    MasterKey mainKey = new MasterKey.Builder(context)
                            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                            .build();
                    SharedPreferences sharedPreferencesEncrypted = EncryptedSharedPreferences.create(context,context.getResources().getString(R.string.tokenSharedprefrences),mainKey,EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);

                    SharedPreferences.Editor editor = sharedPreferencesEncrypted.edit();
                    editor.putString(application.getResources().getString(R.string.accessToken),accesstoken);
                    editor.putString(application.getResources().getString(R.string.refreshToken),refreshTokenString);
                    editor.apply();
                    if (isRequestArray){
                        MakeJsonArrayRequestToServer(application,numberOfRetries,action,actionArray,isRequestForLogin,parameters,requestType,url,"");
                    }
                    else{
                        MakeJsonObjectRequestToServer(application,appCompatActivity,numberOfRetries,action,actionArray,isRequestForLogin,parameters,requestType,url);
                    }
                } catch (Exception ex) {
                    Toast.makeText(context,"Failed to refresh token",Toast.LENGTH_LONG).show();
                    ex.printStackTrace();
                }
            }
        };
        MakeJsonObjectRequestToServer(application,appCompatActivity,numberOfRetries,refreshAction,actionArray,true,refreshTokenDto,Request.Method.POST,urlForRefresh);
    }

    public void MakeJsonArrayRequestToServer(final Application application,
                                             final int numberOfRetries,
                                             final Response.Listener<JSONObject> actionJsonObject,
                                             final Response.Listener<JSONArray> action,
                                             final boolean isRequestForLogin,
                                             final JSONObject parameters,
                                             final int requestType,
                                             final String url,
                                             final String errorMessage) {
        IJsonRequestErrorHandler errorHandler = () -> { };
        MakeJsonArrayRequestToServer(application, numberOfRetries, actionJsonObject, action, isRequestForLogin, parameters, requestType, url, errorMessage, errorHandler);
    }

    public void MakeJsonArrayRequestToServer(final Application application,
                                             final int numberOfRetries,
                                             final Response.Listener<JSONObject> actionJsonObject,
                                             final Response.Listener<JSONArray> action,
                                             final boolean isRequestForLogin,
                                             final JSONObject parameters,
                                             final int requestType,
                                             final String url,
                                             final String errorMessage,
                                             final IJsonRequestErrorHandler errorHandler){
        final Context context = application.getApplicationContext();
        RequestQueue queue = Volley.newRequestQueue(context);
        try{

            JsonArrayRequest jss = new JsonArrayRequest(requestType, url, null, action,
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            int updatedNumberOfRetries = numberOfRetries+1;
                            if (updatedNumberOfRetries <3 && error != null && error.networkResponse != null &&
                                    error.networkResponse.headers != null){
                                Map<String,String> responseHeaders = error.networkResponse.headers;
                                Map<String,String> errorMessage = new HashMap();
                                errorMessage.put("AuthenticateMessage",responseHeaders.get("WWW-Authenticate"));
                                if (errorMessage.get("AuthenticateMessage") != null){
                                    String message[] = errorMessage.get("AuthenticateMessage").split(",");
                                    if (message != null && message.length>1 && message[1].contains("The token expired at")){
                                        RefreshTokenAndRetryRequestToServer(application,null,updatedNumberOfRetries,actionJsonObject,action,isRequestForLogin,parameters,requestType,url,true);
                                    }
                                }
                            }
                            else if (error instanceof TimeoutError){
                                errorHandler.execute();
                                VolleyLog.d(TAG,"Error: timeout"+error.getMessage());
                                Toast.makeText(context,"Api request timing out",Toast.LENGTH_LONG).show();
                            }
                            else{
                                errorHandler.execute();
                                //Also show a message
                                VolleyLog.d(TAG,"Error:"+error.getMessage());
                                parseVolleyError(error,context);
                            }
                        }
                    }
                    ){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("Content-Type", "application/json");
                    MasterKey mainKey = null;
                    SharedPreferences mprefs =null;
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
                    params.put("Authorization", "Bearer " + mprefs.getString(application.getResources().getString(R.string.accessToken), null));
                    return params;
                }
            };
            jss.setRetryPolicy(new DefaultRetryPolicy(30000,0,DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            queue.add(jss);
        }
        catch (Exception ex){
            VolleyLog.d(TAG,"Error:"+ex.getMessage());
            Toast.makeText(context,"Error:"+ex.getMessage(),Toast.LENGTH_LONG);
        }
    }

    public void MakeJsonObjectRequestToServer(final Application application,
                                              final AppCompatActivity appCompatActivity,
                                    final int numberOfRetries,
                                    final Response.Listener<JSONObject> action,
                                    final Response.Listener<JSONArray> actionArray,
                                    final boolean isRequestForLogin,
                                    final JSONObject parameters,
                                    final int requestType,
                                    final String url){
        final Context context = application.getApplicationContext();

        RequestQueue queue = Volley.newRequestQueue(context);
        Response.ErrorListener errorListener = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                int updatedNumberOfRetries = numberOfRetries+1;
                 if (error instanceof TimeoutError){
                    VolleyLog.d(TAG,"Error: timeout "+error.getMessage());
                    Toast.makeText(context,"Api request timed out",Toast.LENGTH_LONG).show();
                } else if (error instanceof ServerError) {
                     VolleyLog.d(TAG,"Server Error");
                     Toast.makeText(context,"Server Error",Toast.LENGTH_LONG).show();
                 }
                if (updatedNumberOfRetries <3 && error != null && error.networkResponse != null &&
                        error.networkResponse.headers != null){
                    Map<String,String> responseHeaders = error.networkResponse.headers;
                    Map<String,String> errorMessage = new HashMap();
                    errorMessage.put("AuthenticateMessage",responseHeaders.get("WWW-Authenticate"));
                    if (errorMessage.get("AuthenticateMessage") != null){
                        String message[] = errorMessage.get("AuthenticateMessage").split(",");
                        if (message != null && message.length>1 && message[1].contains("The token expired at")){
                            RefreshTokenAndRetryRequestToServer(application,appCompatActivity,updatedNumberOfRetries,action,actionArray,isRequestForLogin,parameters,requestType,url,false);
                        }
                    }
                }
                else if (isRequestForLogin){
                    Login login = (Login) appCompatActivity;
                    if(login != null){
                        login.loginViewModel.tokenLoginUnsuccesful(appCompatActivity);
                    }
                    else{
                        parseVolleyError(error,context);
                        VolleyLog.d(TAG,"Error while logging in: "+error.getStackTrace());
                    }
                }
                else{
                    parseVolleyError(error,context);
                    //Also show a message
                    VolleyLog.d(TAG,"Error:"+error.getMessage());
                }
            }
        };

        JsonObjectRequest jss = new JsonObjectRequest(requestType, url,
                parameters, action, errorListener) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<String, String>();
                params.put("Content-Type", "application/json");
                MasterKey mainKey = null;
                SharedPreferences mprefs =null;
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
                params.put("Authorization", "Bearer " + mprefs.getString(application.getResources().getString(R.string.accessToken), null));
                return params;
        }
            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                if (isRequestForLogin){
                    Map<String,String> responseHeaders = response.headers;
                    Map<String, String> responseTokens = new HashMap();
                    String json="";
                    String accessToken ="";
                    try {
                        accessToken = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
                        if (accessToken != "") {
                            JSONObject jObj = new JSONObject(accessToken);
                            if (jObj.has("token")){
                                accessToken = jObj.getString("token");
                                responseTokens.put("AccessToken",accessToken);
                                responseTokens.put("RefreshToken",responseHeaders.get("Set-Cookie"));
                                return Response.success(new JSONObject(responseTokens),
                                        HttpHeaderParser.parseCacheHeaders(response));
                            }
                        }
                    } catch (UnsupportedEncodingException | JSONException e) {
                        e.printStackTrace();
                        return super.parseNetworkResponse(response);
                    }
                }
                return super.parseNetworkResponse(response);
            }
        };

        try {
            jss.setRetryPolicy(new DefaultRetryPolicy(30000,0,DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
            queue.add(jss);
        }
        catch (Exception ex){
            VolleyLog.d(TAG,"Error:"+ex.getMessage());

        }
}
    public void parseVolleyError(VolleyError error,Context context) {
        try {
            if (error!= null && error.networkResponse != null && error.networkResponse.data != null)
            {
                String responseBody = new String(error.networkResponse.data, "utf-8");
                if (responseBody != null && responseBody != ""){
                    JSONObject data = new JSONObject(responseBody);
                    JSONArray errors = data.getJSONArray("errors");
                    JSONObject jsonMessage = errors.getJSONObject(0);
                    if (jsonMessage != null){
                        String message = jsonMessage.getString("message");
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                    }
                }

            } else {
                Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show();
            }

        } catch (JSONException e) {
        } catch (UnsupportedEncodingException errorr) {
        }
    }

    }
