package com.forx.irrigation.rider.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.Locale;

import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Rider extends Fragment {

    //Views
    private View rootView;
    private TextView tvToolbarText;
    private CircularImageView ivRiderPicture;
    private TextView tvRiderName, tvRiderPhoneNumber, tvAmountOwed, tvRiderStatus;
    private RelativeTimeTextView tvLastRiderOrder;

    //Strings
    private String riderKey;

    //Products
    private RiderItem rider;

    //Others
    private LoadingDialog loadingDialog;
    private PreferenceUtils preferences;
    private FirebaseUtils firebase;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.view_rider, container, false);

        setUp();
        getRider();

        return rootView;
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(getActivity());
        loadingDialog = showLoading(getActivity());

        ivRiderPicture = rootView.findViewById(R.id.ivRiderPicture);
        tvRiderName = rootView.findViewById(R.id.tvRiderName);
        tvRiderPhoneNumber = rootView.findViewById(R.id.tvRiderPhoneNumber);
        tvAmountOwed = rootView.findViewById(R.id.tvAmountOwed);
        tvRiderStatus = rootView.findViewById(R.id.tvRiderStatus);
        tvLastRiderOrder = rootView.findViewById(R.id.tvLastRiderOrder);
    }

    private void getRider() {
        firebase.getRider(preferences.getRiderKey(), new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                if (rider != null) {
                    setData();
                }
            }
        });
    }

    private void setData() {
        tvRiderName.setText(rider.getName());
        tvRiderPhoneNumber.setText(rider.getPhoneNumber());
        tvAmountOwed.setText(String.format(Locale.getDefault(), "UGX %s", formatNumber(rider.getAmountOwed())));
        tvRiderStatus.setText(R.string.text_active);
        tvLastRiderOrder.setReferenceTime(formatTime(rider.getLastOrder()).getTime());
        loadingDialog.dismiss();
    }
}