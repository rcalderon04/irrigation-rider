package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.interfaces.PriceModelQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.MotoOpPoint;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.models.TimeSeries;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.util.ArrayList;
import java.util.Arrays;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.utils.ComputeMotoOpPoint.computeMotoOpPoint;
import static com.forx.irrigation.rider.utils.ComputeMotoOpPoint.computeServiceTime;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Summary extends AppCompatActivity {

    //Views
    private TextView tvTotalCost;
    private EditText etNegotiatedPrice;
    private Button bFinish;

    //Strings
    private String jobKey;

    //Integers
    private float totalCost;

    //Others
    private PriceModelItem priceModel;
    private JobItem job;
    private RiderItem rider;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    //Constants
    private int branchRate = 1000;
    private int transportFee = 2000;
    private int riderRate = 3000;
    private int fuelRate = 4000;
    private int targetRpm = 3000;
    private int pumpElevationChange = 2;
    private int irrigationDurationInSeconds = 120;
    private int dt = 64;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.summary);

        setUpToolbar(this);
        getBundle();
        setUp();
        getPriceModel();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString(KEY_JOB);
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        tvTotalCost = findViewById(R.id.tvTotalCost);
        etNegotiatedPrice = findViewById(R.id.etNegotiatedPrice);

        bFinish = findViewById(R.id.bFinish);
        bFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processJob();
            }
        });
    }

    private void getPriceModel() {
        firebase.getPriceModel(new PriceModelQueryListener() {
            @Override
            public void onPriceModelQueryComplete(PriceModelItem priceModelItem) {
                priceModel = priceModelItem;
                getJob();
            }
        });
    }


    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem jobItem) {
                job = jobItem;
                calculateIrrigationCost();
                getRider();
            }
        });
    }

    private void calculateIrrigationCost() {
//        Get timeseries data from motorcycle pump hardware
//        RPM measurements will be evenly spaced in time (dt)
//                Only use hardware data between start and stop timestamps generated from RIDER APP.

//        Create a dummy sample data with 64 packets
        String pumpDataPacket = "00-40-B7-6D-38-B3-02-C0-B8-6D-38-4A-0A-00-B9-6D-38-46-0B-40-B9-6D-38-89-0A-80-B9-6D-38-47-0A-C0-B9-6D-38-13-0C-00-BA-6D-38-19-0C-40-BA-6D-38-2A-0C-80-BA-6D-38-34-0C-C0-BA-6D-38-1F-0C-00-BB-6D-38-28-0C-40-BB-6D-38-A3-0B-80-BB-6D-38-D8-0A-C0-BB-6D-38-F1-0A-00-BC-6D-38-F1-0A-40-BC-6D-38-F7-0A-80-BC-6D-38-15-0B-C0-BC-6D-38-0F-0B-00-BD-6D-38-00-0A-40-BD-6D-38-9B-0A-80-BD-6D-38-D8-09-C0-BD-6D-38-9F-09-00-BE-6D-38-BC-09-40-BE-6D-38-D3-09-80-BE-6D-38-F0-09-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00";
        ArrayList<String> pumpTimeSeries = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            pumpTimeSeries.add(pumpDataPacket);
        }

        //Break down the data into decimal data. We now have decimal timeseries data to process
        ArrayList<TimeSeries> pumpTimeSeriesData = new ArrayList<>();
        for (String pumpData : pumpTimeSeries) {
            pumpTimeSeriesData.add(processBytes(pumpData));
        }

        //Make the timeseries one array
        ArrayList<DataPoint> finalPumpDataPoints = new ArrayList<>();
        for (TimeSeries timeSeries : pumpTimeSeriesData) {
            finalPumpDataPoints.add(timeSeries.getDataPoint1());
            finalPumpDataPoints.add(timeSeries.getDataPoint2());
            finalPumpDataPoints.add(timeSeries.getDataPoint3());
            finalPumpDataPoints.add(timeSeries.getDataPoint4());
        }

//        Input RPM timeseries into computeMotoOpPoint to get operating point timeseries of fuel consumption rate and water flow rate
        ArrayList<MotoOpPoint> motoOpPoints = new ArrayList<>();
        for (DataPoint dataPoint : finalPumpDataPoints) {
            motoOpPoints.add(computeMotoOpPoint(dataPoint.getRpm(), 1, 2));
        }

//        Integrate fuel consumption rate based on (dt) to get fuelConsumed
        int fuelConsumed = 1000;

//        Integrate water flow rate based on (dt) to get waterDelivered
        int waterConsumed = 1000;

//        Input RPM timeseries and (dt) into computeServiceTime to get actualServiceTime
        int actualServiceTime = computeServiceTime(finalPumpDataPoints, dt);

//        Convert actualServiceTime to hours for calculation
        int serviceHours = actualServiceTime / 60 / 60;

//        Compute pricing subcomponents using database priceModel
//        job🡪costFuel = job 🡪fuelConsumed * priceModel🡪fuelRate
        int costFuel = fuelConsumed * fuelRate;

//        job 🡪costRider = job 🡪actualServiceTime [hours] * priceModel🡪riderRate
        int costRider = actualServiceTime * riderRate;

//        job 🡪costTransport = priceModel🡪transportFee
        int costTransport = transportFee;

//        job 🡪costBranch = priceModel🡪branchRate
        int costBranch = branchRate;

//        compute irrigationPrice
//        job🡪irrigationPrice = costFuel + costRider + costTransport + costBranch
        int irrigationPrice = costFuel + costRider + costTransport + costBranch;

//        round job 🡪irrigationPrice using priceModel🡪roundToNearest (default 500 UGX)
        int roundedIrrigationPrice = (int) Math.round(irrigationPrice / 100.0) * 100;

        tvTotalCost.setText(formatNumber(irrigationPrice));
    }

    // Process data by splitting it into it's various packets
    private TimeSeries processBytes(String pumpDataPacket) {
        String[] splitPumpDataPacket = pumpDataPacket.split("-");
        String packetId = splitPumpDataPacket[0];

        //Data Point 1
        int timestamp1 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 1, 5)));
        int rpm1 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 5, 7)));
        DataPoint dataPoint1 = new DataPoint(timestamp1, rpm1);

        //Data Point 2
        int timestamp2 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 7, 11)));
        int rpm2 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 11, 13)));
        DataPoint dataPoint2 = new DataPoint(timestamp2, rpm2);

        //Data Point 3
        int timestamp3 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 13, 17)));
        int rpm3 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 17, 19)));
        DataPoint dataPoint3 = new DataPoint(timestamp3, rpm3);

        //Data Point 4
        int timestamp4 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 19, 23)));
        int rpm4 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 23, 25)));
        DataPoint dataPoint4 = new DataPoint(timestamp4, rpm4);

        return new TimeSeries(packetId, dataPoint1, dataPoint2, dataPoint3, dataPoint4);
    }

    //This will do the conversion from Little Endian to Big Endian by reversing the point values
    private String[] reverseArray(String[] copyOfRange) {
        for (int i = 0; i < copyOfRange.length / 2; i++) {
            String temp = copyOfRange[i];
            copyOfRange[i] = copyOfRange[copyOfRange.length - i - 1];
            copyOfRange[copyOfRange.length - i - 1] = temp;
        }

        return copyOfRange;
    }

    //This will convert the Little Endian data into Decimal
    private int convertPacketToDecimal(String[] timestamp1) {
        StringBuilder strBuilder = new StringBuilder();
        for (String s : timestamp1) {
            strBuilder.append(s);
        }
        String hex = strBuilder.toString();
        return Integer.parseInt(hex, 16);
    }

    private void getRider() {
        firebase.getRider(job.getRiderKey(), new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                loadingDialog.dismiss();
            }
        });
    }

    private void processJob() {
        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            if (negotiatedPrice >= totalCost * 0.85) {
                setOrderPaid();
                setRiderOwed();
                finish();
            } else {
                showMessage(getApplicationContext(), R.string.text_error_negociated_price);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_negociated_price);
        }
    }

    private void setOrderPaid() {
        job.setStatus(JOB_STATUS_COMPLETED);
        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            job.setAgreedOnPrice(negotiatedPrice);
        }

        firebase.updateJob(jobKey, job);
    }

    private void setRiderOwed() {
        rider.setAmountOwed((int) totalCost);
        firebase.updateRider(job.getRiderKey(), rider);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}