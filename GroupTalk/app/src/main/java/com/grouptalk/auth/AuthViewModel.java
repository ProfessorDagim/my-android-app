package com.grouptalk.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;
import com.grouptalk.common.FirebaseManager;

import java.util.HashMap;
import java.util.Map;

public class AuthViewModel extends ViewModel {

    public enum AuthStatus { IDLE, LOADING, AUTHENTICATED, UNAUTHENTICATED, ERROR }

    private final MutableLiveData<AuthStatus> status = new MutableLiveData<>(AuthStatus.IDLE);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final FirebaseAuth auth = FirebaseManager.getInstance().getAuth();

    public LiveData<AuthStatus> getStatus() { return status; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void checkAuthState() {
        FirebaseUser user = auth.getCurrentUser();
        status.setValue(user != null ? AuthStatus.AUTHENTICATED : AuthStatus.UNAUTHENTICATED);
    }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) return;
        status.setValue(AuthStatus.LOADING);
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> status.setValue(AuthStatus.AUTHENTICATED))
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(AuthStatus.ERROR);
            });
    }

    public void register(String email, String password, String fullName) {
        if (email.isEmpty() || password.isEmpty()) return;
        status.setValue(AuthStatus.LOADING);
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user == null) {
                    errorMessage.setValue("User creation failed");
                    status.setValue(AuthStatus.ERROR);
                    return;
                }
                // Update display name
                user.updateProfile(new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName).build())
                    .addOnCompleteListener(profileTask -> {
                        // Save to Realtime Database (More likely to be free/no billing)
                        Map<String, Object> userData = new HashMap<>();
                        userData.put("fullName", fullName);
                        userData.put("email", email);
                        
                        FirebaseDatabase.getInstance().getReference("users")
                            .child(user.getUid())
                            .setValue(userData)
                            .addOnCompleteListener(t -> {
                                // Even if database fails, we proceed so you can see the home page
                                status.setValue(AuthStatus.AUTHENTICATED);
                            });
                    });
            })
            .addOnFailureListener(e -> {
                errorMessage.setValue(e.getMessage());
                status.setValue(AuthStatus.ERROR);
            });
    }

    public void logout() {
        auth.signOut();
        status.setValue(AuthStatus.UNAUTHENTICATED);
    }
}
