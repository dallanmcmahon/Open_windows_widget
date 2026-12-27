package com.windowsweather.widget;

import android.app.*;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.*;
import java.util.List;
import java.util.concurrent.*;

public class SettingsActivity extends Activity {
    private Weather.Place selected;
    private TextView location,status;
    private EditText indoor,query;
    private Button search;
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void add(LinearLayout parent,android.view.View v,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(margin);parent.addView(v,p);}
    private TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.rgb(32,68,53));return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        Weather.Config v=Weather.config(this);selected=v.place;
        ScrollView scroll=new ScrollView(this);LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(24),dp(32),dp(24),dp(32));scroll.addView(form);setContentView(scroll);
        TextView title=text("Should I open the windows?",26);title.setTypeface(null,1);add(form,title,0);
        add(form,text("Widget settings",18),20);location=text("Location: "+selected.label,16);add(form,location,12);
        query=new EditText(this);query.setSingleLine(true);query.setHint("Search for a city");add(form,query,8);
        search=new Button(this);search.setText("Find city");add(form,search,4);status=text("",13);add(form,status,2);search.setOnClickListener(view->findCity());
        add(form,text("Indoor temperature (°C)",16),20);indoor=new EditText(this);indoor.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);indoor.setSingleLine(true);indoor.setText(Double.toString(v.indoor));add(form,indoor,4);
        Button save=new Button(this);save.setText("Save and refresh widget");add(form,save,16);save.setOnClickListener(view->save());
        Button website=new Button(this);website.setText("Open website / 24-hour forecast");add(form,website,8);website.setOnClickListener(view->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://dallanmcmahon.github.io/should-i-open-the-windows/"))));
        add(form,text("To add the widget, touch and hold a blank area of your Android home screen, choose Widgets, and find Should I open the windows? Tap the widget to change settings or ↻ to refresh.",14),20);
        add(form,text("Ideal humidity: 40–55%. Assumes indoor temperature stays constant. Weather and city search by Open-Meteo. City and temperature are stored on this device only. No location permission or account is required.",13),16);
    }
    private void findCity(){String q=query.getText().toString().trim();if(q.length()<2){query.setError("Enter a city name");return;}search.setEnabled(false);status.setText("Searching…");
        executor.execute(()->{try{List<Weather.Place> places=Weather.search(q);runOnUiThread(()->{if(isFinishing()||isDestroyed())return;search.setEnabled(true);status.setText(places.isEmpty()?"No matching cities.":"");if(places.isEmpty())return;
            String[] labels=new String[places.size()];for(int i=0;i<labels.length;i++)labels[i]=places.get(i).label;
            new AlertDialog.Builder(this).setTitle("Choose a city").setItems(labels,(d,i)->{selected=places.get(i);location.setText("Location: "+selected.label);}).setNegativeButton("Cancel",null).show();});}catch(Exception e){runOnUiThread(()->{if(!isDestroyed()){search.setEnabled(true);status.setText("City search failed. Try again.");}});}});
    }
    private void save(){double t;try{t=Double.parseDouble(indoor.getText().toString().trim());if(Double.isNaN(t)||Double.isInfinite(t)||t<5||t>40)throw new NumberFormatException();}catch(Exception e){indoor.setError("Enter a temperature from 5 to 40°C");return;}
        Weather.Config v=new Weather.Config(selected,t);Weather.save(this,v);WindowWidget.render(this,v,Weather.cached(this,v),null);WindowWidget.refresh(this);Toast.makeText(this,"Settings saved",Toast.LENGTH_SHORT).show();finish();}
    @Override protected void onDestroy(){executor.shutdownNow();super.onDestroy();}
}
