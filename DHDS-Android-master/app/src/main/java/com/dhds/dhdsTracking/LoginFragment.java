package com.dhds.dhdsTracking;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.dhds.dhds.Core;
import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {
    private Button loginButton;
    private TextInputEditText userNameText;
    private TextInputEditText passwordText;
    private String userName;
    private String password;
    private LoginFragmentListener loginFragmentListener;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    public interface LoginFragmentListener{
        void onLoginButtonClicked(String userName,String password,View view);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login2, container, false);
        loginButton = view.findViewById(R.id.loginButton2);
        userNameText = view.findViewById(R.id.username2);
        passwordText = view.findViewById(R.id.password2);
        updateCredentials();
        userName = userNameText.getText().toString();
        password = passwordText.getText().toString();
        userNameText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCredentials();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        passwordText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCredentials();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LogIN();
            }
        });
        return view;
    }

    public void LogIN() {
        if (TextUtils.isEmpty(userName)){
            userNameText.setError("UserName cannot be empty");
        }
        else if (TextUtils.isEmpty(password)){
            passwordText.setError("UserName cannot be empty");
        }
        else {
            userName = userName.trim();
            password = password.trim();
            LoginButtonClicked(getView(),userName,password);
        }
    }

    public void LoginButtonClicked(View view,String userName,String password){
        //this will call the method where it has been implemented. In our case Tracking activity
        loginFragmentListener.onLoginButtonClicked(userName,password,view);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        loginFragmentListener = (LoginFragmentListener) context;
    }
    private boolean isCredentialValid(){
        return !TextUtils.isEmpty(userName) && !TextUtils.isEmpty(password);
    }
    private void updateCredentials(){
        SharedPreferences sharedPreferences = getContext().getSharedPreferences(getContext().getResources().getString(R.string.prefences_name),Context.MODE_PRIVATE);
        String serverAddress = sharedPreferences.getString("ServerIPAdress", null);
        if (serverAddress != null){
            userName = userNameText.getText().toString();
            password= passwordText.getText().toString();
            if(isCredentialValid()){
                loginButton.setEnabled(true);
            }
            else {
                loginButton.setEnabled(false);
            }
        }
        else {
            loginButton.setEnabled(false);
        }

    }
}