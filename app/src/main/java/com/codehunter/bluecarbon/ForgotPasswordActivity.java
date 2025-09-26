package com.codehunter.bluecarbon;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private AppCompatButton btnResetPassword;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        btnResetPassword.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Enter your email");
                return;
            }

            // Send reset email
            mAuth.fetchSignInMethodsForEmail(email).addOnCompleteListener(task -> {
                if (task.isSuccessful() && !task.getResult().getSignInMethods().isEmpty()) {
                    mAuth.sendPasswordResetEmail(email)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Reset link sent to your email", Toast.LENGTH_LONG).show();

                                // OPTIONAL: If you want, also update in Realtime DB for records
                                String uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
                                if (uid != null) {
                                    FirebaseDatabase.getInstance().getReference("Users")
                                            .child(uid)
                                            .child("passwordResetAt")
                                            .setValue(System.currentTimeMillis());
                                }
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                } else {
                    Toast.makeText(this, "No account found with this email", Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
