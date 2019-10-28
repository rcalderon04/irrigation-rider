package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.JobItem;

import java.util.ArrayList;

public interface JobsQueryListener {

    void onJobsQueryComplete(ArrayList<JobItem> jobs);

}