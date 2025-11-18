package com.dhds.dhdsTracking;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.dhds.dhdsTracking.data.ViewModel.ClientViewModel;
import com.dhds.dhdsTracking.data.model.MachineClientEntity;
import com.dhds.dhdsTracking.data.model.MachineEntity;

import java.util.List;


public class Client extends Fragment {
    private static Client instance;
    private ClientFragmentListener clientListener;

    public interface  ClientFragmentListener{
        void onClientSelected(int clientId,String clientName);
    }
    public Client() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        final View view =inflater.inflate(R.layout.fragment_client, container, false);
        instance = this;

        final ClientViewModel clientViewModel = new ClientViewModel(getActivity().getApplication());

        Tracking tracking = (Tracking) getActivity();
        MachineEntity selectedMachine= tracking.machineViewModel.getMachine();
        if (selectedMachine != null){
            tracking.machineViewModel.getClientsForMachine(selectedMachine.getId()).observe(this.getViewLifecycleOwner(), new Observer<List<MachineClientEntity>>() {
                @Override
                public void onChanged(List<MachineClientEntity> machineClientEntities) {
                    clientViewModel.callAsync(machineClientEntities,view);
                }
            });
        }
/*
        clientViewModel.getAllClients().observe(this.getViewLifecycleOwner(), new Observer<List<ClientEntity>>() {
            @Override
            public void onChanged(List<ClientEntity> clientEntityList) {
                Set<ClientEntity> clientEntitySet = new HashSet<ClientEntity>(clientEntityList);
                clientEntityList.clear();
                clientEntityList = new ArrayList<>(clientEntitySet);
                Collections.sort(clientEntityList, new Comparator<ClientEntity>() {
                    @Override
                    public int compare(ClientEntity o1, ClientEntity o2) {
                        ClientEntity m1 = (ClientEntity) o1;
                        ClientEntity m2 = (ClientEntity) o2;
                        return Integer.valueOf(m1.getId()).compareTo(m2.getId());
                    }
                });
                clientViewModel.setupClientButtonsBasedOnName(view,"Client",clientEntityList);
            }
        });*/

        return view;

    }
    public static Client getInstance(){
        return instance;
    }
    public void ClientSelected(View view,int clientId,String clientName){
        clientListener.onClientSelected(clientId,clientName);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        clientListener = (ClientFragmentListener) context;
    }
}
