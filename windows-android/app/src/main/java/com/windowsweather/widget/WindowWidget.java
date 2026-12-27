package com.windowsweather.widget;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import androidx.work.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class WindowWidget extends AppWidgetProvider {
    private static final String REFRESH="com.windowsweather.widget.REFRESH";
    static int[] ids(Context c) { return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,WindowWidget.class)); }
    static void ensureSchedule(Context c) {
        Constraints constraints=new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest periodic=new PeriodicWorkRequest.Builder(RefreshWorker.class,30,TimeUnit.MINUTES).setConstraints(constraints).setInitialDelay(30,TimeUnit.MINUTES).build();
        WorkManager.getInstance(c).enqueueUniquePeriodicWork("window-periodic",ExistingPeriodicWorkPolicy.KEEP,periodic);
    }
    static void refresh(Context c) {
        if(ids(c).length==0)return;
        ensureSchedule(c);
        WorkManager.getInstance(c).enqueueUniqueWork("window-now",ExistingWorkPolicy.REPLACE,new OneTimeWorkRequest.Builder(RefreshWorker.class).build());
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) {
        Weather.Config v=Weather.config(c);render(c,v,Weather.cached(c,v),null);refresh(c);
    }
    @Override public void onEnabled(Context c){ensureSchedule(c);}
    @Override public void onDisabled(Context c){WorkManager w=WorkManager.getInstance(c);w.cancelUniqueWork("window-periodic");w.cancelUniqueWork("window-now");}
    @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(REFRESH.equals(i.getAction()))refresh(c);}
    static void render(Context c,Weather.Config v,Weather.Snapshot s,String error) {
        RemoteViews views=new RemoteViews(c.getPackageName(),R.layout.window_widget);
        PendingIntent settings=PendingIntent.getActivity(c,1,new Intent(c,SettingsActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent refresh=PendingIntent.getBroadcast(c,2,new Intent(c,WindowWidget.class).setAction(REFRESH),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.root,settings);views.setOnClickPendingIntent(R.id.city,settings);views.setOnClickPendingIntent(R.id.refresh,refresh);
        views.setTextViewText(R.id.city,v.place.label+" · Settings");views.setTextViewText(R.id.indoor,"Indoor RH at "+Weather.temp(v.indoor));
        if(s!=null){
            double rh=Humidity.predict(s.outdoor,s.rh,v.indoor);
            views.setTextViewText(R.id.advice,Humidity.advice(s.outdoor,rh,v.indoor));views.setTextColor(R.id.advice,Humidity.color(s.outdoor,rh,v.indoor));
            views.setTextViewText(R.id.out_temp,Weather.temp(s.outdoor));views.setTextViewText(R.id.out_rh,"Outdoor RH: "+Math.round(s.rh)+"%");
            views.setTextViewText(R.id.pred_rh,Math.round(Math.min(100,Math.max(0,rh)))+"%");
            SimpleDateFormat f=new SimpleDateFormat("MMM d, h:mm a",Locale.CANADA);f.setTimeZone(TimeZone.getTimeZone(s.zone));
            boolean old=System.currentTimeMillis()-s.timestamp*1000>90*60*1000L;
            String status=(old||error!=null?"Stale · ":"Weather · ")+f.format(new Date(s.timestamp*1000))+" · Open-Meteo";
            if(error!=null)status="Refresh failed · "+f.format(new Date(s.timestamp*1000));
            views.setTextViewText(R.id.status,status);
        }else{
            views.setTextViewText(R.id.advice,error==null?"Loading weather…":"Weather unavailable");views.setTextViewText(R.id.status,error==null?"Open-Meteo":"Tap ↻ to retry · Open-Meteo");
        }
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c,WindowWidget.class),views);
    }
}
