package ndk.personal.account_ledger.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Menu;
import android.view.MenuItem;

import androidx.core.util.Pair;

import ndk.personal.account_ledger.constants.ApiMethodParameters;
import ndk.personal.account_ledger.constants.ApiWrapper;
import ndk.personal.account_ledger.constants.ApplicationSpecification;
import ndk.personal.account_ledger.constants.SharedPreferenceKeys;
import ndk.utils_android1.DateUtils1;
import ndk.utils_android14.RestGetTask;
import ndk.utils_android19.ActivityUtils19;
import ndk.utils_android19.PassBookBundle;
import ndk.utils_android19.models.PairOfStringsModel;
import ndk.utils_android16.widgets.pass_book.RowDetailProvider;
import ndk.personal.account_ledger.utils.DenominationRowDetailProvider;

public class ClickablePassBookBundle extends PassBookBundle {

    private static final int MENU_ITEM_CURRENT_DENOMINATIONS = 1001;

    private int writeExternalStoragePermissionRequestCode = 0;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        boolean result = super.onCreateOptionsMenu(menu);

        if ("CASH".equals(getIntent().getStringExtra("current_account_type"))) {

            menu.add(Menu.NONE, MENU_ITEM_CURRENT_DENOMINATIONS, Menu.NONE, "Current Denominations")
                    .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }

        return result;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == MENU_ITEM_CURRENT_DENOMINATIONS) {

            String userId = configureUserId();

            if (userId == null || userId.isEmpty()) {

                SharedPreferences sharedPreferences = getSharedPreferences(ApplicationSpecification.APPLICATION_NAME, Context.MODE_PRIVATE);
                userId = sharedPreferences.getString(SharedPreferenceKeys.SHARED_PREFERENCES_KEY_USER_ID, "0");
            }

            String url = RestGetTask.prepareGetUrl(
                    ApiWrapper.selectAccountDenominations(),
                    new Pair[]{
                            new Pair<>(ApiMethodParameters.API_METHOD_PARAMETER_USER_ID, userId),
                            new Pair<>(ApiMethodParameters.API_METHOD_PARAMETER_ACCOUNT_ID, configureCurrentAccountId())
                    }
            );

            ActivityUtils19.startActivityForClassWithStringExtras(
                    currentActivityContext,
                    AccountDenominationActivity.class,
                    new Pair[]{
                            new Pair<>("URL", url),
                            new Pair<>("account_full_name", getIntent().getStringExtra("account_full_name"))
                    }
            );

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected String configureApiMethodParameterNameForUserId() {
        return ApiMethodParameters.API_METHOD_PARAMETER_USER_ID;
    }

    @Override
    public void configure_ROW_LONG_CLICK_ACTIONS(ndk.utils_android16.models.sortable_tableView.pass_book.PassBookEntryV2 clickedData) {

        ActivityUtils19.startActivityWithStringExtrasAndFinish(currentActivityContext, Edit_Transaction_v2.class, new PairOfStringsModel[]{new PairOfStringsModel("FROM_ACCOUNT_FULL_NAME", clickedData.getFromAccountFullName().replace(":", " : ")), new PairOfStringsModel("FROM_ACCOUNT_ID", String.valueOf(clickedData.getFromAccountId())), new PairOfStringsModel("TO_ACCOUNT_FULL_NAME", clickedData.getToAccountFullName().replace(":", " : ")), new PairOfStringsModel("TO_ACCOUNT_ID", String.valueOf(clickedData.getToAccountId())), new PairOfStringsModel("TRANSACTION_ID", String.valueOf(clickedData.getId())), new PairOfStringsModel("EVENT_DATE_TIME", DateUtils1.normalDateTimeInWordsFormat.format(clickedData.getInsertionDate())), new PairOfStringsModel("EVENT_PURPOSE", clickedData.getParticulars()), new PairOfStringsModel("EVENT_AMOUNT", String.valueOf(clickedData.getCreditAmount() == 0 ? clickedData.getDebitAmount() : clickedData.getCreditAmount()))});
    }

    @Override
    protected RowDetailProvider configureRowDetailProvider() {

        return new DenominationRowDetailProvider();
    }

    @Override
    public String configureCurrentAccountLongName() {

        return "";
    }

    @Override
    public String configureCurrentAccountShortName() {

        return "";
    }

    @Override
    public int configureWriteExternalStoragePermissionRequestCode() {

        return writeExternalStoragePermissionRequestCode;
    }

    @Override
    public String configurePermissionRequiredMessage() {

        return "Storage Permission is required to store ledger file...";
    }
}
