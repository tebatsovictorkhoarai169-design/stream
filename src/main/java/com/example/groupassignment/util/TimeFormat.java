package com.example.groupassignment.util;

public final class TimeFormat
{
    private TimeFormat() {}

    // 125.4 -> "2:05" ; 3725 -> "1:02:05".
    public static String clock(double seconds)
    {
        if (Double.isNaN(seconds) || seconds < 0) {seconds = 0;}

        int total = (int) seconds;
        int h = total / 3600;
        int m = (total % 3600) / 60;
        int s = total % 60;

        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s); //if YES print h:m:s if NO print m:s
    }

    /** 152 -> "2h 32m". */
    public static String runtime(int minutes)
    {
        if (minutes < 60) {return minutes + "m";}

        return minutes % 60 == 0 ? (minutes / 60) + "h" : (minutes / 60) + "h " + (minutes % 60) + "m";
    }
}
