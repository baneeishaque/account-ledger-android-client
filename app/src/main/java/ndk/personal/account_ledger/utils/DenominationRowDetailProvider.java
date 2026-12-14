package ndk.personal.account_ledger.utils;

import org.json.JSONObject;

import ndk.personal.account_ledger.activities.InsertTransactionV2Utils;
import ndk.utils_android16.widgets.pass_book.RowDetailProvider;

public class DenominationRowDetailProvider implements RowDetailProvider {

    private static final String[] DENOMINATION_LABELS = {"500", "200", "100", "50", "20", "10", "5", "2", "1", "C20", "C10", "C5", "C2", "C1", "C0.5"};

    @Override
    public String getRowDetail(JSONObject transactionRow) {

        StringBuilder rowDetailBuilder = new StringBuilder();

        for (int i = 0; i < InsertTransactionV2Utils.DENOMINATION_PARAM_NAMES.length; i++) {

            int count = transactionRow.optInt(InsertTransactionV2Utils.DENOMINATION_PARAM_NAMES[i], 0);

            if (count == 0) {

                continue;
            }

            if (rowDetailBuilder.length() != 0) {

                rowDetailBuilder.append(' ');
            }

            rowDetailBuilder.append(DENOMINATION_LABELS[i]).append('×').append(count);
        }

        return rowDetailBuilder.toString();
    }
}
