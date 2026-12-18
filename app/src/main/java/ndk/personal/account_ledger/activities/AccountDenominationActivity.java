package ndk.personal.account_ledger.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ndk.personal.account_ledger.R;
import ndk.personal.account_ledger.constants.ApplicationSpecification;
import ndk.utils_android16.network_task.HttpApiSelectTaskWrapper;

public class AccountDenominationActivity extends AppCompatActivity {

    private static final String[] DENOMINATION_KEYS = {
            "notes_500", "notes_200", "notes_100", "notes_50", "notes_20", "notes_10", "notes_5",
            "notes_2", "notes_1", "coins_20", "coins_10", "coins_5", "coins_2", "coins_1", "coins_0_5"
    };

    private static final String[] DENOMINATION_LABELS = {
            "₹500 note", "₹200 note", "₹100 note", "₹50 note", "₹20 note", "₹10 note", "₹5 note",
            "₹2 note", "₹1 note", "₹20 coin", "₹10 coin", "₹5 coin", "₹2 coin", "₹1 coin", "₹0.50 coin"
    };

    private static final int[] DENOMINATION_PAISE_VALUES = {
            50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 2000, 1000, 500, 200, 100, 50
    };

    private ProgressBar progressBar;
    private ScrollView scrollView;
    private TextView accountNameTextView;
    private TableLayout denominationTable;
    private TextView denominationTotalTextView;
    private TextView ledgerNetTextView;
    private TextView reconciliationWarningTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_denominations);
        setTitle("Current Denominations");

        progressBar = findViewById(R.id.progress_bar_denominations);
        scrollView = findViewById(R.id.scroll_view_denominations);
        accountNameTextView = findViewById(R.id.account_name);
        denominationTable = findViewById(R.id.denomination_table);
        denominationTotalTextView = findViewById(R.id.denomination_total);
        ledgerNetTextView = findViewById(R.id.ledger_net);
        reconciliationWarningTextView = findViewById(R.id.reconciliation_warning);

        String accountFullName = getIntent().getStringExtra("account_full_name");
        accountNameTextView.setText(accountFullName == null || accountFullName.isEmpty() ? "Current Wallet" : accountFullName);

        String url = getIntent().getStringExtra("URL");

        if (url == null || url.isEmpty()) {

            progressBar.setVisibility(View.GONE);
            scrollView.setVisibility(View.VISIBLE);
            denominationTable.setVisibility(View.GONE);
            reconciliationWarningTextView.setText("Unable to retrieve account denominations");
            return;
        }

        HttpApiSelectTaskWrapper.executeGetThenReturnJsonObject(
                url,
                this,
                progressBar,
                scrollView,
                ApplicationSpecification.APPLICATION_NAME,
                jsonObject -> {

                    progressBar.setVisibility(View.GONE);
                    scrollView.setVisibility(View.VISIBLE);
                    renderResponse(jsonObject);
                }
        );
    }

    private void renderResponse(JSONObject jsonObject) {

        if (jsonObject == null) {

            showError("Unable to parse denominations response");
            return;
        }

        int status = jsonObject.optInt("status", -1);

        if (status != 0) {

            showError(jsonObject.optString("error", "Unknown API error"));
            return;
        }

        try {

            JSONObject countsObject = jsonObject.getJSONObject("counts");
            long[] counts = new long[DENOMINATION_KEYS.length];
            boolean hasNegativeCount = false;

            for (int i = 0; i < DENOMINATION_KEYS.length; i++) {

                counts[i] = countsObject.getLong(DENOMINATION_KEYS[i]);

                if (counts[i] < 0) {

                    hasNegativeCount = true;
                }
            }

            long totalPaise = jsonObject.getLong("total_paise");
            long ledgerNetPaise = jsonObject.getLong("ledger_net_paise");
            long unclassifiedNetPaise = jsonObject.getLong("unclassified_net_paise");
            int unclassifiedCount = jsonObject.getInt("unclassified_transaction_count");
            int partialCount = jsonObject.getInt("partial_denomination_transaction_count");

            populateTable(counts);
            denominationTotalTextView.setText("Total: " + formatPaise(totalPaise));
            ledgerNetTextView.setText("Ledger net: " + formatPaise(ledgerNetPaise));

            List<String> warnings = new ArrayList<>();

            if (unclassifiedCount > 0 || partialCount > 0) {

                warnings.add(String.format(Locale.US,
                        "Warning: %d unclassified and %d partial transactions; unclassified net %s",
                        unclassifiedCount, partialCount, formatPaise(unclassifiedNetPaise)));
            }

            if (ledgerNetPaise != totalPaise) {

                warnings.add(String.format(Locale.US,
                        "Warning: ledger net %s does not match denomination total %s",
                        formatPaise(ledgerNetPaise), formatPaise(totalPaise)));
            }

            if (hasNegativeCount) {

                warnings.add("Warning: one or more denomination counts are negative");
            }

            reconciliationWarningTextView.setText(warnings.isEmpty() ? "" : TextUtils.join("\n", warnings));
            reconciliationWarningTextView.setVisibility(warnings.isEmpty() ? View.GONE : View.VISIBLE);
            denominationTable.setVisibility(View.VISIBLE);
        } catch (JSONException e) {

            showError("Unable to parse denominations response");
        }
    }

    private void populateTable(long[] counts) {

        denominationTable.removeAllViews();
        addTableRow("Denomination", "Count", "Subtotal", true);

        for (int i = 0; i < DENOMINATION_KEYS.length; i++) {

            long subtotalPaise = counts[i] * DENOMINATION_PAISE_VALUES[i];
            addTableRow(DENOMINATION_LABELS[i], String.valueOf(counts[i]), formatPaise(subtotalPaise), false);
        }
    }

    private void addTableRow(String label, String count, String subtotal, boolean bold) {

        TableRow row = new TableRow(this);
        TextView labelView = createCell(label, bold);
        TextView countView = createCell(count, bold);
        TextView subtotalView = createCell(subtotal, bold);
        row.addView(labelView);
        row.addView(countView);
        row.addView(subtotalView);
        denominationTable.addView(row);
    }

    private TextView createCell(String text, boolean bold) {

        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(0, 8, 16, 8);

        if (bold) {

            textView.setTypeface(textView.getTypeface(), android.graphics.Typeface.BOLD);
        }

        return textView;
    }

    private void showError(String message) {

        denominationTable.setVisibility(View.GONE);
        reconciliationWarningTextView.setText(message);
        reconciliationWarningTextView.setVisibility(View.VISIBLE);
    }

    private String formatPaise(long paise) {

        long absolutePaise = Math.abs(paise);
        String sign = paise < 0 ? "-" : "";
        return sign + "₹" + String.format(Locale.US, "%,d.%02d", absolutePaise / 100, absolutePaise % 100);
    }
}
