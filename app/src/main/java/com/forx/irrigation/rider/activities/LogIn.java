package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.dialogs.ResetPasswordDialog;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;


@SuppressWarnings("FieldCanBeLocal")
public class LogIn extends AppCompatActivity {

    //Views
    private EditText etEmailAddress, etPassword;
    private Button bLogIn;
    private TextView tvForgotPassword;

    //Dialogs
    private ResetPasswordDialog resetPasswordDialog;
    private LoadingDialog loadingDialog;

    //Others
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.log_in);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();

        etEmailAddress = findViewById(R.id.etEmailAddress);
        etPassword = findViewById(R.id.etPassword);
        bLogIn = findViewById(R.id.bLogIn);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);

        bLogIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processLogIn();
            }
        });

        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetPasswordDialog();
            }
        });
    }

    private void processLogIn() {
        String emailAddress = etEmailAddress.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (emailAddress.length() > 5 && emailAddress.contains("@") && emailAddress.contains(".")) {
            if (password.length() > 5) {
                etEmailAddress.setEnabled(false);
                etPassword.setEnabled(false);

                signInUser(emailAddress, password);
            } else {
                showMessage(getApplicationContext(), R.string.text_error_password);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_email);
        }
    }

    private void signInUser(String emailAddress, String password) {
        loadingDialog = showLoading(this);
        auth.signInWithEmailAndPassword(emailAddress, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        loadingDialog.dismiss();
                        if (task.isSuccessful()) {
                            Intent i = new Intent(getApplicationContext(), MainActivity.class);
                            startActivity(i);
                            finish();
                        } else {
                            etEmailAddress.setEnabled(true);
                            etPassword.setEnabled(true);
                            showMessage(getApplicationContext(), R.string.text_generic_form_error);
                        }
                    }
                });
    }

    private void showResetPasswordDialog() {
        resetPasswordDialog = new ResetPasswordDialog(LogIn.this);
        resetPasswordDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        resetPasswordDialog.show();
        resetPasswordDialog.bResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String emailAddress = resetPasswordDialog.etEmailAddress.getText().toString().trim();

                if (emailAddress.length() > 5 && emailAddress.contains("@") && emailAddress.contains(".")) {
                    resetUserPassword(emailAddress);
                } else {
                    showMessage(getApplicationContext(), R.string.text_error_email);
                }
            }
        });
    }

    private void resetUserPassword(String emailAddress) {
        showResetPasswordLoading(true);
        auth.sendPasswordResetEmail(emailAddress)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        showResetPasswordLoading(false);
                        if (task.isSuccessful()) {
                            resetPasswordDialog.dismiss();
                            showMessage(getApplicationContext(), R.string.text_error_email);
                        } else {
                            showMessage(getApplicationContext(), R.string.text_generic_form_error);
                        }
                    }
                });
    }

    private void showResetPasswordLoading(boolean isLoading) {
        if (isLoading) {
            resetPasswordDialog.bResetPassword.setEnabled(false);
            resetPasswordDialog.bResetPassword.setText(R.string.text_resetting);
        } else {
            resetPasswordDialog.bResetPassword.setEnabled(true);
            resetPasswordDialog.bResetPassword.setText(R.string.text_reset_password);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent i = new Intent(getApplicationContext(), LandingPage.class);
                startActivity(i);
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(getApplicationContext(), LandingPage.class);
        startActivity(i);
        finish();
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}