package com.windowsweather.widget;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class RefreshWorker extends Worker {
    public RefreshWorker(@NonNull Context c,@NonNull WorkerParameters p){super(c,p);}
    @NonNull @Override public Result doWork(){
        Context c=getApplicationContext();if(WindowWidget.ids(c).length==0)return Result.success();
        Weather.Config v=Weather.config(c);
        try{
            Weather.Snapshot s=Weather.fetch(v);
            if(!isStopped()&&v.key().equals(Weather.config(c).key())){Weather.cache(c,v,s);WindowWidget.render(c,v,s,null);}
            return Result.success();
        }catch(Exception e){
            if(!isStopped()&&v.key().equals(Weather.config(c).key()))WindowWidget.render(c,v,Weather.cached(c,v),"Refresh failed");
            return Result.success();
        }
    }
}
