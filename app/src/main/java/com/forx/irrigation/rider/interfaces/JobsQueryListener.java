package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.JobItem;

import java.util.ArrayList;

public interface JobsQueryListener {

    void onJobsQueryComplete(ArrayList<JobItem> jobs);

}