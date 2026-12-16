package com.khan.flashsender;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.database.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.text.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
public class MainActivity extends Activity{
LinearLayout root;List<Item> all=new ArrayList<>(),shown=new ArrayList<>();
HashSet<String> sel=new HashSet<>();BaseAdapter adapter;TextView selText;
List<Uri> picked=new ArrayList<>();volatile boolean stop=false;
static class Item{String name,pkg,path;long size;Drawable icon;}
int dp(int v){return(int)(v*getResources().getDisplayMetrics().density);}
GradientDrawable circle(int c,int s,int w){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(c);if(w>0)g.setStroke(dp(w),s);return g;}
GradientDrawable box(int c,int r){GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.RECTANGLE);g.setColor(c);g.setCornerRadius(dp(r));return g;}
GradientDrawable grad(int a,int b,int r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp(r));return g;}
TextView text(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);return t;}
String mb(long s){return s>=1073741824?String.format(Locale.US,"%.2f GB",s/1073741824.0):String.format(Locale.US,"%.1f MB",s/1048576.0);}
FrameLayout boltView(int size,int textSize){
FrameLayout f=new FrameLayout(this);
TextView ring=text("✦",16,Color.rgb(250,204,21),true);ring.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
ring.setBackground(circle(Color.TRANSPARENT,Color.argb(160,250,204,21),2));
f.addView(ring,new FrameLayout.LayoutParams(-1,-1));
TextView core=text("⚡",textSize,Color.rgb(250,204,21),true);core.setGravity(Gravity.CENTER);
core.setBackground(grad(Color.rgb(37,99,235),Color.rgb(76,29,149),60));
int pad=dp(8);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-1,-1);cp.setMargins(pad,pad,pad,pad);
f.addView(core,cp);
TextView gloss=new TextView(this);
gloss.setBackground(grad(Color.argb(150,255,255,255),Color.argb(0,255,255,255),60));
FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(-1,dp(size/2));
gp.setMargins(dp(16),dp(12),dp(16),0);f.addView(gloss,gp);
RotateAnimation spin=new RotateAnimation(0,360,Animation.RELATIVE_TO_SELF,0.5f,Animation.RELATIVE_TO_SELF,0.5f);
spin.setDuration(2600);spin.setRepeatCount(Animation.INFINITE);spin.setInterpolator(new LinearInterpolator());
ring.startAnimation(spin);
AlphaAnimation shine=new AlphaAnimation(0.7f,1f);shine.setDuration(900);
shine.setRepeatMode(Animation.REVERSE);shine.setRepeatCount(Animation.INFINITE);
core.startAnimation(shine);return f;}
protected void onCreate(Bundle b){super.onCreate(b);
for(ApplicationInfo a:getPackageManager().getInstalledApplications(0)){
if(getPackageManager().getLaunchIntentForPackage(a.packageName)!=null){
Item i=new Item();i.name=getPackageManager().getApplicationLabel(a).toString();i.pkg=a.packageName;i.path=a.sourceDir;
i.icon=getPackageManager().getApplicationIcon(a);i.size=new File(a.sourceDir).length();all.add(i);}}
Collections.sort(all,(x,y)->x.name.compareToIgnoreCase(y.name));shown.addAll(all);
root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.WHITE);setContentView(root);showHome();}
void toast(String s){runOnUiThread(()->Toast.makeText(this,s,Toast.LENGTH_LONG).show());}
long selSize(){long s=0;for(Item i:all)if(sel.contains(i.pkg))s+=i.size;return s;}
void updateSel(){if(selText!=null)selText.setText(sel.size()==0?shown.size()+"  ":sel.size()+" selected • "+mb(selSize())+"  ");}
LinearLayout navBar(String active){LinearLayout nav=new LinearLayout(this);nav.setPadding(dp(6),dp(8),dp(6),dp(8));
GradientDrawable bg=box(Color.WHITE,24);bg.setStroke(dp(1),Color.rgb(229,231,235));nav.setBackground(bg);nav.setElevation(dp(6));
String[][] n={{"⌂","Home"},{"▦","Files"},{"⇅","Transfer"},{"⚙","Settings"}};
for(String[] s:n){boolean on=s[1].equals(active);
LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);item.setGravity(Gravity.CENTER);
item.setPadding(0,dp(6),0,dp(6));if(on)item.setBackground(box(Color.rgb(239,246,255),18));
TextView ic=text(s[0],20,on?Color.rgb(37,99,235):Color.rgb(107,114,128),true);ic.setGravity(Gravity.CENTER);item.addView(ic);
TextView lb=text(s[1],11,on?Color.rgb(37,99,235):Color.rgb(107,114,128),on);lb.setGravity(Gravity.CENTER);item.addView(lb);
item.setOnClickListener(v->{if(s[1].equals("Home"))showHome();else if(s[1].equals("Files"))showFiles();else if(s[1].equals("Transfer"))showConnect();else showSettings();});
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);p.setMargins(dp(4),0,dp(4),0);nav.addView(item,p);}
LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.setMargins(dp(2),dp(8),dp(2),dp(12));nav.setLayoutParams(np);return nav;}
void showHome(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);
head.addView(logo,new LinearLayout.LayoutParams(dp(52),dp(52)));
LinearLayout tt=new LinearLayout(this);tt.setOrientation(LinearLayout.VERTICAL);tt.setPadding(dp(12),0,0,0);
tt.addView(text("Flash Sender",24,Color.rgb(17,24,39),true));
tt.addView(text("Send Files Instantly",12,Color.GRAY,false));
head.addView(tt,new LinearLayout.LayoutParams(0,-2,1f));head.addView(text("⋮",22,Color.DKGRAY,true));root.addView(head);
EditText search=new EditText(this);search.setHint("⌕  Search apps...");search.setSingleLine(true);search.setTextSize(14);
search.setPadding(dp(16),dp(12),dp(16),dp(12));search.setBackground(box(Color.rgb(243,244,246),14));
LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(0,dp(14),0,dp(10));root.addView(search,sp);
LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
row.addView(text("Apps",16,Color.BLACK,true),new LinearLayout.LayoutParams(0,-2,1f));
selText=text("",11,Color.GRAY,false);row.addView(selText);
TextView allBtn=text("Select All",13,Color.rgb(37,99,235),true);row.addView(allBtn);root.addView(row);
allBtn.setOnClickListener(v->{if(sel.size()==shown.size())sel.clear();else for(Item i:shown)sel.add(i.pkg);adapter.notifyDataSetChanged();updateSel();});
ListView list=new ListView(this);list.setDivider(null);
adapter=new BaseAdapter(){
public int getCount(){return shown.size();}
public Object getItem(int p){return shown.get(p);}
public long getItemId(int p){return p;}
public View getView(int p,View v,ViewGroup parent){Item i=shown.get(p);boolean on=sel.contains(i.pkg);
LinearLayout r=new LinearLayout(MainActivity.this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(4),dp(8),dp(4),dp(8));
if(on)r.setBackground(box(Color.rgb(239,246,255),12));
ImageView iv=new ImageView(MainActivity.this);iv.setImageDrawable(i.icon);
r.addView(iv,new LinearLayout.LayoutParams(dp(42),dp(42)));
TextView nm=text(i.name,15,Color.rgb(17,24,39),false);nm.setPadding(dp(12),0,0,0);nm.setSingleLine(true);
r.addView(nm,new LinearLayout.LayoutParams(0,-2,1f));
TextView sz=text(mb(i.size),12,Color.GRAY,false);sz.setPadding(0,0,dp(12),0);r.addView(sz);
TextView tick=text(on?"✓":"",14,Color.WHITE,true);tick.setGravity(Gravity.CENTER);
tick.setBackground(circle(on?Color.rgb(37,99,235):Color.WHITE,Color.rgb(209,213,219),2));
r.addView(tick,new LinearLayout.LayoutParams(dp(24),dp(24)));return r;}};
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
FrameLayout bolt=boltView(92,30);
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(92),dp(92));bp.gravity=Gravity.CENTER_HORIZONTAL;bp.setMargins(0,dp(2),0,dp(4));
root.addView(bolt,bp);
TextView label=text("Lightning Connect",15,Color.BLACK,true);label.setGravity(Gravity.CENTER);root.addView(label);
TextView sub=text("Tap to connect & send",11,Color.GRAY,false);sub.setGravity(Gravity.CENTER);sub.setPadding(0,0,0,dp(8));root.addView(sub);
bolt.setOnClickListener(v->showConnect());
root.addView(navBar("Home"));}
LinearLayout cardRow(String icon,String title,String sub,int color){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);
r.setBackground(box(Color.rgb(249,250,251),16));r.setPadding(dp(16),dp(16),dp(16),dp(16));
TextView ic=text(icon,22,Color.WHITE,true);ic.setGravity(Gravity.CENTER);ic.setBackground(grad(color,Color.rgb(17,24,39),14));
r.addView(ic,new LinearLayout.LayoutParams(dp(52),dp(52)));
LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),0,0,0);
c.addView(text(title,16,Color.BLACK,true));c.addView(text(sub,12,Color.GRAY,false));
r.addView(c,new LinearLayout.LayoutParams(0,-2,1f));r.addView(text("›",24,Color.GRAY,false));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(12));r.setLayoutParams(p);return r;}
void pick(String type){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType(type);
i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,7);}
protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
if(req==7&&res==RESULT_OK&&data!=null){picked.clear();
if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++)picked.add(data.getClipData().getItemAt(i).getUri());
else if(data.getData()!=null)picked.add(data.getData());
toast(picked.size()+" files selected");showFiles();}}
String uriName(Uri u){Cursor c=getContentResolver().query(u,null,null,null,null);
if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);String n=i>=0?c.getString(i):"file";c.close();return n;}return "file";}
long uriSize(Uri u){Cursor c=getContentResolver().query(u,null,null,null,null);
if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.SIZE);long n=i>=0?c.getLong(i):0;c.close();return n;}return 0;}
void showFiles(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
root.addView(text("Files",24,Color.BLACK,true));
TextView s=text("Choose files to send",13,Color.GRAY,false);s.setPadding(0,dp(4),0,dp(16));root.addView(s);
LinearLayout a=cardRow("▶","Videos","MP4, MKV and more",Color.rgb(239,68,68));a.setOnClickListener(v->pick("video/*"));root.addView(a);
LinearLayout b=cardRow("▦","Photos","JPG, PNG and more",Color.rgb(37,99,235));b.setOnClickListener(v->pick("image/*"));root.addView(b);
LinearLayout c=cardRow("♪","Music","MP3 and audio files",Color.rgb(168,85,247));c.setOnClickListener(v->pick("audio/*"));root.addView(c);
LinearLayout d=cardRow("▤","Documents","PDF and other files",Color.rgb(245,158,11));d.setOnClickListener(v->pick("*/*"));root.addView(d);
if(picked.size()>0){root.addView(text(picked.size()+" files selected",15,Color.BLACK,true));
for(Uri u:picked){TextView t=text("•  "+uriName(u)+"   "+mb(uriSize(u)),13,Color.DKGRAY,false);t.setPadding(0,dp(6),0,0);root.addView(t);}}
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
Button send=new Button(this);send.setText("⚡  Lightning Connect");send.setTextColor(Color.WHITE);send.setTextSize(16);
send.setBackground(grad(Color.rgb(37,99,235),Color.rgb(124,58,237),16));
LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,dp(54));slp.setMargins(0,0,0,dp(10));root.addView(send,slp);send.setOnClickListener(v->showConnect());
root.addView(navBar("Files"));}
void showSettings(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
root.addView(text("Settings",24,Color.BLACK,true));
TextView s=text("Flash Sender",13,Color.GRAY,false);s.setPadding(0,dp(4),0,dp(16));root.addView(s);
root.addView(cardRow("▣","Device Name",android.os.Build.MODEL,Color.rgb(37,99,235)));
root.addView(cardRow("▦","Received Files","Saved inside Flash Sender folder",Color.rgb(16,185,129)));
root.addView(cardRow("⚡","Lightning Connect","Direct Wi-Fi, no internet needed",Color.rgb(124,58,237)));
root.addView(cardRow("i","About","Flash Sender • Send Files Instantly",Color.rgb(107,114,128)));
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
root.addView(navBar("Settings"));}
String myIp(){try{Enumeration<NetworkInterface> e=NetworkInterface.getNetworkInterfaces();
while(e.hasMoreElements()){Enumeration<InetAddress> a=e.nextElement().getInetAddresses();
while(a.hasMoreElements()){InetAddress ip=a.nextElement();
if(!ip.isLoopbackAddress()&&ip instanceof Inet4Address)return ip.getHostAddress();}}}catch(Exception x){}return "No Wi-Fi";}
LinearLayout connectCard(String icon,String title,String sub,int a,int b){
LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);
card.setBackground(grad(a,b,24));card.setPadding(dp(20),dp(22),dp(20),dp(22));
TextView ic=text(icon,40,Color.WHITE,true);ic.setGravity(Gravity.CENTER);
ic.setBackground(circle(Color.argb(60,255,255,255),Color.argb(120,255,255,255),1));
card.addView(ic,new LinearLayout.LayoutParams(dp(84),dp(84)));
TextView t=text(title,20,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(14),0,dp(4));card.addView(t);
TextView s=text(sub,13,Color.argb(220,255,255,255),false);s.setGravity(Gravity.CENTER);card.addView(s);
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));card.setLayoutParams(p);return card;}
void showConnect(){root.removeAllViews();root.setPadding(dp(20),dp(20),dp(20),dp(16));
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
TextView back=text("←",22,Color.BLACK,true);back.setOnClickListener(v->showHome());top.addView(back);
TextView t=text("Lightning Connect",18,Color.BLACK,true);t.setGravity(Gravity.CENTER);
top.addView(t,new LinearLayout.LayoutParams(0,-2,1f));top.addView(text("ⓘ",18,Color.GRAY,false));root.addView(top);
FrameLayout glow=boltView(88,28);
LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(88),dp(88));gp.gravity=Gravity.CENTER_HORIZONTAL;gp.setMargins(0,dp(20),0,dp(10));
root.addView(glow,gp);
TextView sub=text("Connect two devices at lightning speed",13,Color.GRAY,false);sub.setGravity(Gravity.CENTER);sub.setPadding(0,0,0,dp(10));root.addView(sub);
LinearLayout create=connectCard("⚡＋","Create Lightning","Receive files on this phone",Color.rgb(37,99,235),Color.rgb(124,58,237));
root.addView(create);
LinearLayout join=connectCard("⇄","Join Lightning","Send selected apps & files",Color.rgb(239,68,68),Color.rgb(190,24,93));
root.addView(join);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
TextView note=text("Same Wi-Fi or hotspot  •  No internet needed",12,Color.rgb(37,99,235),true);
note.setGravity(Gravity.CENTER);note.setPadding(dp(14),dp(12),dp(14),dp(12));
note.setBackground(box(Color.rgb(239,246,255),20));root.addView(note);
create.setOnClickListener(v->receiveScreen());
join.setOnClickListener(v->sendScreen());}
LinearLayout stat(String a,String b){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
TextView x=text(a,15,Color.BLACK,true);x.setGravity(Gravity.CENTER);l.addView(x);
TextView y=text(b,11,Color.GRAY,false);y.setGravity(Gravity.CENTER);l.addView(y);return l;}
class TransferUi{TextView pct,done,speed,time,files,status;ProgressBar bar;FrameLayout bolt;Button cancel;}
TransferUi transferUi(String title,String who,String first,long total,int count){
root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),dp(14));
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
TextView back=text("←",22,Color.BLACK,true);back.setOnClickListener(v->{stop=true;showHome();});top.addView(back);
TextView t=text(title,18,Color.BLACK,true);t.setGravity(Gravity.CENTER);
top.addView(t,new LinearLayout.LayoutParams(0,-2,1f));top.addView(text("⋮",20,Color.DKGRAY,true));root.addView(top);
LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.CENTER_VERTICAL);
card.setBackground(grad(Color.rgb(30,58,138),Color.rgb(76,29,149),18));card.setPadding(dp(16),dp(14),dp(16),dp(14));
LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,dp(16),0,dp(14));card.setLayoutParams(cp);
TextView av=text("⚡",22,Color.rgb(250,204,21),true);av.setGravity(Gravity.CENTER);av.setBackground(circle(Color.argb(60,255,255,255),Color.argb(120,255,255,255),1));
card.addView(av,new LinearLayout.LayoutParams(dp(48),dp(48)));
LinearLayout cc=new LinearLayout(this);cc.setOrientation(LinearLayout.VERTICAL);cc.setPadding(dp(12),0,0,0);
cc.addView(text(title.equals("Sending")?"Sending to":"Receiving from",11,Color.rgb(191,219,254),false));
cc.addView(text(who,17,Color.WHITE,true));
cc.addView(text("● Direct Wi-Fi",11,Color.rgb(134,239,172),false));
card.addView(cc,new LinearLayout.LayoutParams(0,-2,1f));root.addView(card);
LinearLayout file=new LinearLayout(this);file.setOrientation(LinearLayout.VERTICAL);
file.setBackground(box(Color.rgb(249,250,251),16));file.setPadding(dp(16),dp(14),dp(16),dp(14));
LinearLayout fr=new LinearLayout(this);fr.setGravity(Gravity.CENTER_VERTICAL);
TextView thumb=text("⚡",18,Color.WHITE,true);thumb.setGravity(Gravity.CENTER);
thumb.setBackground(grad(Color.rgb(59,130,246),Color.rgb(168,85,247),10));
fr.addView(thumb,new LinearLayout.LayoutParams(dp(52),dp(40)));
LinearLayout fc=new LinearLayout(this);fc.setOrientation(LinearLayout.VERTICAL);fc.setPadding(dp(12),0,0,0);
fc.addView(text(first,15,Color.BLACK,true));
TransferUi u=new TransferUi();u.done=text("0 MB of "+mb(total),11,Color.GRAY,false);fc.addView(u.done);
fr.addView(fc,new LinearLayout.LayoutParams(0,-2,1f));
u.pct=text("0%",20,Color.rgb(37,99,235),true);fr.addView(u.pct);file.addView(fr);
u.bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);u.bar.setMax(100);
LinearLayout.LayoutParams barP=new LinearLayout.LayoutParams(-1,dp(10));barP.setMargins(0,dp(14),0,dp(4));file.addView(u.bar,barP);root.addView(file);
LinearLayout stats=new LinearLayout(this);stats.setPadding(0,dp(16),0,dp(6));
LinearLayout s1=stat("0 MB/s","Speed"),s2=stat("--:--","Time Left"),s3=stat("0 of "+count,"Files");
stats.addView(s1,new LinearLayout.LayoutParams(0,-2,1f));stats.addView(s2,new LinearLayout.LayoutParams(0,-2,1f));stats.addView(s3,new LinearLayout.LayoutParams(0,-2,1f));
root.addView(stats);u.speed=(TextView)s1.getChildAt(0);u.time=(TextView)s2.getChildAt(0);u.files=(TextView)s3.getChildAt(0);
u.status=text("Waiting...",12,Color.GRAY,false);u.status.setGravity(Gravity.CENTER);u.status.setPadding(0,dp(8),0,0);root.addView(u.status);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
u.bolt=boltView(120,38);
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(120),dp(120));bp.gravity=Gravity.CENTER_HORIZONTAL;root.addView(u.bolt,bp);
u.cancel=new Button(this);u.cancel.setText("✕  Cancel Transfer");u.cancel.setTextColor(Color.rgb(220,38,38));u.cancel.setTextSize(15);
GradientDrawable cg=box(Color.WHITE,24);cg.setStroke(dp(1),Color.rgb(252,165,165));u.cancel.setBackground(cg);
LinearLayout.LayoutParams cap=new LinearLayout.LayoutParams(-1,dp(52));cap.setMargins(dp(30),dp(18),dp(30),0);root.addView(u.cancel,cap);
u.cancel.setOnClickListener(v->{stop=true;showHome();});return u;}
void progress(TransferUi u,long done,long total,int fileNo,int count,long start){
int p=total>0?(int)(done*100/total):0;double sec=Math.max(0.1,(System.currentTimeMillis()-start)/1000.0);
double rate=done/sec;long left=rate>0?(long)((total-done)/rate):0;
runOnUiThread(()->{u.bar.setProgress(p);u.pct.setText(p+"%");u.done.setText(mb(done)+" of "+mb(total));
u.speed.setText(String.format(Locale.US,"%.1f MB/s",rate/1048576.0));
u.time.setText(String.format(Locale.US,"%02d:%02d",left/60,left%60));
u.files.setText(fileNo+" of "+count);u.status.setText("Transferring files...");});}
void receiveScreen(){stop=false;TransferUi u=transferUi("Receiving","Other Phone","Waiting for files",0,0);
u.status.setText("Create Lightning code:  "+myIp()+"\nDusre phone me ye number likho");
new Thread(()->{try{ServerSocket ss=new ServerSocket(8888);ss.setSoTimeout(120000);
Socket s=ss.accept();DataInputStream in=new DataInputStream(s.getInputStream());
int count=in.readInt();long total=in.readLong();long done=0;long start=System.currentTimeMillis();
File dir=new File(getExternalFilesDir(null),"FlashSender");dir.mkdirs();
for(int f=1;f<=count&&!stop;f++){String name=in.readUTF();long size=in.readLong();
File outFile=new File(dir,name.replace("/","_"));FileOutputStream out=new FileOutputStream(outFile);
byte[] buf=new byte[65536];long left=size;
while(left>0&&!stop){int n=in.read(buf,0,(int)Math.min(buf.length,left));if(n<0)break;out.write(buf,0,n);left-=n;done+=n;progress(u,done,total,f,count,start);}
out.close();}
s.close();ss.close();
runOnUiThread(()->{u.status.setText("Done ✓  Files FlashSender folder me hain");u.cancel.setText("Back to Home");});
}catch(Exception e){toast("Connection nahi bana: "+e.getMessage());}}).start();}
void sendScreen(){root.removeAllViews();root.setPadding(dp(20),dp(24),dp(20),dp(16));
TextView back=text("←  Join Lightning",22,Color.BLACK,true);back.setOnClickListener(v->showConnect());root.addView(back);
TextView s=text("Dusre phone par Create Lightning dabao.\nWahan jo number aaye, wo yahan likho.",14,Color.GRAY,false);
s.setPadding(0,dp(16),0,dp(16));root.addView(s);
int count=sel.size()+picked.size();long total=selSize();for(Uri u:picked)total+=uriSize(u);
root.addView(text(count+" files  •  "+mb(total),16,Color.BLACK,true));
EditText ip=new EditText(this);ip.setHint("192.168.1.5");ip.setTextSize(20);ip.setSingleLine(true);
ip.setPadding(dp(16),dp(14),dp(16),dp(14));ip.setBackground(box(Color.rgb(243,244,246),14));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(16),0,dp(16));root.addView(ip,p);
Button go=new Button(this);go.setText("⚡  Connect & Send");go.setTextColor(Color.WHITE);go.setTextSize(17);
go.setBackground(grad(Color.rgb(37,99,235),Color.rgb(124,58,237),16));
root.addView(go,new LinearLayout.LayoutParams(-1,dp(56)));
long tot=total;int cnt=count;
go.setOnClickListener(v->{if(cnt==0){toast("Pehle app ya file select karo");return;}
String host=ip.getText().toString().trim();stop=false;
String first=picked.size()>0?uriName(picked.get(0)):"Selected Apps";
TransferUi u=transferUi("Sending","Other Phone",first,tot,cnt);
new Thread(()->{try{Socket sock=new Socket(host,8888);
DataOutputStream out=new DataOutputStream(sock.getOutputStream());
out.writeInt(cnt);out.writeLong(tot);long done=0;long start=System.currentTimeMillis();int f=0;
List<Item> apps=new ArrayList<>();for(Item i:all)if(sel.contains(i.pkg))apps.add(i);
for(Item i:apps){f++;out.writeUTF(i.name+".apk");out.writeLong(i.size);
InputStream in=new FileInputStream(i.path);byte[] buf=new byte[65536];int n;
while((n=in.read(buf))>0&&!stop){out.write(buf,0,n);done+=n;progress(u,done,tot,f,cnt,start);}in.close();}
for(Uri uri:picked){f++;long size=uriSize(uri);out.writeUTF(uriName(uri));out.writeLong(size);
InputStream in=getContentResolver().openInputStream(uri);byte[] buf=new byte[65536];int n;
while(in!=null&&(n=in.read(buf))>0&&!stop){out.write(buf,0,n);done+=n;progress(u,done,tot,f,cnt,start);}if(in!=null)in.close();}
out.flush();sock.close();
runOnUiThread(()->{u.status.setText("Done ✓");u.cancel.setText("Back to Home");});
}catch(Exception e){toast("Connection nahi bana. Dono phone aik Wi-Fi par rakho.");}}).start();});}
public void onBackPressed(){stop=true;showHome();}
}
