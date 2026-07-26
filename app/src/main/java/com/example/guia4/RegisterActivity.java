package com.example.guia4;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 201;

    private EditText edtFullName;
    private EditText edtEmail;
    private EditText edtPhone;
    private EditText edtBirthDate;
    private EditText edtAddress;
    private TextView txtCameraStatus;
    private ImageView imgProfile;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    Bitmap imageBitmap = (Bitmap) extras.get("data");
                    imgProfile.setImageBitmap(imageBitmap);
                    txtCameraStatus.setText(R.string.photo_selected);
                    txtCameraStatus.setBackgroundResource(R.drawable.status_success);
                }
            }
    );

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imgProfile.setImageURI(uri);
                    txtCameraStatus.setText(R.string.photo_selected);
                    txtCameraStatus.setBackgroundResource(R.drawable.status_success);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtFullName = findViewById(R.id.edtFullName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtBirthDate = findViewById(R.id.edtBirthDate);
        edtAddress = findViewById(R.id.edtAddress);
        txtCameraStatus = findViewById(R.id.txtCameraStatus);
        imgProfile = findViewById(R.id.imgProfile);
        TextView btnTakePhoto = findViewById(R.id.btnTakePhoto);
        TextView btnSave = findViewById(R.id.btnSave);

        btnTakePhoto.setOnClickListener(view -> showPhotoOptionsDialog());
        btnSave.setOnClickListener(view -> saveProfile());
    }

    private void showPhotoOptionsDialog() {
        String[] options = {getString(R.string.option_camera), getString(R.string.option_gallery)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.select_photo_title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkCameraPermission();
                    } else {
                        galleryLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            updateCameraStatus(true);
            launchCamera();
        } else {
            requestCameraPermission();
        }
    }

    private void launchCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            cameraLauncher.launch(takePictureIntent);
        }
    }

    private void requestCameraPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.camera_permission_title)
                    .setMessage(R.string.camera_permission_reason)
                    .setPositiveButton(R.string.accept, (dialog, which) -> launchPermissionRequest())
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        } else {
            launchPermissionRequest();
        }
    }

    private void launchPermissionRequest() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMERA_PERMISSION
        );
    }

    private void updateCameraStatus(boolean granted) {
        if (granted) {
            txtCameraStatus.setText(R.string.camera_permission_granted);
            txtCameraStatus.setBackgroundResource(R.drawable.status_success);
            txtCameraStatus.setTextColor(ContextCompat.getColor(this, R.color.profile_primary));
        } else {
            txtCameraStatus.setText(R.string.camera_permission_denied);
            txtCameraStatus.setBackgroundResource(R.drawable.status_error);
            txtCameraStatus.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }
    }

    private void saveProfile() {
        String fullName = edtFullName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String birthDate = edtBirthDate.getText().toString().trim();
        String address = edtAddress.getText().toString().trim();

        boolean valid = true;
        if (TextUtils.isEmpty(fullName)) {
            edtFullName.setError(getString(R.string.required_field));
            valid = false;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError(getString(R.string.invalid_email));
            valid = false;
        }
        if (!phone.matches("^[0-9]{8,15}$")) {
            edtPhone.setError(getString(R.string.invalid_phone));
            valid = false;
        }
        if (!isValidDate(birthDate)) {
            edtBirthDate.setError(getString(R.string.invalid_date));
            valid = false;
        }
        if (TextUtils.isEmpty(address)) {
            edtAddress.setError(getString(R.string.required_field));
            valid = false;
        }

        if (!valid) {
            Toast.makeText(this, R.string.correct_form_errors, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, SummaryActivity.class);
        intent.putExtra(SummaryActivity.EXTRA_FULL_NAME, fullName);
        intent.putExtra(SummaryActivity.EXTRA_EMAIL, email);
        intent.putExtra(SummaryActivity.EXTRA_PHONE, phone);
        intent.putExtra(SummaryActivity.EXTRA_BIRTH_DATE, birthDate);
        intent.putExtra(SummaryActivity.EXTRA_ADDRESS, address);
        if (selectedImageUri != null) {
            intent.putExtra(SummaryActivity.EXTRA_IMAGE_URI, selectedImageUri.toString());
        }
        startActivity(intent);
    }

    private boolean isValidDate(String value) {
        if (!value.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            return false;
        }

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        format.setLenient(false);
        try {
            format.parse(value);
            return true;
        } catch (ParseException exception) {
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                updateCameraStatus(true);
                launchCamera();
            } else {
                updateCameraStatus(false);
            }
        }
    }
}
