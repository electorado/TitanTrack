package com.ungatrack.view.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.signature.ObjectKey;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ungatrack.R;
import com.ungatrack.view.activities.LoginActivity;
import com.ungatrack.utils.SessionManager;
import com.ungatrack.utils.Validators;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ProfileFragment extends Fragment {

    // Componentes visuales de Avatar y Hardware de Cámara
    private ImageView ivProfileAvatar;
    private FloatingActionButton btnProfileCamera;

    // Componentes visuales de datos de usuario
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextInputLayout tilNewPassword;
    private TextInputLayout tilConfirmPassword;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmPassword;
    private MaterialButton btnUpdatePassword;
    private MaterialButton btnLogout;

    // Gestión de configuración y preferencias
    private SessionManager sessionManager;
    private RadioGroup rgUnitSystem;
    private RadioButton rbMetric;
    private RadioButton rbImperial;

    // Contratos de Activity Result para permisos en runtime y hardware de cámara
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;
    private ActivityResultLauncher<Void> takePictureLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerActivityContracts();
    }

    /**
     * Inicialización y registro de contratos de Activity Result desacoplados del ciclo de vida.
     */
    private void registerActivityContracts() {
        // 1. Contrato para la solicitud dinámica de permisos en tiempo de ejecución (Runtime Permissions)
        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        launchCameraCapture();
                    } else {
                        if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                            showCameraRationaleDialog();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Permiso de cámara denegado. Habilítalo en los ajustes del dispositivo.",
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                }
        );

        // 2. Contrato para interactuar con el hardware de cámara y capturar el Bitmap resultante
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap != null) {
                        saveAvatarToInternalStorage(bitmap);

                        // Renderizado reactivo con transformación circular mediante Glide
                        Glide.with(this)
                                .load(bitmap)
                                .circleCrop()
                                .placeholder(R.drawable.ic_image_placeholder)
                                .error(R.drawable.ic_broken_image)
                                .into(ivProfileAvatar);

                        Toast.makeText(requireContext(), "Foto de perfil actualizada", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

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
        loadSavedAvatar();
        setupListeners();
    }

    private void saveAvatarToInternalStorage(Bitmap bitmap) {
        File avatarFile = new File(requireContext().getFilesDir(), "avatar_profile.png");
        try (FileOutputStream out = new FileOutputStream(avatarFile)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException ignored) {
        }
    }

    private void loadSavedAvatar() {
        File avatarFile = new File(requireContext().getFilesDir(), "avatar_profile.png");
        if (avatarFile.exists()) {
            Glide.with(this)
                    .load(avatarFile)
                    .signature(new ObjectKey(avatarFile.lastModified()))
                    .circleCrop()
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_broken_image)
                    .into(ivProfileAvatar);
        }
    }

    private void initViews(View view) {
        ivProfileAvatar = view.findViewById(R.id.iv_profile_avatar);
        btnProfileCamera = view.findViewById(R.id.btn_profile_camera);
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

        tvProfileName.setText(name != null && !name.isEmpty() ? name : "Usuario UngaTrack");
        tvProfileEmail.setText(email != null && !email.isEmpty() ? email : "Sin correo registrado");

        // Carga inicial del avatar por defecto con transformación circular mediante Glide
        Glide.with(this)
                .load(R.drawable.ic_nav_profile)
                .circleCrop()
                .placeholder(R.drawable.ic_image_placeholder)
                .into(ivProfileAvatar);
    }

    private void setupListeners() {
        // Disparador de interacción con la cámara sobre avatar o botón flotante
        View.OnClickListener cameraClickListener = v -> handleCameraAction();
        ivProfileAvatar.setOnClickListener(cameraClickListener);
        if (btnProfileCamera != null) {
            btnProfileCamera.setOnClickListener(cameraClickListener);
        }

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

    /**
     * Evalúa el estado del permiso en tiempo de ejecución antes de interactuar con el hardware de cámara.
     */
    private void handleCameraAction() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCameraCapture();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            showCameraRationaleDialog();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /**
     * Despliega un cuadro de diálogo pedagógico (Rationale Dialog) conforme a las directrices de seguridad de Android.
     */
    private void showCameraRationaleDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Permiso de Cámara Requerido")
                .setMessage("UngaTrack requiere acceso a la cámara para capturar y personalizar tu fotografía de perfil.")
                .setPositiveButton("Conceder", (dialog, which) ->
                        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Despacha el contrato de captura fotográfica hacia el subsistema de cámara del dispositivo o emulador AVD.
     */
    private void launchCameraCapture() {
        takePictureLauncher.launch(null);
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
