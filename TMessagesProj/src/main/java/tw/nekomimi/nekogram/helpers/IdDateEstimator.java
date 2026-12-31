package tw.nekomimi.nekogram.helpers;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Rough estimate of a Telegram account creation date, derived from the numeric user id.
 * The anchor pairs are hand collected id/date samples; values in between are linearly
 * interpolated, so the result is a month level guess, never an exact registration date.
 */
public class IdDateEstimator {

    private static final long[] IDS = {2768409L, 7679610L, 11538514L, 15835244L, 23646077L, 38015510L, 44634663L, 46145305L, 54845238L, 63263518L, 101260938L, 101323197L, 103151531L, 103258382L, 109393468L, 111220210L, 112594714L, 116812045L, 122600695L, 124872445L, 125828524L, 130029930L, 133909606L, 143445125L, 148670295L, 152079341L, 157242073L, 171295414L, 181783990L, 222021233L, 225034354L, 278941742L, 285253072L, 294851037L, 297621225L, 328594461L, 337808429L, 341546272L, 352940995L, 369669043L, 400169472L, 805158066L, 1974255900L, 5795034000L, 6227468000L, 7583599300L, 7947063900L, 8235679900L};
    private static final long[] TIMES = {1383264000000L, 1388448000000L, 1391212000000L, 1392940000000L, 1393459000000L, 1393632000000L, 1399334000000L, 1400198000000L, 1411257000000L, 1414454000000L, 1425600000000L, 1426204000000L, 1433376000000L, 1432771000000L, 1439078000000L, 1429574000000L, 1439683000000L, 1437696000000L, 1437782000000L, 1439856000000L, 1444003000000L, 1441324000000L, 1444176000000L, 1448928000000L, 1452211000000L, 1453420000000L, 1446768000000L, 1457481000000L, 1460246000000L, 1465344000000L, 1466208000000L, 1473465000000L, 1476835000000L, 1479600000000L, 1481846000000L, 1482969000000L, 1487707000000L, 1487782000000L, 1487894000000L, 1490918000000L, 1501459000000L, 1563208000000L, 1634000000000L, 1662076800000L, 1679270400000L, 1739664000000L, 1754092800000L, 1758758400000L};

    public static long estimateMillis(long userId) {
        if (userId <= 0 || userId < IDS[0]) {
            return -1;
        }
        int lo = 0, hi = IDS.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (IDS[mid] <= userId) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        if (lo == IDS.length - 1) {
            return TIMES[lo];
        }
        final long idSpan = IDS[lo + 1] - IDS[lo];
        final long timeSpan = TIMES[lo + 1] - TIMES[lo];
        if (idSpan <= 0) {
            return TIMES[lo];
        }
        return TIMES[lo] + timeSpan * (userId - IDS[lo]) / idSpan;
    }

    public static String formatMonth(long millis) {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date(millis));
    }

    public static int ageYears(long millis) {
        long years = (System.currentTimeMillis() - millis) / (365L * 24L * 60L * 60L * 1000L);
        return (int) Math.max(0, years);
    }
}
