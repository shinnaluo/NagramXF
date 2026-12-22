package org.telegram.ui;

import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import android.util.Log;

import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;

import java.util.Comparator;

/** Launch JUnit on the platform instrumentation thread without changing the minified app's runtime. */
public final class CanaryInstrumentation extends Instrumentation {
    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        if (arguments == null || !"true".equals(arguments.getString("freshAvd"))) {
            finish(Activity.RESULT_CANCELED, status("Fresh test AVD required"));
            return;
        }
        start();
    }

    private static Bundle status(String text) {
        Bundle result = new Bundle();
        result.putString(REPORT_KEY_STREAMRESULT, text);
        return result;
    }

    private static int priority(Description test) {
        if ("videoSeparatorsStayDarkWhileOrdinaryMenusFollowTheme".equals(test.getMethodName())) return 0;
        if ("saveOpensQualityChooserForAutoAndEveryMatchedPreset".equals(test.getMethodName())) return 1;
        return 2;
    }

    @Override
    public void onStart() {
        try {
            waitForIdleSync();
            CanaryRegressionTest.instrumentation = this;
            JUnitCore core = new JUnitCore();
            core.addListener(new RunListener() {
                @Override public void testStarted(Description test) {
                    sendStatus(1, status("START " + test.getMethodName()));
                }
                @Override public void testFailure(Failure failure) {
                    sendStatus(-2, status("FAIL " + failure.getDescription() + "\n" + failure.getTrace()));
                }
                @Override public void testFinished(Description test) {
                    sendStatus(0, status("END " + test.getMethodName()));
                }
            });
            Result result = core.run(Request.aClass(CanaryRegressionTest.class)
                    .sortWith(Comparator.comparingInt(CanaryInstrumentation::priority)));
            boolean ok = result.wasSuccessful() && result.getIgnoreCount() == 0 && result.getAssumptionFailureCount() == 0;
            String summary = ok ? "OK (" + result.getRunCount() + " tests)" : "FAILED: run=" + result.getRunCount()
                    + " failed=" + result.getFailureCount() + " ignored=" + result.getIgnoreCount()
                    + " assumptions=" + result.getAssumptionFailureCount();
            finish(ok ? Activity.RESULT_OK : Activity.RESULT_CANCELED, status(summary));
        } catch (Throwable error) {
            finish(Activity.RESULT_CANCELED, status("Runner error: " + Log.getStackTraceString(error)));
        }
    }
}
