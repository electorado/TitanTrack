package com.titantrack.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.titantrack.R;
import com.titantrack.activities.LoginActivity;
import com.titantrack.utils.SessionManager;
import com.titantrack.utils.Validators;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextInputLayout tilNewPassword;
    private TextInputLayout tilConfirmPassword;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmPassword;
    private MaterialButton btnUpdatePassword;
    private MaterialButton btnLogout;

    private SessionManager sessionManager;
    private RadioGroup rgUnitSystem;
    private RadioButton rbMetric;
    private RadioButton rbImperial;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());

        initViews(view);
        loadSessionData();
        setupListeners();
    }

    private void initViews(View view) {
        tvProfileName = view.findViewById(R.id.tv_profile_name);
        tvProfileEmail = view.findViewById(R.id.tv_profile_email);
        tilNewPassword = view.findViewById(R.id.til_profile_new_password);
        tilConfirmPassword = view.findViewById(R.id.til_profile_confirm_password);
        etNewPassword = view.findViewById(R.id.et_profile_new_password);
        etConfirmPassword = view.findViewById(R.id.et_profile_confirm_password);
        btnUpdatePassword = view.findViewById(R.id.btn_profile_update_password);
        btnLogout = view.findViewById(R.id.btn_profile_logout);
        rgUnitSystem = view.findViewById(R.id.rg_unit_system);
        rbMetric = view.findViewById(R.id.rb_metric);
        rbImperial = view.findViewById(R.id.rb_imperial);
    }

    private void loadSessionData() {
        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String currentUnit = sessionManager.getUnitSystem();
        rgUnitSystem.clearCheck();

        if (SessionManager.UNIT_IMPERIAL.equals(currentUnit)) {
            rbImperial.setChecked(true);
        } else {
            rbMetric.setChecked(true);
        }

        tvProfileName.setText(name != null && !name.isEmpty() ? name : "Usuario TitanTrack");
        tvProfileEmail.setText(email != null && !email.isEmpty() ? email : "Sin correo registrado");
    }

    private void setupListeners() {
        rgUnitSystem.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_imperial) {
                sessionManager.setUnitSystem(SessionManager.UNIT_IMPERIAL);
                Toast.makeText(requireContext(), "Preferencia: Sistema Imperial", Toast.LENGTH_SHORT).show();
            } else {
                sessionManager.setUnitSystem(SessionManager.UNIT_METRIC);
                Toast.makeText(requireContext(), "Preferencia: Sistema Métrico", Toast.LENGTH_SHORT).show();
            }
        });
        btnUpdatePassword.setOnClickListener(v -> handleUpdatePassword());
        btnLogout.setOnClickListener(v -> handleLogout());
    }

    private void handleUpdatePassword() {

        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(newPassword)) {
            tilNewPassword.setError("Introduce una contraseña");
            isValid = false;
        } else if (!Validators.isPasswordStrong(newPassword)) {
            tilNewPassword.setError("Mín. 8 caracteres, mayúscula, minúscula, número y símbolo (@#$%^&+=!._*?~-)");
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Confirma la contraseña");
            isValid = false;
        } else if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError("Las contraseñas no coinciden");
            isValid = false;
        }

        if (isValid) {
            sessionManager.updatePassword(newPassword);
            Toast.makeText(requireContext(), "Contraseña actualizada localmente", Toast.LENGTH_SHORT).show();
            etNewPassword.setText("");
            etConfirmPassword.setText("");
        }
    }

    private void handleLogout() {
        sessionManager.logoutUser();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}