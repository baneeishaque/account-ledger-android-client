package ndk.personal.account_ledger.activities;

import static ndk.utils_android1.ButtonUtils.associateButtonWithIncrementedTimeStampOfFiveMinutes;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.util.Pair;

import java.util.ArrayList;
import java.util.Calendar;

import ndk.personal.account_ledger.constants.ApiMethodParameters;
import ndk.personal.account_ledger.constants.ApiWrapper;
import ndk.personal.account_ledger.constants.ApplicationSpecification;
import ndk.utils_android1.DateUtils1;
import ndk.utils_android14.NetworkUtils14;
import ndk.utils_android19.network_task.RestInsertTaskWrapper;


public class InsertTransactionV2Utils {

    public static final String[] DENOMINATION_PARAM_NAMES = {"notes_500", "notes_200", "notes_100", "notes_50", "notes_20", "notes_10", "notes_5", "notes_2", "notes_1", "coins_20", "coins_10", "coins_5", "coins_2", "coins_1", "coins_0_5"};
    static final int[] DENOMINATION_PAISE_VALUES = {50000, 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 2000, 1000, 500, 200, 100, 50};

    static String validateDenominations(EditText[] denominationCountFields, double amount, boolean mandatory) {

        int totalPaise = 0;
        boolean anyCountEntered = false;

        for (int i = 0; i < DENOMINATION_PARAM_NAMES.length; i++) {

            String countText = denominationCountFields[i].getText().toString().trim();

            if (countText.isEmpty()) {

                continue;
            }

            anyCountEntered = true;

            int count;
            try {

                count = Integer.parseInt(countText);

            } catch (NumberFormatException e) {

                return "Please enter valid denomination counts...";
            }

            if (count < 0) {

                return "Please enter valid denomination counts...";
            }

            totalPaise += count * DENOMINATION_PAISE_VALUES[i];
        }

        if (!anyCountEntered && !mandatory) {

            return null;
        }

        int amountPaise = (int) Math.round(amount * 100);

        if (totalPaise != amountPaise) {

            return "Denomination total does not match amount...";
        }

        return null;
    }

    static Pair[] buildDenominationParams(EditText[] denominationCountFields) {

        ArrayList<Pair> denominationParams = new ArrayList<>();

        for (int i = 0; i < DENOMINATION_PARAM_NAMES.length; i++) {

            String countText = denominationCountFields[i].getText().toString().trim();

            if (!countText.isEmpty()) {

                denominationParams.add(new Pair<>(DENOMINATION_PARAM_NAMES[i], countText));
            }
        }

        return denominationParams.toArray(new Pair[0]);
    }

    static Pair[] mergeParams(Pair[] baseParams, Pair[] denominationParams) {

        Pair[] allParams = new Pair[baseParams.length + denominationParams.length];
        System.arraycopy(baseParams, 0, allParams, 0, baseParams.length);
        System.arraycopy(denominationParams, 0, allParams, baseParams.length, denominationParams.length);
        return allParams;
    }

    static void executeInsertTransactionTaskWithClearingOfEditTextsAndIncrementingOfButtonTextTimeStampForFiveMinutes(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, EditText editTextAmount, Button buttonDate, Calendar calendar, Pair[] denominationParams) {

        NetworkUtils14.FurtherActions furtherActions = () -> associateButtonWithIncrementedTimeStampOfFiveMinutes(buttonDate, calendar);

        RestInsertTaskWrapper.execute(
                context,
                ApiWrapper.insertTransactionV2(),
                currentActivity,
                progressBarView,
                formView,
                ApplicationSpecification.APPLICATION_NAME,
                mergeParams(
                        new Pair[]{
                                new Pair<>("event_date_time", DateUtils1.dateToMysqlDateTimeString(calendar.getTime())),
                                new Pair<>(ApiMethodParameters.API_METHOD_PARAMETER_USER_ID, userId),
                                new Pair<>("particulars", particulars),
                                new Pair<>("amount", amount),
                                new Pair<>("from_account_id", fromAccountId),
                                new Pair<>("to_account_id", toAccountId)
                        },
                        denominationParams),
                editTextParticulars,
                new EditText[]{
                        editTextParticulars,
                        editTextAmount
                },
                furtherActions
        );
    }

    static void executeInsertTransactionTaskWithClearingOfEditTextsAndIncrementingOfButtonTextTimeStampForFiveMinutes(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, EditText editTextAmount, Button buttonDate, Calendar calendar) {

        executeInsertTransactionTaskWithClearingOfEditTextsAndIncrementingOfButtonTextTimeStampForFiveMinutes(
                progressBarView,
                formView,
                context,
                currentActivity,
                userId,
                particulars,
                amount,
                fromAccountId,
                toAccountId,
                editTextParticulars,
                editTextAmount,
                buttonDate,
                calendar,
                new Pair[0]);
    }

    static void executeInsertTransactionTaskWithFurtherActionsAndClearingOfEditTexts(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, EditText editTextAmount, Calendar calendar, NetworkUtils14.FurtherActions furtherActions, Pair[] denominationParams) {

        RestInsertTaskWrapper.execute(
                context,
                ApiWrapper.insertTransactionV2(),
                currentActivity,
                progressBarView,
                formView,
                ApplicationSpecification.APPLICATION_NAME,
                mergeParams(
                        new Pair[]{
                                new Pair<>("event_date_time", DateUtils1.dateToMysqlDateTimeString(calendar.getTime())),
                                new Pair<>(ApiMethodParameters.API_METHOD_PARAMETER_USER_ID, userId),
                                new Pair<>("particulars", particulars),
                                new Pair<>("amount", amount),
                                new Pair<>("from_account_id", fromAccountId),
                                new Pair<>("to_account_id", toAccountId)
                        },
                        denominationParams),
                editTextParticulars,
                new EditText[]{
                        editTextParticulars,
                        editTextAmount
                },
                furtherActions
        );
    }

    static void executeInsertTransactionTaskWithFurtherActionsAndClearingOfEditTexts(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, EditText editTextAmount, Calendar calendar, NetworkUtils14.FurtherActions furtherActions) {

        executeInsertTransactionTaskWithFurtherActionsAndClearingOfEditTexts(
                progressBarView,
                formView,
                context,
                currentActivity,
                userId,
                particulars,
                amount,
                fromAccountId,
                toAccountId,
                editTextParticulars,
                editTextAmount,
                calendar,
                furtherActions,
                new Pair[0]);
    }

    static void executeInsertTransactionTaskWithFurtherActions(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, Calendar calendar, NetworkUtils14.FurtherActions furtherActions, Pair[] denominationParams) {

        RestInsertTaskWrapper.execute(
                context,
                ApiWrapper.insertTransactionV2(),
                currentActivity,
                progressBarView,
                formView,
                ApplicationSpecification.APPLICATION_NAME,
                mergeParams(
                        new Pair[]{
                                new Pair<>("event_date_time", DateUtils1.dateToMysqlDateTimeString(calendar.getTime())),
                                new Pair<>(ApiMethodParameters.API_METHOD_PARAMETER_USER_ID, userId),
                                new Pair<>("particulars", particulars),
                                new Pair<>("amount", amount),
                                new Pair<>("from_account_id", fromAccountId),
                                new Pair<>("to_account_id", toAccountId)
                        },
                        denominationParams),
                editTextParticulars,
                furtherActions
        );
    }

    static void executeInsertTransactionTaskWithFurtherActions(View progressBarView, View formView, Context context, AppCompatActivity currentActivity, String userId, String particulars, Double amount, int fromAccountId, int toAccountId, EditText editTextParticulars, Calendar calendar, NetworkUtils14.FurtherActions furtherActions) {

        executeInsertTransactionTaskWithFurtherActions(
                progressBarView,
                formView,
                context,
                currentActivity,
                userId,
                particulars,
                amount,
                fromAccountId,
                toAccountId,
                editTextParticulars,
                calendar,
                furtherActions,
                new Pair[0]);
    }
}
