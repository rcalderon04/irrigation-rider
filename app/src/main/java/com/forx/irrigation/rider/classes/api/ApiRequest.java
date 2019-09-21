package com.forx.irrigation.rider.classes.api;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.forx.irrigation.rider.constructors.ManagerItem;

import org.json.JSONException;
import org.json.JSONObject;

import static com.forx.irrigation.rider.classes.api.Constants.PAYMENT_METHOD_CREDIT;
import static com.forx.irrigation.rider.classes.api.Constants.PAYMENT_METHOD_DEBIT;
import static com.forx.irrigation.rider.classes.api.Constants.SENDY_API_KEY;
import static com.forx.irrigation.rider.classes.api.Constants.SENDY_API_USERNAME;
import static com.forx.irrigation.rider.classes.api.Constants.URL_CREDIT_USER;
import static com.forx.irrigation.rider.classes.api.Constants.URL_DEBIT_USER;
import static com.forx.irrigation.rider.classes.api.Constants.URL_TRACK_DELIVERY;
import static com.forx.irrigation.rider.utils.Utils.generateRandomId;

public class ApiRequest {

    private RequestQueue queue;

    public ApiRequest(Context context) {
        queue = Volley.newRequestQueue(context);
    }

    private void postRequest(String url, JSONObject data, final ResponseListener listener) {
        JsonObjectRequest request = new JsonObjectRequest(url, data, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                if (listener != null) {
                    listener.onResponseComplete(response);
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                error.printStackTrace();
                if (listener != null) {
                    listener.onResponseComplete(null);
                }
            }
        });

        request.setRetryPolicy(new DefaultRetryPolicy(8000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        queue.add(request);
    }

    public void trackDelivery(String orderNumber, ResponseListener listener) {
        JSONObject request = new JSONObject();
        JSONObject data = new JSONObject();

        try {
            request.put("command", "track");
            data.put("api_key", SENDY_API_KEY);
            data.put("api_username", SENDY_API_USERNAME);
            data.put("order_no", orderNumber);
            request.put("data", data);
            request.put("request_token_id", "request_token_id");

            postRequest(URL_TRACK_DELIVERY, request, listener);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void creditUser(int amount, ManagerItem user) {
        JSONObject payment = new JSONObject();
        try {
            payment.put("userKey", user.getKey());
            payment.put("amount", amount);
            payment.put("transactionId", generateRandomId());
            payment.put("phoneNumber", user.getPhoneNumber());
            payment.put("payMethod", PAYMENT_METHOD_CREDIT);
            payment.put("description", "Credit Account");
            payment.put("emailAddress", user.getEmailAddress());

            postRequest(URL_CREDIT_USER, payment, null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void debitUser(int amount, ManagerItem user) {
        JSONObject payment = new JSONObject();
        try {
            payment.put("userKey", user.getKey());
            payment.put("amount", amount);
            payment.put("phoneNumber", user.getPhoneNumber());
            payment.put("payMethod", PAYMENT_METHOD_DEBIT);
            payment.put("description", "Debit Account");
            payment.put("emailAddress", user.getEmailAddress());

            postRequest(URL_DEBIT_USER, payment, null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}