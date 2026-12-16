package com.khan.flashsender;
import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class MainActivity extends Activity {
LinearLayout root;
Handler handler=new Handler();
int percent=0;
int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
GradientDrawable circle(int c){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(c);return g;}
GradientDrawable box(int c){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.RECTANGLE);g.setColor(c);g.setCornerRadius(dp(14));return g;}
TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);return t;}
protected void onCreate(Bundle b){super.onCreate(b);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.WHITE);setContentView(root);showHome();}
void showHome(){
root.removeAllViews();root.setPadding(dp(20),dp(28),dp(20),dp(16));
LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);
head.addView(logo,new LinearLayout.LayoutParams(dp(56),dp(56)));
LinearLayout tt=new LinearLayout(this);tt.setOrientation(LinearLayout.VERTICAL);tt.setPadding(dp(12),0,0,0);
tt.addView(text("Flash Sender",26,Color.BLACK,true));
tt.addView(text("Send Files Instantly",14,Color.GRAY,false));
head.addView(tt);root.addView(head);
EditText search=new EditText(this);search.setHint("Search apps");search.setSingleLine(true);
search.setPadding(dp(16),dp(12),dp(16),dp(12));search.setBackground(box(Color.rgb(243,244,246)));
LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(0,dp(20),0,dp(12));
root.addView(search,sp);
List<String> apps=new ArrayList<>();
for(ApplicationInfo a:getPackageManager().getInstalledApplications(0)){
if(getPackageManager().getLaunchIntentForPackage(a.packageName)!=null)
apps.add(getPackageManager().getApplicationLabel(a).toString());}
Collections.sort(apps);
ListView list=new ListView(this);
ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_list_item_multiple_choice,apps);
list.setAdapter(ad);list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
root.addView(list,new LinearLayout.LayoutParams(-1,0,1f));
search.addTextChangedListener(new TextWatcher(){
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){ad.getFilter().filter(s);}
public void afterTextChanged(Editable s){}});
Button bolt=new Button(this);bolt.setText("⚡");bolt.setTextSize(34);bolt.setTextColor(Color.WHITE);
bolt.setBackground(circle(Color.rgb(37,99,235)));
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(84),dp(84));
bp.gravity=Gravity.CENTER_HORIZONTAL;bp.setMargins(0,dp(10),0,dp(4));
root.addView(bolt,bp);
TextView label=text("Lightning Connect",16,Color.BLACK,true);label.setGravity(Gravity.CENTER);root.addView(label);
bolt.setOnClickListener(v->showConnect());}
Button big(String s,int c){Button b=new Button(this);b.setText(s);b.setTextSize(17);b.setTextColor(Color.WHITE);b.setBackground(circle(c));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(190),dp(190));p.gravity=Gravity.CENTER_HORIZONTAL;p.setMargins(0,dp(18),0,dp(18));b.setLayoutParams(p);return b;}
void showConnect(){
root.removeAllViews();root.setPadding(dp(20),dp(28),dp(20),dp(16));
TextView t=text("⚡ Lightning Connect",24,Color.BLACK,true);t.setGravity(Gravity.CENTER);root.addView(t);
Button create=big("Create\nLightning",Color.rgb(37,99,235));
Button join=big("Join\nLightning",Color.rgb(220,38,38));
root.addView(create);root.addView(join);
create.setOnClickListener(v->showConnected("Sending to Ahmed's Phone"));
join.setOnClickListener(v->showConnected("Receiving from Ahmed's Phone"));}
void showConnected(String who){
root.removeAllViews();root.setPadding(dp(20),dp(28),dp(20),dp(16));
TextView t=text("Flash Sender",26,Color.BLACK,true);t.setGravity(Gravity.CENTER);root.addView(t);
TextView status=text(who,17,Color.DKGRAY,false);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(30),0,dp(10));root.addView(status);
ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);
root.addView(bar,new LinearLayout.LayoutParams(-1,dp(14)));
TextView pct=text("0%",30,Color.rgb(37,99,235),true);pct.setGravity(Gravity.CENTER);pct.setPadding(0,dp(12),0,0);root.addView(pct);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
Button bolt=new Button(this);bolt.setText("⚡");bolt.setTextSize(34);bolt.setTextColor(Color.WHITE);
GradientDrawable ring=circle(Color.rgb(37,99,235));ring.setStroke(dp(5),Color.rgb(250,204,21));bolt.setBackground(ring);
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(96),dp(96));bp.gravity=Gravity.CENTER_HORIZONTAL;root.addView(bolt,bp);
RotateAnimation spin=new RotateAnimation(0,360,Animation.RELATIVE_TO_SELF,0.5f,Animation.RELATIVE_TO_SELF,0.5f);
spin.setDuration(1200);spin.setRepeatCount(Animation.INFINITE);spin.setInterpolator(new LinearInterpolator());
bolt.startAnimation(spin);
bolt.setOnClickListener(v->status.setText(who+"  •  "+percent+"%"));
percent=0;
handler.post(new Runnable(){public void run(){
if(percent<100){percent++;bar.setProgress(percent);pct.setText(percent+"%");handler.postDelayed(this,60);}
else{bolt.clearAnimation();status.setText("Done ✓  "+who);}}});}
public void onBackPressed(){showHome();}
}
