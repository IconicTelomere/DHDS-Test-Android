package com.dhds.dhdsTracking;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.data.ViewModel.LoginViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class Login extends AppCompatActivity implements LoginFragment.LoginFragmentListener {

    public LoginViewModel loginViewModel;
    private View loginView;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.settings,menu);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount()>1){
            getSupportFragmentManager().popBackStack();
        }
        else {

        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.setting:
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.loginLayout,new SettingsFragment())
                        .addToBackStack(null)
                        .commit();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Toolbar toolbar = findViewById(R.id.toolbarDHDSLogin);
        setSupportActionBar(toolbar);
        loginViewModel = new LoginViewModel(getApplication());
        loginViewModel.loginToken(this);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.loginLayout,new LoginFragment())
                .addToBackStack(null)
                .commit();
    }

    public void loginSuccesful(){
        Intent intent = new Intent(this,Tracking.class);
        startActivity(intent);
    }
    public void loginUnsuccesful(String error){
        TextView errorMessageText = loginView.findViewById(R.id.errorMessage2);
        errorMessageText.setVisibility(View.VISIBLE);
        if (error!= null && !error.isEmpty()){
            errorMessageText.setText("Authentication failed"+error);
        }
        else{
            errorMessageText.setText("Authentication failed");
        }
    }

    @Override
    public void onLoginButtonClicked(String userName, String password, View view) {
        this.loginView =view;
        Activity activity = getParent();
        loginViewModel.login(this,userName,password,this);
    }
}