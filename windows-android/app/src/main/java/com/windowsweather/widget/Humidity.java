package com.windowsweather.widget;

public final class Humidity {
    private Humidity() {}
    public static double saturation(double t) { return 6.1094 * Math.exp(17.625 * t / (243.04 + t)); }
    public static double predict(double outdoor, double rh, double indoor) { return rh * saturation(outdoor) / saturation(indoor); }
    public static String advice(double outdoor, double rh, double indoor) {
        if (rh > 55) return "Keep windows closed";
        if (rh < 40) return "It may get too dry";
        if (outdoor > indoor) return "Humidity fine, but warm";
        if (outdoor < 10) return "Humidity fine, but chilly";
        if (outdoor <= 20) return "Definitely open!";
        return "Good time to open";
    }
    public static int color(double outdoor, double rh, double indoor) {
        if (rh > 55) return 0xff9b3b34;
        if (rh < 40 || outdoor > indoor) return 0xff8b5b15;
        if (outdoor < 10) return 0xff2c628a;
        return 0xff176c4a;
    }
}
