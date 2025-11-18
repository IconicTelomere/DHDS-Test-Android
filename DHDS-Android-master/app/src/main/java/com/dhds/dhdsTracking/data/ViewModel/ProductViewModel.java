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
import com.dhds.dhdsTracking.Database.Activity.ProductDAO;
import com.dhds.dhdsTracking.R;
import com.dhds.dhdsTracking.Tracking;
import com.dhds.dhdsTracking.data.model.MachineClientProductEntity;
import com.dhds.dhdsTracking.data.model.ProductEntity;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static android.content.ContentValues.TAG;

public class ProductViewModel extends AndroidViewModel {
    private ProductEntity product = new ProductEntity();
    private ProductDAO productDAO;
    private LiveData<List<ProductEntity>> allProducts;
    private Core core;
    private ProductEntity productEntity;
    JsonRequestWrapper jsonRequestWrapper;
    private Database database;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        database = Database.getDatabase(application);
        productDAO = database.productDAO();
        allProducts = productDAO.getAllProducts();
        core = new Core();
        jsonRequestWrapper = new JsonRequestWrapper();
    }

    public ProductEntity getProductEntity() {
        return productEntity;
    }

    public void setProductEntity(ProductEntity productEntity) {
        this.productEntity = productEntity;
    }

    public LiveData<List<ProductEntity>> getAllProducts() {
        return allProducts;
    }
    public LiveData<ProductEntity> getSingleProductUsingIdLiveData(int productId){
        return productDAO.getProductUsingId(productId);
    }

    public LiveData<List<MachineClientProductEntity>> getProductsForMachineAndClient(int machineId,int clientId) {
        return productDAO.getMachineClientProductUsingId(machineId,clientId);
    }

    public LiveData<ProductEntity> getSingleProduct(int id) {
        return productDAO.getProductUsingId(id);
    }

    public void refreshProductData(final AppCompatActivity appCompatActivity, IJsonRequestErrorHandler errorHandler) {
        final AppCompatActivity activity = appCompatActivity;
        final Tracking tracking = (Tracking) activity;
        final Application application = activity.getApplication();
        final Context context = application.getApplicationContext();
        final SharedPreferences mprefs = core.getSharedPreferences(context,application.getResources().getString(R.string.tokenSharedprefrences));
        SharedPreferences sharedPreferences = context.getSharedPreferences(context.getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        String url = serverAddress + context.getResources().getString(R.string.getAllProducts);
        RequestQueue queue = Volley.newRequestQueue(context);
        try {
            Response.Listener<JSONArray> action = new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray response) {
                    List<ProductEntity> productEntityList = new ArrayList<ProductEntity>();
                    for (int i = 0; i < response.length(); i++) {
                        ProductEntity productEntity = new ProductEntity();
                        try {
                            productEntity.setId(response.getJSONObject(i).getInt("id"));
                            productEntity.setName(response.getJSONObject(i).getString("name"));
                            if (response.getJSONObject(i).getString("unitName") != null){
                                productEntity.setUnit(response.getJSONObject(i).getString("unitName"));
                            }
                            productEntityList.add(productEntity);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (!productEntityList.isEmpty()) {
                        updateProductData(productEntityList, appCompatActivity);
                    }
                    tracking.partViewModel.refreshPartData(appCompatActivity, errorHandler);
                }
            };
            jsonRequestWrapper.MakeJsonArrayRequestToServer(application,1,null,action,false,null,Request.Method.GET,url,"Failed to fetch product, will continue using offline data", errorHandler);
        } catch (Exception e) {
            VolleyLog.d(TAG, "Error: " + e.getMessage());
            errorHandler.execute();
            Toast.makeText(context,"Failed to fetch product, will continue using offline data",Toast.LENGTH_LONG);
        }
    }

    public void updateProductData(List<ProductEntity> productEntityList, AppCompatActivity appCompatActivity) {
        deleteAndInsertProducts(productEntityList);
    }

    public void setupProductButtonsBasedOnName(View view, String fragmentName, List<ProductEntity> productEntityList) {
        LinearLayout leftLinearLayout = (LinearLayout) view.findViewById(R.id.leftLinearLayout);
        LinearLayout rightLinearLayout = (LinearLayout) view.findViewById(R.id.rightLinearLayout);
        leftLinearLayout.removeAllViews();
        rightLinearLayout.removeAllViews();

        int buttonId = -1;
        String buttonName = "";
        final String fragName = fragmentName;

        int i = 0;
        for (ProductEntity product : productEntityList
        ) {
            if (product != null){

            buttonId = product.getId();
            buttonName = product.getName();
            final Button button = new Button(view.getContext());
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
            if (i % 2 == 0) {
                leftLinearLayout.addView(button);
            } else {
                rightLinearLayout.addView(button);
            }
            i++;
        }
    }            }


    public void deleteAndInsertProducts(List<ProductEntity> allProducts) {
        new DeleteProductAsyncTask(productDAO, allProducts).execute();
    }

    private class InsertProductAsyncTask extends AsyncTask<Void, Void, Void> {
        ProductDAO productDAOsync;
        List<ProductEntity> productEntities;

        public InsertProductAsyncTask(ProductDAO productDAO, List<ProductEntity> productEntityList) {
            productEntities = productEntityList;
            productDAOsync = productDAO;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            for (ProductEntity product : productEntities
            ) {
                productDAOsync.insert(product);
            }
            return null;
        }
    }

    private class DeleteProductAsyncTask extends AsyncTask<Void, Void, Void> {
        ProductDAO productDAOAsync;
        List<ProductEntity> allProducts;

        public DeleteProductAsyncTask(ProductDAO productDAO, List<ProductEntity> allProductList) {
            productDAOAsync = productDAO;
            allProducts = allProductList;
        }

        @Override
        protected Void doInBackground(Void... voids) {
            productDAOAsync.truncateTable();
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new InsertProductAsyncTask(productDAO, allProducts).execute();

        }
    }

}


