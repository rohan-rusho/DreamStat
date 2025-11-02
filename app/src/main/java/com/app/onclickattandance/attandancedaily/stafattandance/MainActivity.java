package com.app.onclickattandance.attandancedaily.stafattandance;

import android.app.TimePickerDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputSleepTime, inputWakeTime;
    private CardView resultCardDreamStat;
    private TextView textSleepDuration, textSleepQuality;
    private AppCompatButton btnEstimateSleep, btnCopyDreamStat, btnShareDreamStat, btnResetDreamStat;
    private String sleepTimeStr = "", wakeTimeStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputSleepTime = findViewById(R.id.inputSleepTime);
        inputWakeTime = findViewById(R.id.inputWakeTime);
        resultCardDreamStat = findViewById(R.id.resultCardDreamStat);
        textSleepDuration = findViewById(R.id.textSleepDuration);
        textSleepQuality = findViewById(R.id.textSleepQuality);
        btnEstimateSleep = findViewById(R.id.btnEstimateSleep);
        btnCopyDreamStat = findViewById(R.id.btnCopyDreamStat);
        btnShareDreamStat = findViewById(R.id.btnShareDreamStat);
        btnResetDreamStat = findViewById(R.id.btnResetDreamStat);

        inputSleepTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker(inputSleepTime, true);
            }
        });

        inputWakeTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker(inputWakeTime, false);
            }
        });

        btnEstimateSleep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                estimateSleep();
            }
        });

        btnResetDreamStat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        btnCopyDreamStat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResultToClipboard();
            }
        });

        btnShareDreamStat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });
    }

    private void showTimePicker(final EditText editText, final boolean isSleepTime) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute1) -> {
                    Calendar cal = Calendar.getInstance();
                    cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    cal.set(Calendar.MINUTE, minute1);
                    String timeFormatted = new SimpleDateFormat("hh:mm a", Locale.US).format(cal.getTime());
                    editText.setText(timeFormatted);
                    if (isSleepTime) {
                        sleepTimeStr = timeFormatted;
                    } else {
                        wakeTimeStr = timeFormatted;
                    }
                },
                hour,
                minute,
                false // 12 hour view for AM/PM
        );
        timePickerDialog.show();
    }

    private void estimateSleep() {
        sleepTimeStr = inputSleepTime.getText().toString().trim();
        wakeTimeStr = inputWakeTime.getText().toString().trim();

        if (TextUtils.isEmpty(sleepTimeStr) || TextUtils.isEmpty(wakeTimeStr)) {
            inputSleepTime.setError("Enter Sleep Time");
            inputWakeTime.setError("Enter Wake Time");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.US);
        try {
            Date sleepDate = sdf.parse(sleepTimeStr);
            Date wakeDate = sdf.parse(wakeTimeStr);

            Calendar sleepCal = Calendar.getInstance();
            sleepCal.setTime(sleepDate);
            Calendar wakeCal = Calendar.getInstance();
            wakeCal.setTime(wakeDate);

            // If sleep time is after wake time, assume sleep spans midnight
            long sleepMillis = sleepCal.get(Calendar.HOUR_OF_DAY) * 60 * 60 * 1000 +
                    sleepCal.get(Calendar.MINUTE) * 60 * 1000;
            long wakeMillis = wakeCal.get(Calendar.HOUR_OF_DAY) * 60 * 60 * 1000 +
                    wakeCal.get(Calendar.MINUTE) * 60 * 1000;

            long durationMillis;
            if (wakeMillis > sleepMillis) {
                durationMillis = wakeMillis - sleepMillis;
            } else {
                durationMillis = (24 * 60 * 60 * 1000 - sleepMillis) + wakeMillis;
            }

            double hours = durationMillis / (1000.0 * 60 * 60);
            textSleepDuration.setText("Sleep Duration: " + String.format(Locale.US, "%.2f", hours) + " hours");
            textSleepQuality.setText("Quality Estimate: " + getQualityEstimate(hours));

            resultCardDreamStat.setVisibility(View.VISIBLE);
            btnCopyDreamStat.setVisibility(View.VISIBLE);
            btnShareDreamStat.setVisibility(View.VISIBLE);

        } catch (ParseException e) {
            inputSleepTime.setError("Invalid format (use picker)");
            inputWakeTime.setError("Invalid format (use picker)");
        }
    }

    private String getQualityEstimate(double hours) {
        if (hours >= 8 && hours <= 9) {
            return "Excellent";
        } else if (hours >= 7) {
            return "Good";
        } else if (hours >= 6) {
            return "Fair";
        } else {
            return "Poor";
        }
    }

    private void resetForm() {
        inputSleepTime.setText("");
        inputWakeTime.setText("");
        resultCardDreamStat.setVisibility(View.GONE);
        btnCopyDreamStat.setVisibility(View.GONE);
        btnShareDreamStat.setVisibility(View.GONE);
        sleepTimeStr = "";
        wakeTimeStr = "";
    }

    private void copyResultToClipboard() {
        String result = textSleepDuration.getText().toString() + "\n" + textSleepQuality.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Sleep Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textSleepDuration.getText().toString() + "\n" + textSleepQuality.getText().toString();
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
        Toast.makeText(this, "Sharing result...", Toast.LENGTH_SHORT).show();
    }
}