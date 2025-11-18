package com.dhds.dhdsTracking;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.Observer;

import com.dhds.dhds.Core;
import com.dhds.dhdsTracking.data.ViewModel.TaskViewModel;
import com.dhds.dhdsTracking.data.model.ClientEntity;
import com.dhds.dhdsTracking.data.model.MachineConsumablesEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;
import com.dhds.dhdsTracking.data.model.MachinePartEntity;
import com.dhds.dhdsTracking.data.model.MachineTaskClientEntity;
import com.dhds.dhdsTracking.data.model.TaskEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class Task extends Fragment {
    private static Task instance;
    private TaskFragmentListener taskListener;
    private Core core;
    View view2;
    List<Integer> productIdList;
    List<String> productNameList;

    public Task() {
        // Required empty public constructor
    }

    public static Task getInstance() {
        return instance;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, final ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View view = inflater.inflate(R.layout.fragment_task, container, false);
        view2 = view;
        instance = this;
        populateTaskButtons(view);
        return view;
    }

    public void populateTaskButtons(View fragView) {
        final View view = view2;

        final TaskViewModel taskViewModel = new TaskViewModel(getActivity().getApplication());

        Tracking tracking = (Tracking) getActivity();
        MachineEntity selectedMachine = tracking.machineViewModel.getMachine();
        ClientEntity selectedClient = tracking.clientViewModel.getClient();
        if (selectedMachine != null && selectedClient !=null) {
            tracking.taskViewModel.getTasksForMachineWithinSchedule(selectedMachine.getId(),
                    selectedClient.getId()).observe(this.getViewLifecycleOwner(), new Observer<List<MachineTaskClientEntity>>() {
                @Override
                public void onChanged(List<MachineTaskClientEntity> machineTaskEntityList) {
                    taskViewModel.callAsync(machineTaskEntityList, view);
                }
            });
        }
    }

    public void TaskSelected(View view, int taskId, String taskName) {
        populateProductOptions(taskId,taskName);
    }

    private void populateProductOptions(final int taskId,final String taskName){
        final View view = view2;
        final TaskViewModel taskViewModel = new TaskViewModel(getActivity().getApplication());

        final Tracking tracking = (Tracking)getActivity();
        if (tracking.activityViewModel.getCurrentActivityEntity() != null){
            int machineId = tracking.activityViewModel.getCurrentActivityEntity().getMachineId();
            int clientId = tracking.activityViewModel.getCurrentActivityEntity().getClientId();
            tracking.taskViewModel.populateProductRadioButtonsIfRequired(machineId,clientId,
                    taskId,taskName,getInstance());
        }
    }

    public void showInvoiceIDDialog(final int taskId, final String taskName, final int productId, final String productName){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Enter Invoice Id");
        final EditText invoiceNumberTest = new EditText(getContext());
        invoiceNumberTest.setInputType(InputType.TYPE_CLASS_TEXT);
        invoiceNumberTest.setHint("Invoice ID");
        builder.setView(invoiceNumberTest);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                productSelected(productId,productName,taskId,taskName,invoiceNumberTest.getText().toString());
            }
        });
        builder.show();
    }

    public void showProductsDialog(final List<Integer> productID, List<String> productName, final int taskId, final String taskName){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        Object[] prodNameObject =  productName.toArray();
        Object[] prodIDObject = productID.toArray();
        final Integer[] selectedProdId = new Integer[1];
        selectedProdId[0] = 0;
        final String[] prodNameStr = Arrays.copyOf(prodNameObject,prodNameObject.length,String[].class);
        final Integer[] prodIDInt = Arrays.copyOf(prodIDObject,prodIDObject.length,Integer[].class);
        builder.setTitle("Select Product");
        builder.setSingleChoiceItems(prodNameStr, 0, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                selectedProdId[0] = which;
            }
        });
        final EditText invoiceNumberTest = new EditText(getContext());
        invoiceNumberTest.setInputType(InputType.TYPE_CLASS_TEXT);
        invoiceNumberTest.setHint("Invoice ID");
        builder.setView(invoiceNumberTest);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.setPositiveButton("Done", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                productSelected(prodIDInt[selectedProdId[0]],prodNameStr[selectedProdId[0]],taskId,taskName,invoiceNumberTest.getText().toString());
                dialog.dismiss();
            }
        });
        builder.show();
    }

    public void productSelected(int productId,String productName,final int taskId,final String taskName,String invoiceId){
        taskListener.onTaskSelected(taskId, taskName,productId,productName,invoiceId);
        populateTaskButtons(view2);
    }

    public interface TaskFragmentListener {
        void onTaskSelected(int taskId, String taskName,int productId,String productName,String invoiceId);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        taskListener = (TaskFragmentListener) context;
    }
}