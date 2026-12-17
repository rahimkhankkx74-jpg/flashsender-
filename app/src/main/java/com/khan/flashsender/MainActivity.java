package com.khan.flashsender;
import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import com.google.zxing.*;
import com.google.zxing.integration.android.*;import com.google.zxing.*;import com.google.zxing.common.BitMatrix;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
LinearLayout root;
List<Item> all=new ArrayList<>();
Set<String> sel=new HashSet<>();
List<Uri> picked=new ArrayList<>();
boolean stop=false;
String query="";

class Item{String name,pkg,path;long size;Drawable icon;}

protected void onCreate(Bundle b){super.onCreate(b);
root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
root.setBackgroundColor(Color.rgb(10,10,16));setContentView(root);
loadApps();showHome();}

int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);
t.setText(s);t.setTextSize(size);t.setTextColor(color);
if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
String mb(long n){if(n<1048576)return (n/1024)+" KB";
return String.format(Locale.US,"%.1f MB",n/1048576.0);}
void toast(String s){runOnUiThread(()->Toast.makeText(this,s,Toast.LENGTH_LONG).show());}
GradientDrawable box(int color,int r){GradientDrawable g=new GradientDrawable();
g.setColor(color);g.setCornerRadius(dp(r));return g;}
GradientDrawable grad(int a,int b,int r){GradientDrawable g=new GradientDrawable(
GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp(r));return g;}
GradientDrawable circle(int fill,int stroke,int w){GradientDrawable g=new GradientDrawable();
g.setShape(GradientDrawable.OVAL);g.setColor(fill);g.setStroke(dp(w),stroke);return g;}

FrameLayout boltView(int size,int txt){FrameLayout f=new FrameLayout(this);
f.setBackground(circle(Color.rgb(37,24,80),Color.rgb(124,58,237),2));
TextView t=text("⚡",txt,Color.rgb(250,204,21),true);t.setGravity(Gravity.CENTER);
f.addView(t,new FrameLayout.LayoutParams(-1,-1));return f;}

LinearLayout navBar(String active){LinearLayout nav=new LinearLayout(this);
nav.setBackgroundColor(Color.rgb(18,18,26));nav.setPadding(0,dp(8),0,dp(8));
String[] names={"Home","Files","Connect","Settings"};
String[] icons={"⌂","▤","⚡","⚙"};
for(int i=0;i<4;i++){final String n=names[i];
TextView t=text(icons[i]+"\n"+n,12,n.equals(active)?Color.rgb(96,165,250):Color.GRAY,n.equals(active));
t.setGravity(Gravity.CENTER);
t.setOnClickListener(v->{if(n.equals("Home"))showHome();
else if(n.equals("Files"))showFiles();
else if(n.equals("Connect"))showConnect();
else showSettings();});
nav.addView(t,new LinearLayout.LayoutParams(0,-2,1f));}
return nav;}

LinearLayout cardRow(String icon,String title,String sub,int color){
LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
row.setBackground(box(Color.rgb(24,24,32),16));row.setPadding(dp(16),dp(14),dp(16),dp(14));
TextView ic=text(icon,22,Color.WHITE,true);ic.setGravity(Gravity.CENTER);
ic.setBackground(circle(color,color,1));
row.addView(ic,new LinearLayout.LayoutParams(dp(48),dp(48)));
LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
col.setPadding(dp(14),0,0,0);
col.addView(text(title,16,Color.WHITE,true));
col.addView(text(sub,12,Color.GRAY,false));
row.addView(col,new LinearLayout.LayoutParams(0,-2,1f));
row.addView(text("›",22,Color.GRAY,false));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
p.setMargins(0,0,0,dp(12));row.setLayoutParams(p);return row;}

void loadApps(){all.clear();PackageManager pm=getPackageManager();
for(ApplicationInfo a:pm.getInstalledApplications(0)){
if((a.flags&ApplicationInfo.FLAG_SYSTEM)!=0)continue;
Item i=new Item();i.name=pm.getApplicationLabel(a).toString();
i.pkg=a.packageName;i.path=a.sourceDir;i.size=new File(a.sourceDir).length();
try{i.icon=pm.getApplicationIcon(a);}catch(Exception e){}
all.add(i);}
Collections.sort(all,(x,y)->x.name.compareToIgnoreCase(y.name));}

long selSize(){long s=0;for(Item i:all)if(sel.contains(i.pkg))s+=i.size;return s;}

void showHome(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
top.addView(boltView(48,20),new LinearLayout.LayoutParams(dp(48),dp(48)));
LinearLayout col=new LinearLayout(this);col.setOrientation(LinearLayout.VERTICAL);
col.setPadding(dp(12),0,0,0);
col.addView(text("Flash Sender",22,Color.WHITE,true));
col.addView(text("Bijli ki raftaar se bhejo",12,Color.GRAY,false));
top.addView(col);root.addView(top);
EditText search=new EditText(this);search.setHint("App search karo");
search.setHintTextColor(Color.GRAY);search.setTextColor(Color.WHITE);
search.setSingleLine(true);search.setText(query);
search.setPadding(dp(16),dp(12),dp(16),dp(12));
search.setBackground(box(Color.rgb(24,24,32),14));
LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);
sp.setMargins(0,dp(16),0,dp(12));root.addView(search,sp);
search.setOnEditorActionListener((v,a,e)->{query=search.getText().toString();showHome();return true;});
if(sel.size()>0){Button send=new Button(this);
send.setText("⚡  Send  •  "+sel.size()+" apps  •  "+mb(selSize()));
send.setTextColor(Color.WHITE);send.setTextSize(16);
send.setBackground(grad(Color.rgb(37,99,235),Color.rgb(124,58,237),14));
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(52));
bp.setMargins(0,0,0,dp(12));root.addView(send,bp);
send.setOnClickListener(v->showConnect());}
ScrollView scroll=new ScrollView(this);
LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
for(Item i:all){
if(!query.isEmpty()&&!i.name.toLowerCase().contains(query.toLowerCase()))continue;
LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
boolean on=sel.contains(i.pkg);
row.setBackground(box(on?Color.rgb(30,41,82):Color.rgb(24,24,32),16));
row.setPadding(dp(14),dp(10),dp(14),dp(10));
ImageView iv=new ImageView(this);iv.setImageDrawable(i.icon);
row.addView(iv,new LinearLayout.LayoutParams(dp(46),dp(46)));
LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);
c.setPadding(dp(12),0,0,0);
c.addView(text(i.name,15,Color.WHITE,true));
c.addView(text(mb(i.size),12,Color.GRAY,false));
row.addView(c,new LinearLayout.LayoutParams(0,-2,1f));
row.addView(text(on?"✓":"○",20,on?Color.rgb(96,165,250):Color.GRAY,true));
row.setOnClickListener(v->{if(sel.contains(i.pkg))sel.remove(i.pkg);
else sel.add(i.pkg);showHome();});
LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);
rp.setMargins(0,0,0,dp(10));list.addView(row,rp);}
scroll.addView(list);
root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
root.addView(navBar("Home"));}

void pick(String type){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
i.setType(type);i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,7);}

protected void onActivityResult(int req,int res,Intent data){
IntentResult r=IntentIntegrator.parseActivityResult(req,res,data);
if(r!=null&&r.getContents()!=null){startSend(r.getContents().trim());return;}
if(req==7&&res==RESULT_OK&&data!=null){
if(data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++)
picked.add(data.getClipData().getItemAt(i).getUri());}
else if(data.getData()!=null)picked.add(data.getData());
showFiles();}}

String uriName(Uri u){Cursor c=getContentResolver().query(u,null,null,null,null);
if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
String n=i>=0?c.getString(i):"file";c.close();return n;}return "file";}
long uriSize(Uri u){Cursor c=getContentResolver().query(u,null,null,null,null);
if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.SIZE);long n=i>=0?c.getLong(i):0;c.close();return n;}return 0;}
void showFiles(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
root.addView(text("Files",24,Color.WHITE,true));
TextView s=text("Choose files to send",13,Color.GRAY,false);s.setPadding(0,dp(4),0,dp(16));root.addView(s);
LinearLayout a=cardRow("▶","Videos","MP4, MKV and more",Color.rgb(239,68,68));a.setOnClickListener(v->pick("video/*"));root.addView(a);
LinearLayout b=cardRow("▦","Photos","JPG, PNG and more",Color.rgb(37,99,235));b.setOnClickListener(v->pick("image/*"));root.addView(b);
LinearLayout c=cardRow("♪","Music","MP3 and audio files",Color.rgb(168,85,247));c.setOnClickListener(v->pick("audio/*"));root.addView(c);
LinearLayout d=cardRow("▤","Documents","PDF and other files",Color.rgb(245,158,11));d.setOnClickListener(v->pick("*/*"));root.addView(d);
if(picked.size()>0){root.addView(text(picked.size()+" files selected",15,Color.WHITE,true));
for(Uri u:picked){TextView t=text("•  "+uriName(u)+"   "+mb(uriSize(u)),13,Color.rgb(209,213,219),false);t.setPadding(0,dp(6),0,0);root.addView(t);}}
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));root.addView(navBar("Files"));}
void showSettings(){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),0);
root.addView(text("Settings",24,Color.WHITE,true));
TextView s=text("Flash Sender",13,Color.GRAY,false);s.setPadding(0,dp(4),0,dp(16));root.addView(s);
root.addView(cardRow("▣","Device Name",android.os.Build.MODEL,Color.rgb(37,99,235)));
root.addView(cardRow("▦","Received Files","Saved inside Flash Sender folder",Color.rgb(16,185,129)));
root.addView(cardRow("⚡","Lightning Connect","QR scan, direct Wi-Fi",Color.rgb(124,58,237)));
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));root.addView(navBar("Settings"));}
String myIp(){try{Enumeration<NetworkInterface> e=NetworkInterface.getNetworkInterfaces();
while(e.hasMoreElements()){Enumeration<InetAddress> a=e.nextElement().getInetAddresses();
while(a.hasMoreElements()){InetAddress ip=a.nextElement();
if(!ip.isLoopbackAddress()&&ip instanceof Inet4Address)return ip.getHostAddress();}}}catch(Exception x){}return "No Wi-Fi";}
Bitmap qrBitmap(String data){try{BitMatrix m=new MultiFormatWriter().encode(data,BarcodeFormat.QR_CODE,700,700);
Bitmap bmp=Bitmap.createBitmap(700,700,Bitmap.Config.RGB_565);
for(int x=0;x<700;x++)for(int y=0;y<700;y++)bmp.setPixel(x,y,m.get(x,y)?Color.BLACK:Color.WHITE);
return bmp;}catch(Exception e){return null;}}
LinearLayout connectCard(String ic,String ti,String su,int a,int b){LinearLayout card=new LinearLayout(this);
card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);
card.setBackground(grad(a,b,24));card.setPadding(dp(20),dp(22),dp(20),dp(22));
TextView i=text(ic,40,Color.WHITE,true);i.setGravity(Gravity.CENTER);
i.setBackground(circle(Color.argb(60,255,255,255),Color.argb(120,255,255,255),1));
card.addView(i,new LinearLayout.LayoutParams(dp(84),dp(84)));
TextView t=text(ti,20,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(14),0,dp(4));card.addView(t);
TextView s=text(su,13,Color.argb(220,255,255,255),false);s.setGravity(Gravity.CENTER);card.addView(s);
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));card.setLayoutParams(p);return card;}
void showConnect(){root.removeAllViews();root.setPadding(dp(20),dp(20),dp(20),dp(16));
LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);
TextView back=text("←",22,Color.WHITE,true);back.setOnClickListener(v->showHome());top.addView(back);
TextView t=text("Lightning Connect",18,Color.WHITE,true);t.setGravity(Gravity.CENTER);
top.addView(t,new LinearLayout.LayoutParams(0,-2,1f));top.addView(text("ⓘ",18,Color.GRAY,false));root.addView(top);
FrameLayout glow=boltView(88,28);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(dp(88),dp(88));
gp.gravity=Gravity.CENTER_HORIZONTAL;gp.setMargins(0,dp(20),0,dp(10));root.addView(glow,gp);
LinearLayout create=connectCard("▦","Create Lightning","QR code dikhao, files lo",Color.rgb(37,99,235),Color.rgb(124,58,237));root.addView(create);
LinearLayout join=connectCard("⌖","Join Lightning","QR scan karo, files bhejo",Color.rgb(239,68,68),Color.rgb(190,24,93));root.addView(join);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
create.setOnClickListener(v->receiveScreen());join.setOnClickListener(v->sendScreen());}
class TransferUi{TextView pct,done,speed,status;ProgressBar bar;Button cancel;ImageView qr;}
TransferUi transferUi(String title,long total,int count){root.removeAllViews();root.setPadding(dp(18),dp(20),dp(18),dp(14));
TextView t=text("←  "+title,20,Color.WHITE,true);t.setOnClickListener(v->{stop=true;showHome();});root.addView(t);
TransferUi u=new TransferUi();u.qr=new ImageView(this);u.qr.setBackground(box(Color.WHITE,16));
u.qr.setPadding(dp(12),dp(12),dp(12),dp(12));u.qr.setVisibility(View.GONE);
LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(dp(240),dp(240));qp.gravity=Gravity.CENTER_HORIZONTAL;
qp.setMargins(0,dp(20),0,dp(14));root.addView(u.qr,qp);
u.pct=text("0%",34,Color.rgb(59,130,246),true);u.pct.setGravity(Gravity.CENTER);root.addView(u.pct);
u.done=text("0 MB of "+mb(total)+"  •  "+count+" files",13,Color.GRAY,false);u.done.setGravity(Gravity.CENTER);root.addView(u.done);
u.bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);u.bar.setMax(100);
LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(12));bp.setMargins(0,dp(16),0,dp(10));root.addView(u.bar,bp);
u.speed=text("0 MB/s",16,Color.WHITE,true);u.speed.setGravity(Gravity.CENTER);root.addView(u.speed);
u.status=text("Waiting...",13,Color.GRAY,false);u.status.setGravity(Gravity.CENTER);u.status.setPadding(0,dp(8),0,0);root.addView(u.status);
root.addView(new View(this),new LinearLayout.LayoutParams(-1,0,1f));
FrameLayout bolt=boltView(100,32);LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(dp(100),dp(100));
bl.gravity=Gravity.CENTER_HORIZONTAL;root.addView(bolt,bl);
u.cancel=new Button(this);u.cancel.setText("✕  Cancel");u.cancel.setTextColor(Color.rgb(248,113,113));
u.cancel.setBackground(box(Color.rgb(24,24,32),24));
LinearLayout.LayoutParams cap=new LinearLayout.LayoutParams(-1,dp(52));cap.setMargins(dp(30),dp(18),dp(30),0);root.addView(u.cancel,cap);
u.cancel.setOnClickListener(v->{stop=true;showHome();});return u;}
void progress(TransferUi u,long done,long total,long start){int p=total>0?(int)(done*100/total):0;
double rate=done/Math.max(0.1,(System.currentTimeMillis()-start)/1000.0);
runOnUiThread(()->{u.qr.setVisibility(View.GONE);u.bar.setProgress(p);u.pct.setText(p+"%");
u.done.setText(mb(done)+" of "+mb(total));u.speed.setText(String.format(Locale.US,"%.1f MB/s",rate/1048576.0));
u.status.setText("Transferring...");});}
void receiveScreen(){stop=false;TransferUi u=transferUi("Receiving",0,0);String ip=myIp();
u.qr.setImageBitmap(qrBitmap(ip));u.qr.setVisibility(View.VISIBLE);u.status.setText("Dusre phone se ye QR scan karo\n"+ip);
new Thread(()->{try{ServerSocket ss=new ServerSocket(8888);ss.setSoTimeout(120000);
Socket s=ss.accept();s.setTcpNoDelay(true);
DataInputStream in=new DataInputStream(new BufferedInputStream(s.getInputStream(),262144));
int count=in.readInt();long total=in.readLong();long done=0;long start=System.currentTimeMillis();long last=0;
File dir=new File(getExternalFilesDir(null),"FlashSender");dir.mkdirs();
for(int f=1;f<=count&&!stop;f++){String name=in.readUTF();long size=in.readLong();
BufferedOutputStream out=new BufferedOutputStream(new FileOutputStream(new File(dir,name.replace("/","_"))),262144);
byte[] buf=new byte[262144];long left=size;
while(left>0&&!stop){int n=in.read(buf,0,(int)Math.min(buf.length,left));if(n<0)break;out.write(buf,0,n);left-=n;done+=n;
if(System.currentTimeMillis()-last>200){last=System.currentTimeMillis();progress(u,done,total,start);}}
out.close();progress(u,done,total,start);}
s.close();ss.close();runOnUiThread(()->{u.status.setText("Done ✓");u.cancel.setText("Back to Home");});
}catch(Exception e){toast("Connection nahi bana: "+e.getMessage());}}).start();}
void sendScreen(){root.removeAllViews();root.setPadding(dp(20),dp(24),dp(20),dp(16));
TextView back=text("←  Join Lightning",22,Color.WHITE,true);back.setOnClickListener(v->showConnect());root.addView(back);
int count=sel.size()+picked.size();long total=selSize();for(Uri u:picked)total+=uriSize(u);
TextView s=text(count+" files  •  "+mb(total),16,Color.WHITE,true);s.setPadding(0,dp(20),0,0);root.addView(s);
Button scan=new Button(this);scan.setText("⌖  QR Scan Karo");scan.setTextColor(Color.WHITE);scan.setTextSize(18);
scan.setBackground(grad(Color.rgb(239,68,68),Color.rgb(190,24,93),16));
LinearLayout.LayoutParams scp=new LinearLayout.LayoutParams(-1,dp(60));scp.setMargins(0,dp(20),0,dp(16));root.addView(scan,scp);
scan.setOnClickListener(v->{if(count==0){toast("Pehle app ya file select karo");return;}
IntentIntegrator ii=new IntentIntegrator(this);ii.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
ii.setPrompt("QR code scan karo");ii.setBeepEnabled(false);ii.setOrientationLocked(false);ii.initiateScan();});
EditText ip=new EditText(this);ip.setHint("ya number likho 192.168.1.5");ip.setHintTextColor(Color.GRAY);
ip.setTextColor(Color.WHITE);ip.setSingleLine(true);ip.setPadding(dp(16),dp(14),dp(16),dp(14));
ip.setBackground(box(Color.rgb(24,24,32),14));root.addView(ip,new LinearLayout.LayoutParams(-1,-2));
Button go=new Button(this);go.setText("⚡  Connect & Send");go.setTextColor(Color.WHITE);go.setTextSize(17);
go.setBackground(grad(Color.rgb(37,99,235),Color.rgb(124,58,237),16));
LinearLayout.LayoutParams gop=new LinearLayout.LayoutParams(-1,dp(56));gop.setMargins(0,dp(16),0,0);root.addView(go,gop);
go.setOnClickListener(v->startSend(ip.getText().toString().trim()));}
void startSend(String host){int cnt=sel.size()+picked.size();long tot=selSize();
for(Uri u:picked)tot+=uriSize(u);if(cnt==0){toast("Pehle app ya file select karo");return;}
stop=false;TransferUi u=transferUi("Sending",tot,cnt);
new Thread(()->{try{Socket sock=new Socket(host,8888);sock.setTcpNoDelay(true);
DataOutputStream out=new DataOutputStream(new BufferedOutputStream(sock.getOutputStream(),262144));
out.writeInt(cnt);out.writeLong(tot);long done=0;long start=System.currentTimeMillis();long last=0;
for(Item i:all)if(sel.contains(i.pkg)){out.writeUTF(i.name+".apk");out.writeLong(i.size);
InputStream in=new BufferedInputStream(new FileInputStream(i.path),262144);byte[] buf=new byte[262144];int n;
while((n=in.read(buf))>0&&!stop){out.write(buf,0,n);done+=n;
if(System.currentTimeMillis()-last>200){last=System.currentTimeMillis();progress(u,done,tot,start);}}in.close();}
for(Uri uri:picked){out.writeUTF(uriName(uri));out.writeLong(uriSize(uri));
InputStream raw=getContentResolver().openInputStream(uri);
InputStream in=raw==null?null:new BufferedInputStream(raw,262144);byte[] buf=new byte[262144];int n;
while(in!=null&&(n=in.read(buf))>0&&!stop){out.write(buf,0,n);done+=n;
if(System.currentTimeMillis()-last>200){last=System.currentTimeMillis();progress(u,done,tot,start);}}if(in!=null)in.close();}
out.flush();sock.close();runOnUiThread(()->{u.status.setText("Done ✓");u.cancel.setText("Back to Home");});
}catch(Exception e){toast("Connection nahi bana. Dono phone aik Wi-Fi par rakho.");}}).start();}
public void onBackPressed(){stop=true;showHome();}
}
