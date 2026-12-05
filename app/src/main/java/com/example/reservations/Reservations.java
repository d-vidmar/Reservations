package com.example.reservations;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class Reservations extends AppCompatActivity {

    private String selectedPoseg = "";
    private String selectedContactMethod = "";
    private Calendar selectedCalendar = Calendar.getInstance();
    private boolean isDateSelected = false;
    private boolean isTimeSelected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reservations);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Header Title
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        String deviceName = getIntent().getStringExtra("device_name");
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = "Računalnik";
        }
        tvHeaderTitle.setText(getString(R.string.app_name) + " • " + deviceName); // Or dynamic header

        // Back button
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Spinner setup
        Spinner spinnerPoseg = findViewById(R.id.spinnerPoseg);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.vrsta_posega_array,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPoseg.setAdapter(adapter);

        spinnerPoseg.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPoseg = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedPoseg = "";
            }
        });

        // Date and Time pickers
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvTime = findViewById(R.id.tvTime);

        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        tvDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedCalendar.set(Calendar.YEAR, selectedYear);
                        selectedCalendar.set(Calendar.MONTH, selectedMonth);
                        selectedCalendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                        isDateSelected = true;
                        String dateStr = String.format("%02d. %02d. %d", selectedDay, selectedMonth + 1, selectedYear);
                        tvDate.setText(dateStr);
                    },
                    year, month, day
            );
            // Prevent selecting dates in the past
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();
        });

        tvTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    this,
                    (view, selectedHour, selectedMinute) -> {
                        selectedCalendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                        selectedCalendar.set(Calendar.MINUTE, selectedMinute);
                        isTimeSelected = true;
                        String timeStr = String.format("%02d : %02d", selectedHour, selectedMinute);
                        tvTime.setText(timeStr);
                    },
                    hour, minute, true
            );
            timePickerDialog.show();
        });

        // RadioGroup for contact method
        RadioGroup rgContact = findViewById(R.id.rgContact);
        rgContact.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton rb = findViewById(checkedId);
            if (rb != null) {
                selectedContactMethod = rb.getText().toString();
                Toast.makeText(this, "Izbran način kontakta: " + selectedContactMethod, Toast.LENGTH_SHORT).show();
            }
        });

        // Confirm button
        Button btnConfirm = findViewById(R.id.btnConfirm);
        EditText etName = findViewById(R.id.etName);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPhone = findViewById(R.id.etPhone);

        String finalDeviceName = deviceName;
        btnConfirm.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError(getString(R.string.error_name));
                etName.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                etEmail.setError(getString(R.string.error_email));
                etEmail.requestFocus();
                return;
            }
            if (phone.isEmpty()) {
                etPhone.setError(getString(R.string.error_phone));
                etPhone.requestFocus();
                return;
            }
            if (!isDateSelected) {
                Toast.makeText(this, R.string.toast_select_date, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isTimeSelected) {
                Toast.makeText(this, R.string.toast_select_time, Toast.LENGTH_SHORT).show();
                return;
            }
            // Check if date is in the past
            Calendar now = Calendar.getInstance();
            if (selectedCalendar.before(now)) {
                Toast.makeText(this, "Izbrani datum in ura ne smeta biti v preteklosti.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedContactMethod.isEmpty()) {
                Toast.makeText(this, R.string.toast_select_contact, Toast.LENGTH_SHORT).show();
                return;
            }

            String dateText = tvDate.getText().toString().trim();
            String timeText = tvTime.getText().toString().trim();

            showConfirmationDialog(finalDeviceName, name, dateText, timeText);
        });
    }

    private void showConfirmationDialog(String deviceName, String name, String dateText, String timeText) {
        String summary = deviceName + " • " + selectedPoseg + "\n" +
                name + "\n" +
                dateText + " ob " + timeText + "\n" +
                "Način kontakta: " + selectedContactMethod + "\n\n" +
                "Želite potrditi rezervacijo?";

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(summary)
                .setPositiveButton(R.string.dialog_confirm, (dialog, which) -> {
                    Toast.makeText(this, R.string.toast_success, Toast.LENGTH_LONG).show();
                })
                .setNegativeButton(R.string.dialog_cancel, (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
}
