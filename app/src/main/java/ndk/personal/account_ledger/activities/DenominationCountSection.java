package ndk.personal.account_ledger.activities;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.util.Pair;

import java.util.Locale;

import ndk.personal.account_ledger.R;

class DenominationCountSection {

    private final EditText[] countFields;
    private final TextView totalTextView;

    DenominationCountSection(AppCompatActivity activity) {

        countFields = new EditText[]{
                activity.findViewById(R.id.count_notes_500),
                activity.findViewById(R.id.count_notes_200),
                activity.findViewById(R.id.count_notes_100),
                activity.findViewById(R.id.count_notes_50),
                activity.findViewById(R.id.count_notes_20),
                activity.findViewById(R.id.count_notes_10),
                activity.findViewById(R.id.count_notes_5),
                activity.findViewById(R.id.count_notes_2),
                activity.findViewById(R.id.count_notes_1),
                activity.findViewById(R.id.count_coins_20),
                activity.findViewById(R.id.count_coins_10),
                activity.findViewById(R.id.count_coins_5),
                activity.findViewById(R.id.count_coins_2),
                activity.findViewById(R.id.count_coins_1),
                activity.findViewById(R.id.count_coins_0_5)
        };
        totalTextView = activity.findViewById(R.id.denomination_total);

        TextWatcher denominationTextWatcher = new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {

                updateTotal();
            }
        };

        for (EditText countField : countFields) {

            countField.addTextChangedListener(denominationTextWatcher);
        }

        updateTotal();
    }

    EditText[] getCountFields() {

        return countFields;
    }

    String validate(double amount, boolean mandatory) {

        return InsertTransactionV2Utils.validateDenominations(countFields, amount, mandatory);
    }

    Pair[] buildParams() {

        return InsertTransactionV2Utils.buildDenominationParams(countFields);
    }

    private void updateTotal() {

        int totalPaise = 0;

        for (int i = 0; i < countFields.length; i++) {

            String countText = countFields[i].getText().toString().trim();

            if (!countText.isEmpty()) {

                try {

                    totalPaise += Integer.parseInt(countText) * InsertTransactionV2Utils.DENOMINATION_PAISE_VALUES[i];

                } catch (NumberFormatException ignored) {

                }
            }
        }

        totalTextView.setText(String.format(Locale.US, "Denomination Total : ₹%.2f", totalPaise / 100.0));
    }
}
