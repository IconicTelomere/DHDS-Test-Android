//package com.example.Volley;
//
//import android.content.Context;
//import android.widget.Toast;
//
//import com.android.volley.RequestQueue;
//import com.android.volley.Response;
//import com.android.volley.VolleyError;
//import com.android.volley.toolbox.JsonArrayRequest;
//import com.android.volley.toolbox.Volley;
//import com.example.dhds.Core;
//import com.example.myapplication.R;
//
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//public class GetRequests {
//
//    public void FetchUserDetails(String methodName, final Context context){
//        //Setting up a Queue for the Network requests
//        RequestQueue queue = Volley.newRequestQueue(context);
//        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(context.getResources().getString(R.string.server_address)+methodName, new Response.Listener<JSONArray>() {
//            @Override
//            public void onResponse(JSONArray response) {
//                Core core  = new Core();
//                core.refreshUserDetails(response);
//            }
//        }, new Response.ErrorListener() {
//            @Override
//            public void onErrorResponse(VolleyError error) {
//                Toast.makeText(context,"Error while fetching the user data",Toast.LENGTH_LONG);
//            }
//        });
//        queue.add(jsonArrayRequest);
//    }
//}
