package com.forx.irrigation.rider.dialogs;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatDialog;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.forx.irrigation.rider.R;


public class ResetPasswordDialog extends AppCompatDialog {

    private final Activity activity;
    private ImageView ivClose;
    public EditText etEmailAddress;
    private TextView tvResetPasswordPrompt;
    public Button bResetPassword;

    public ResetPasswordDialog(Activity activity) {
        super(activity);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.reset_password_dialog);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(activity, R.color.colorWhite));
        }

        setUp();
    }

    private void setUp() {
        Typeface fontRegular = Typeface.createFromAsset(activity.getAssets(), activity.getString(R.string.font));

        tvResetPasswordPrompt = findViewById(R.id.tvResetPasswordPrompt);
        etEmailAddress = findViewById(R.id.etEmailAddress);
        bResetPassword = findViewById(R.id.bResetPassword);

        tvResetPasswordPrompt.setTypeface(fontRegular);
        bResetPassword.setTypeface(fontRegular);

        ivClose = findViewById(R.id.ivClose);
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
    }
}
