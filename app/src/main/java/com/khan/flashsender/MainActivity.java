package com.khan.flashsender;
import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
public class MainActivity extends Activity {
LinearLayout root;Handler handler=new Handler();int percent=0;
List<Item> all=new ArrayList<>(),shown=new ArrayList<>();
HashSet<String> sel=new HashSet<>();BaseAdapter adapter;TextView selText;
static class Item{String name,pkg;long size;Drawable icon;}
int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
GradientDrawable circle(int c,int stroke,int sw){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(c);if(sw>0)g.setStroke(dp(sw),stroke);return g;}
GradientDrawable box(int c,int r){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.RECTANGLE);g.setColor(c);g.setCornerRadius(dp(r));return g;}
GradientDrawable grad(int a,int b,int r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{a,b});g.setCornerRadius(dp(r));return g;}
TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);return t;}
String mb(long s){return String.format(Locale.US,"%.1f MB",s/1048576.0);}
protected void onCreate(Bundle b){super.onCreate(b);
for(ApplicationInfo a:getPackageManager().getInstalledApplications(0)){
if(getPackageManager().getLaunchIntentForPackage(a.packageName)!=null){
Item i=new Item();i.name=getPackageManager().getApplicationLabel(a).toString();i.pkg=a.packageName;
i.icon=getPackageManager().getApplicationIcon(a);i.size=new File(a.sourceDir).length();all.add(i);}}
Collections.sort(all,(x,y)->x.name.compareToIgnoreCase(y.name));shown.addAll(all);
root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.WHITE);setContentView(root);showHome();}
void updateSel(){long s=0;for(Item i:all)if(sel.contains(i.pkg))s+=i.size;
if(selText!=null)selText.setText(shown.size()+"   ");if(selText!=null&&sel.size()>0)selText.setText(sel.size()+" selected  "+mb(s)+"   ");}
void showHome(){root.removeAllViews();root.setPadding(dp(18),dp(22),dp(18),dp(8));
LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);
head.addView(logo,new LinearLayout.LayoutParams(dp(54),dp(54)));
LinearLayout tt=new LinearLayout(this);tt.setOrientation(LinearLayout.VERTICAL);tt.setPadding(dp(12),0,0,0);
tt.addView(text("Flash Sender",25,Color.BLACK,true));
tt.addView(text("Send Files Instantly",13,Color.GRAY,false));
head.addView(tt,new LinearLayout.LayoutParams(0,-2,1f));
head.addView(text("⋮",24,Color.DKGRAY,true));root.addView(head);
EditText search=new EditText(this);search.setHint("🔍  Search apps...");search.setSingleLine(true);search.setTextSize(14);
search.setPadding(dp(16),dp(12),dp(16),dp(12));search.setBackground(box(Color.rgb(243,244,246),14));
LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(0,dp(16),0,dp(10));root.addView(search,sp);
LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
row.addView(text("Apps",16,Color.BLACK,true),new LinearLayout.LayoutParams(0,-2,1f));
selText=text("",12,Color.GRAY,false);row.addView(selText);
TextView allBtn=text("Select All",13,Color.rgb(37,99,235),true);row.addView(allBtn);root.addView(row);
allBtn.setOnClickListener(v->{if(sel.size()==shown.size())sel.clear();else for(Item i:shown)sel.add(i.pkg);adapter.notifyDataSetChanged();updateSel();});
ListView list=new ListView(this);list.setDivider(null);list.setDividerHeight(0);
adapter=new BaseAdapter(){
public int getCount(){return shown.size();}
public Object getItem(int p){return shown.get(p);}
public long getItemId(int p){return p;}
public View getView(int p,View v,ViewGroup parent){Item i=shown.get(p);
LinearLayout r=new LinearLayout(MainActivity.this);r.setGravity(Gravity.CENTER_VERTICAL);
r.setPadding(dp(2),dp(8),dp(2),dp(8));
ImageView iv=new ImageView(MainActivity.this);iv.setImageDrawable(i.icon);
r.addView(iv,new LinearLayout.LayoutParams(dp(42),dp(42)));
TextView nm=text(i.name,15,Color.BLACK,false);nm.setPadding(dp(12),0,0,0);
r.addView(nm,new LinearLayout.LayoutParams(0,-2,1f));
r.addView(text(mb(i.size),12,Color.GRAY,false));
CheckBox cb=new CheckBox(MainActivity.this);cb.setChecked(sel.contains(i.pkg));cb.setFocusable(false);cb.setClickable(false);
r.addView(cb);return r;}};
list.setAdapter(adapter);
list.setOnItemClickListener((p,v,pos,id)->{Item i=shown.get(pos);
if(sel.contains(i.pkg))sel.remove(i.pkg);else sel.add(i.pkg);adapter.notifyDataSetChanged();updateSel();});
root.addView(list,new LinearLayout.LayoutParams(-1,0,1f));updateSel();
search.addTextChangedListener(new TextWatcher(){
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){shown.clear();
for(Item i:all)if(i.name.toLowerCase().contains(s.toString().toLowerCase()))shown.add(i);
adapter.notifyDataSetChanged();updateSel();}
public void afterTextChanged(Editable s){}});
Button bolt=new Button(this);bolt.setText("⚡");bolt.setTextSize(34);bolt.setTextColor(Color.WHITE);
bolt.setBackground(circle(Color.rgb(30,27,120),Color.rgb(139,92,246),6));
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(82),dp(82));bp.gravity=Gravity.CENTER_HORIZONTAL;bp.setMargins(0,dp(4),0,dp(2));
root.addView(bolt,bp);
TextView label=text("Lightning Connect",15,Color.BLACK,true);label.setGravity(Gravity.CENTER);root.addView(label);
TextView sub=text("Tap to connect & send",11,Color.GRAY,false);sub.setGravity(Gravity.CENTER);root.addView(sub);
bolt.setOnClickListener(v->showConnect());
LinearLayout nav=new LinearLayout(this);nav.setPadding(0,dp(10),0,0);
String[] names={"🏠\nHome","📁\nFiles","⇅\nTransfer","⚙\nSettings"};
for(String n:names){TextView t=text(n,11,n.contains("Home")?Color.rgb(37,99,235):Color.GRAY,false);t.setGravity(Gravity.CENTER);
t.setOnClickListener(v->{if(!n.contains("Home"))simple(n.substring(2),n.contains("Settings")?"Flash Sender\nSend Files Instantly":"No transfers yet.");});
nav.addView(t,new LinearLayout.LayoutParams(0,-2,1f));}
root.addView(nav);}
void simple(String title,String body){root.removeAllViews();root.setPadding(dp(20),dp(28),dp(20),dp(16));
root.addView(text("←  "+title,24,Color.BLACK,true));
TextView b=text(body,16,Color.GRAY,false);b.setPadding(0,dp(22),0,dp(22));root.addView(b);
Button back=new Button(this);back.setText("Back");back.setOnClickListener(v->showHome());root.addView(back);}
Button big(String s,int c){Button b=new Button(this);b.setText(s);b.setTextSize(36);b.setTextColor(Color.WHITE);
b.setBackground(circle(c,Color.WHITE,3));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(138),dp(138));p.gravity=Gravity.CENTER_HORIZONTAL;p.setMargins(0,dp(14),0,dp(8));b.setLayoutParams(p);return b;}
void showConnect(){root.removeAllViews();root.setPadding(dp(20),dp(22),dp(20),dp(16));
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
TextView back=text("←",22,Color.BLACK,true);back.setOnClickListener(v->showHome());top.addView(back);
TextView t=text("Lightning Connect",18,Color.BLACK,true);t.setGravity(Gravity.CENTER);
top.addView(t,new LinearLayout.LayoutParams(0,-2,1f));top.addView(text("ⓘ",18,Color.GRAY,false));root.addView(top);
Button glow=new Button(this);glow.setText("⚡");glow.setTextSize(30);glow.setTextColor(Color.rgb(59,130,246));
glow.setBackground(circle(Color.rgb(219,234,254),Color.rgb(147,197,253),2));
LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(76),dp(76));gp.gravity=Gravity.CENTER_HORIZONTAL;gp.setMargins(0,dp(22),0,dp(8));
root.addView(glow,gp);
TextView sub=text("Connect two devices at lightning speed",12,Color.GRAY,false);sub.setGravity(Gravity.CENTER);root.addView(sub);
Button create=big("⚡＋",Color.rgb(37,99,235));root.addView(create);
TextView c=text("Create Lightning",17,Color.BLACK,true);c.setGravity(Gravity.CENTER);root.addView(c);
TextView c2=text("Start a new connection",12,Color.GRAY,false);c2.setGravity(Gravity.CENTER);root.addView(c2);
Button join=big("👤＋",Color.rgb(239,68,68));root.addView(join);
TextView j=text("Join Lightning",17,Color.BLACK,true);j.setGravity(Gravity.CENTER);root.addView(j);
TextView j2=text("Join an existing connection",12,Color.GRAY,false);j2.setGravity(Gravity.CENTER);root.addView(j2);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
TextView note=text("🛡  No internet needed  •  Direct Wi-Fi   📶",12,Color.rgb(37,99,235),false);
note.setGravity(Gravity.CENTER);note.setPadding(dp(14),dp(12),dp(14),dp(12));
note.setBackground(box(Color.rgb(239,246,255),20));root.addView(note);
create.setOnClickListener(v->showTransfer(true));
join.setOnClickListener(v->showTransfer(false));}
LinearLayout stat(String a,String b){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setGravity(Gravity.CENTER);
TextView x=text(a,15,Color.BLACK,true);x.setGravity(Gravity.CENTER);l.addView(x);
TextView y=text(b,11,Color.GRAY,false);y.setGravity(Gravity.CENTER);l.addView(y);return l;}
void showTransfer(boolean sending){root.removeAllViews();root.setPadding(dp(18),dp(22),dp(18),dp(14));
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
TextView back=text("←",22,Color.BLACK,true);back.setOnClickListener(v->showHome());top.addView(back);
TextView t=text(sending?"Sending":"Receiving",18,Color.BLACK,true);t.setGravity(Gravity.CENTER);
top.addView(t,new LinearLayout.LayoutParams(0,-2,1f));top.addView(text("⋮",20,Color.DKGRAY,true));root.addView(top);
String first="My Trip Video.mp4";long total=0;int count=sel.size();
for(Item i:all)if(sel.contains(i.pkg)){total+=i.size;if(first.startsWith("My Trip"))first=i.name;}
if(count==0){count=5;total=257949696;}
LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.CENTER_VERTICAL);
card.setBackground(grad(Color.rgb(30,58,138),Color.rgb(76,29,149),18));card.setPadding(dp(16),dp(14),dp(16),dp(14));
LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,dp(16),0,dp(14));card.setLayoutParams(cp);
TextView av=text("👤",22,Color.WHITE,false);av.setGravity(Gravity.CENTER);
av.setBackground(circle(Color.rgb(59,130,246),Color.WHITE,2));
card.addView(av,new LinearLayout.LayoutParams(dp(48),dp(48)));
LinearLayout cc=new LinearLayout(this);cc.setOrientation(LinearLayout.VERTICAL);cc.setPadding(dp(12),0,0,0);
cc.addView(text(sending?"Sending to":"Receiving from",11,Color.rgb(191,219,254),false));
cc.addView(text("Ali's Galaxy S24",17,Color.WHITE,true));
cc.addView(text("● Connected  •  32 MB/s",11,Color.rgb(134,239,172),false));
card.addView(cc,new LinearLayout.LayoutParams(0,-2,1f));card.addView(text("📱⇄📱",18,Color.WHITE,false));
root.addView(card);
LinearLayout file=new LinearLayout(this);file.setOrientation(LinearLayout.VERTICAL);
file.setBackground(box(Color.rgb(249,250,251),16));file.setPadding(dp(16),dp(14),dp(16),dp(14));
LinearLayout fr=new LinearLayout(this);fr.setGravity(Gravity.CENTER_VERTICAL);
TextView thumb=text("▶",18,Color.WHITE,true);thumb.setGravity(Gravity.CENTER);
thumb.setBackground(grad(Color.rgb(59,130,246),Color.rgb(168,85,247),10));
fr.addView(thumb,new LinearLayout.LayoutParams(dp(52),dp(40)));
LinearLayout fc=new LinearLayout(this);fc.setOrientation(LinearLayout.VERTICAL);fc.setPadding(dp(12),0,0,0);
fc.addView(text(first,15,Color.BLACK,true));
TextView done=text("0 MB of "+mb(total),11,Color.GRAY,false);fc.addView(done);
fr.addView(fc,new LinearLayout.LayoutParams(0,-2,1f));
TextView pct=text("0%",20,Color.rgb(37,99,235),true);fr.addView(pct);file.addView(fr);
ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);
LinearLayout.LayoutParams barP=new LinearLayout.LayoutParams(-1,dp(10));barP.setMargins(0,dp(14),0,dp(4));file.addView(bar,barP);
root.addView(file);
LinearLayout stats=new LinearLayout(this);stats.setPadding(0,dp(16),0,dp(6));
LinearLayout s1=stat("32 MB/s","Speed"),s2=stat("00:03","Time Left"),s3=stat("1 of "+count,"Files");
stats.addView(s1,new LinearLayout.LayoutParams(0,-2,1f));
stats.addView(s2,new LinearLayout.LayoutParams(0,-2,1f));
stats.addView(s3,new LinearLayout.LayoutParams(0,-2,1f));root.addView(stats);
TextView st=text("Transferring files...",12,Color.GRAY,false);st.setGravity(Gravity.CENTER);st.setPadding(0,dp(8),0,0);root.addView(st);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
Button bolt=new Button(this);bolt.setText("⚡");bolt.setTextSize(38);bolt.setTextColor(Color.WHITE);
bolt.setBackground(circle(Color.rgb(30,27,120),Color.rgb(96,165,250),7));
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(108),dp(108));bp.gravity=Gravity.CENTER_HORIZONTAL;root.addView(bolt,bp);
Button cancel=new Button(this);cancel.setText("✕  Cancel Transfer");cancel.setTextColor(Color.rgb(220,38,38));cancel.setTextSize(15);
GradientDrawable cg=box(Color.WHITE,24);cg.setStroke(dp(1),Color.rgb(252,165,165));cancel.setBackground(cg);
LinearLayout.LayoutParams cap=new LinearLayout.LayoutParams(-1,dp(52));cap.setMargins(dp(30),dp(20),dp(30),0);root.addView(cancel,cap);
RotateAnimation spin=new RotateAnimation(0,360,Animation.RELATIVE_TO_SELF,0.5f,Animation.RELATIVE_TO_SELF,0.5f);
spin.setDuration(1400);spin.setRepeatCount(Animation.INFINITE);spin.setInterpolator(new LinearInterpolator());bolt.startAnimation(spin);
percent=0;long tot=total;int cnt=count;
TextView v1=(TextView)s1.getChildAt(0),v2=(TextView)s2.getChildAt(0),v3=(TextView)s3.getChildAt(0);
Runnable run=new Runnable(){public void run(){
if(percent<100){percent++;bar.setProgress(percent);pct.setText(percent+"%");
done.setText(mb(tot*percent/100)+" of "+mb(tot));
v1.setText((28+percent%9)+" MB/s");v2.setText(String.format(Locale.US,"00:%02d",Math.max(0,(100-percent)/12)));
v3.setText(Math.min(cnt,1+percent*cnt/100)+" of "+cnt);
handler.postDelayed(this,70);}
else{bolt.clearAnimation();st.setText("Done ✓");cancel.setText("Back to Home");}}};
handler.post(run);
cancel.setOnClickListener(v->{handler.removeCallbacks(run);showHome();});}
public void onBackPressed(){showHome();}
}
