package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.textfield.TextInputLayout;
import androidx.appcompat.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.ManagerItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class SignUp extends AppCompatActivity {

    //Views
    private TextInputLayout tilName, tilEmailAddress, tilPhoneNumber, tilPassword;
    private EditText etName, etEmailAddress, etPhoneNumber, etPassword;
    private Button bSignUp;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Others
    private FirebaseAuth auth;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.sign_up);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();

        tilName = findViewById(R.id.tilFarmerName);
        tilEmailAddress = findViewById(R.id.tilEmailAddress);
        tilPhoneNumber = findViewById(R.id.tilPhoneNumber);
        tilPassword = findViewById(R.id.tilPassword);
        etName = findViewById(R.id.etFarmerName);
        etEmailAddress = findViewById(R.id.etEmailAddress);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etPassword = findViewById(R.id.etPassword);
        bSignUp = findViewById(R.id.bSignUp);

        bSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String emailAddress = etEmailAddress.getText().toString().trim();
                String phoneNumber = etPhoneNumber.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (name.length() > 3) {
                    if (emailAddress.length() > 5 && emailAddress.contains("@") && emailAddress.contains(".")) {
                        if (phoneNumber.length() > 5) {
                            if (password.length() > 5) {
                                etName.setEnabled(false);
                                etEmailAddress.setEnabled(false);
                                etPhoneNumber.setEnabled(false);
                                etPassword.setEnabled(false);

                                createUserAccount(name, emailAddress, phoneNumber, password);
                            } else {
                                showMessage(getApplicationContext(), R.string.text_error_password);
                            }
                        } else {
                            showMessage(getApplicationContext(), R.string.text_error_phone_number);
                        }
                    } else {
                        showMessage(getApplicationContext(), R.string.text_error_email);
                    }
                } else {
                    showMessage(getApplicationContext(), R.string.text_error_length);
                }
            }
        });
    }

    private void createUserAccount(final String name, final String emailAddress, final String phoneNumber, String password) {
        loadingDialog = showLoading(this);
        auth.createUserWithEmailAndPassword(emailAddress, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        loadingDialog.dismiss();
                        if (task.isSuccessful()) {
                            FirebaseUser firebaseUser = auth.getCurrentUser();
                            ManagerItem user = new ManagerItem(firebaseUser.getUid(), name, emailAddress, phoneNumber);
                            firebase.addManager(user);
                            Intent i = new Intent(getApplicationContext(), MainActivity.class);
                            startActivity(i);
                            finish();
                        } else {
                            etName.setEnabled(true);
                            etEmailAddress.setEnabled(true);
                            etPhoneNumber.setEnabled(true);
                            etPassword.setEnabled(true);

                            showMessage(getApplicationContext(), R.string.text_generic_form_error);
                        }
                    }
                });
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