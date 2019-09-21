package com.forx.irrigation.rider.classes.api;

@SuppressWarnings("CanBeFinal")
public class Constants {

    public static final String SENDY_CUSTOMER_CARE_PHONE = "0709779779";

    public static int PAYMENT_METHOD_DEBIT = 3;
    public static int PAYMENT_METHOD_CREDIT = 4;

    static final String SENDY_API_USERNAME = "pillow";
    static final String SENDY_API_KEY = "nhh7JgRVk7nFKnjxaghc";

    static final String SENDY_TEST_API_USERNAME = "faithshop";
    static final String SENDY_TEST_API_KEY = "epuppWWYRchZf8PN2vCw";

    static final int SENDY_VENDOR_TYPE = 1;

    //URLs
    private final static String URL_BASE = "https://api.sendyit.com/v1/";
    private final static String URL_TEST_BASE = "https://apitest.sendyit.com/v1/";

    final static String URL_REQUEST_DELIVERY = URL_BASE + "#request";
    final static String URL_TRACK_DELIVERY = URL_BASE + "#track";

    final static String URL_CREDIT_USER = "https://pillowapitest.sendyit.com/credit_user";
    final static String URL_DEBIT_USER = "https://pillowapitest.sendyit.com/debit_user";
}