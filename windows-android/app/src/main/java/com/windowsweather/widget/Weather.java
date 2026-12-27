package com.windowsweather.widget;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class Weather {
    static final class Place {
        final String label; final double lat, lon;
        Place(String label, double lat, double lon) { this.label=label; this.lat=lat; this.lon=lon; }
        @Override public String toString() { return label; }
    }
    static final class Config {
        final Place place; final double indoor;
        Config(Place place,double indoor) { this.place=place; this.indoor=indoor; }
        String key() { return place.label+"|"+place.lat+"|"+place.lon+"|"+indoor; }
    }
    static final class Snapshot {
        final double outdoor,rh; final long timestamp; final String zone;
        Snapshot(double outdoor,double rh,long timestamp,String zone) { this.outdoor=outdoor;this.rh=rh;this.timestamp=timestamp;this.zone=zone; }
    }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("weather_widget",Context.MODE_PRIVATE); }
    static Config config(Context c) {
        SharedPreferences p=prefs(c);
        return new Config(new Place(p.getString("city","Toronto, ON"),Double.parseDouble(p.getString("lat","43.6532")),Double.parseDouble(p.getString("lon","-79.3832"))),Double.parseDouble(p.getString("indoor","22")));
    }
    static void save(Context c,Config v) {
        prefs(c).edit().putString("city",v.place.label).putString("lat",Double.toString(v.place.lat)).putString("lon",Double.toString(v.place.lon)).putString("indoor",Double.toString(v.indoor)).apply();
    }
    static JSONObject get(String url) throws Exception {
        HttpURLConnection conn=(HttpURLConnection)new URL(url).openConnection();
        conn.setConnectTimeout(10000);conn.setReadTimeout(10000);conn.setRequestProperty("Accept","application/json");
        try { if(conn.getResponseCode()!=200) throw new IOException("HTTP "+conn.getResponseCode());
            try(InputStream in=conn.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()) {
                byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1) out.write(buf,0,n);
                return new JSONObject(out.toString("UTF-8"));
            }
        } finally { conn.disconnect(); }
    }
    static List<Place> search(String q) throws Exception {
        JSONObject j=get("https://geocoding-api.open-meteo.com/v1/search?count=8&language=en&format=json&name="+URLEncoder.encode(q,"UTF-8"));
        JSONArray a=j.optJSONArray("results");List<Place> out=new ArrayList<>();
        if(a!=null) for(int i=0;i<a.length();i++) {
            JSONObject r=a.getJSONObject(i);LinkedHashSet<String> names=new LinkedHashSet<>();
            for(String k:new String[]{"name","admin1","country"}) {String s=r.optString(k,"");if(!s.isEmpty())names.add(s);}
            StringBuilder label=new StringBuilder();for(String s:names){if(label.length()>0)label.append(", ");label.append(s);}
            out.add(new Place(label.toString(),r.getDouble("latitude"),r.getDouble("longitude")));
        } return out;
    }
    static Snapshot fetch(Config v) throws Exception {
        JSONObject j=get("https://api.open-meteo.com/v1/forecast?latitude="+v.place.lat+"&longitude="+v.place.lon+"&current=temperature_2m,relative_humidity_2m&temperature_unit=celsius&timezone=auto&timeformat=unixtime&forecast_days=1");
        JSONObject cur=j.getJSONObject("current");double t=cur.getDouble("temperature_2m"),r=cur.getDouble("relative_humidity_2m");long ts=cur.getLong("time");
        if(Double.isNaN(t)||Double.isInfinite(t)||Double.isNaN(r)||Double.isInfinite(r)||r<0||r>100||ts<=0)throw new IOException("Invalid weather");
        return new Snapshot(t,r,ts,j.optString("timezone","UTC"));
    }
    static void cache(Context c,Config v,Snapshot s) {
        prefs(c).edit().putString("cache_key",v.key()).putString("cache_t",Double.toString(s.outdoor)).putString("cache_rh",Double.toString(s.rh)).putLong("cache_time",s.timestamp).putString("cache_zone",s.zone).apply();
    }
    static Snapshot cached(Context c,Config v) {
        SharedPreferences p=prefs(c);if(!v.key().equals(p.getString("cache_key","")))return null;
        try{return new Snapshot(Double.parseDouble(p.getString("cache_t","")),Double.parseDouble(p.getString("cache_rh","")),p.getLong("cache_time",0),p.getString("cache_zone","UTC"));}catch(Exception e){return null;}
    }
    static String temp(double t) { return String.format(Locale.CANADA,"%.1f",t).replaceFirst("\\.0$","")+"°C"; }
}
