package duongvip.app.recipecookingapp.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtils {
    private static final String DATE_FORMAT = "dd/MM/yyyy";
    private static final String DATETIME_FORMAT = "dd/MM/yyyy HH:mm";

    public static String formatDate(long timestamp) {
        if (timestamp <= 0) return "";
        return new SimpleDateFormat(DATE_FORMAT, new Locale("vi", "VN"))
            .format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        if (timestamp <= 0) return "";
        return new SimpleDateFormat(DATETIME_FORMAT, new Locale("vi", "VN"))
            .format(new Date(timestamp));
    }

    public static String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DATE_FORMAT, new Locale("vi", "VN")).format(date);
    }
}
