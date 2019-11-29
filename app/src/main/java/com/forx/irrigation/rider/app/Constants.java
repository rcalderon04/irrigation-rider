package com.forx.irrigation.rider.app;

@SuppressWarnings({"CanBeFinal", "unused"})
public class Constants {

    //Job Status
    public static int JOB_STATUS_UNASSIGNED = 0;
    public static int JOB_STATUS_ASSIGNED = 1;
    public static int JOB_STATUS_ACTIVE = 2;
    public static int JOB_STATUS_CALCULATION = 3;
    public static int JOB_STATUS_COMPLETED = 4;
    public static int JOB_STATUS_PAID = 5;
    public static int JOB_STATUS_CLOSED = 6;

    //Bundle Keys
    public static String KEY_JOB = "jobKey";
    public static String KEY_RIDER = "riderKey";
    public static String KEY_FARMER = "farmerKey";
    public static String KEY_RECOMMENDED_SERVICE_TIME = "recommendedServiceTimeKey";
    public static String KEY_ACTUAL_SERVICE_TIME = "actualServiceTimeKey";

    //Others
    public static String DEFAULT_FARM_IMAGE = "gs://irrigation-4705e.appspot.com/farm.jpg";
}