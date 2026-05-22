package com.grouptalk.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.grouptalk.R;
import com.grouptalk.common.FirebaseManager;
import com.grouptalk.databinding.ActivityLoginBinding;
import com.grouptalk.rooms.MyRoomsActivity;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;
    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;
    private GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Redirect if already logged in
        if (FirebaseManager.getInstance().getAuth().getCurrentUser() != null) {
            startActivity(new Intent(this, MyRoomsActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Google Sign-In setup
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        observeViewModel();
        setupClickListeners();
    }

    private void observeViewModel() {
        viewModel.getStatus().observe(this, status -> {
            switch (status) {
                case LOADING:
                    binding.btnLogin.setEnabled(false);
                    binding.progressBar.setVisibility(View.VISIBLE);
                    break;
                case AUTHENTICATED:
                    startActivity(new Intent(this, MyRoomsActivity.class));
                    finish();
                    break;
                case ERROR:
                    binding.btnLogin.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);
                    break;
                default:
                    binding.btnLogin.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);
            }
        });

        viewModel.getErrorMessage().observe(this, msg -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        });
    }

    private void setupClickListeners() {
        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            viewModel.login(email, password);
        });

        binding.btnGoogle.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });

        binding.tvGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        android.util.Log.d("GroupTalkAuth", "onActivityResult: req=" + requestCode + ", res=" + resultCode);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(com.google.android.gms.common.api.ApiException.class);
                android.util.Log.d("GroupTalkAuth", "Google sign-in success: " + account.getEmail());
                AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
                FirebaseAuth.getInstance().signInWithCredential(credential)
                    .addOnSuccessListener(r -> {
                        android.util.Log.d("GroupTalkAuth", "Firebase auth success");
                        startActivity(new Intent(this, MyRoomsActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        android.util.Log.e("GroupTalkAuth", "Firebase auth failed", e);
                        Toast.makeText(this, "Firebase Auth failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
            } catch (com.google.android.gms.common.api.ApiException e) {
                android.util.Log.e("GroupTalkAuth", "Google sign-in failed. Code=" + e.getStatusCode(), e);
                Toast.makeText(this, "Google sign-in failed (Code " + e.getStatusCode() + ")", Toast.LENGTH_LONG).show();
            }
        }
    }
}
