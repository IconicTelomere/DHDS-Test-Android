package com.dhds.dhds;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.dhds.dhdsTracking.Client;
import com.dhds.dhdsTracking.Machine;
import com.dhds.dhdsTracking.Summary;
import com.dhds.dhdsTracking.Task;
import com.dhds.dhdsTracking.Worker;

public class TabFragmentAdapter extends FragmentStatePagerAdapter {
    private static int NUM_FRAGMENTS = 5;

    public TabFragmentAdapter(@NonNull FragmentManager fm) {

        super(fm);
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new Machine();
            case 1:
                return new Worker();
            case 2:
                return new Client();
            case 3:
                return new Task();
            case 4:
                return new Summary();
            default:
                return new Machine();
        }
    }

    @Override
    public int getCount() {
        return NUM_FRAGMENTS;
    }

    @Override
    public int getItemPosition(@NonNull Object object) {
        return POSITION_NONE;
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {
        String title = "Workstation";
        switch (position) {
            case 0:
                title = "Workstation";
                break;
            case 1:
                title = "Worker";
                break;
            case 2:
                title = "Client";
                break;
            case 3:
                title = "Task";
                break;
            case 4:
                title = "Summary";
                break;
        }
        return title;
    }
}
