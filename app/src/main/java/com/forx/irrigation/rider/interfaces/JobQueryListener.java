package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.JobItem;

public interface JobQueryListener {

    void onJobQueryComplete(JobItem job);

}