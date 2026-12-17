package com.khan.flashsender;
import android.app.*;import android.content.*;import android.content.pm.*;
import android.database.*;import android.graphics.*;import android.graphics.drawable.*;
import android.net.*;import android.os.*;import android.provider.*;import android.text.*;
import android.view.*;import android.view.animation.*;import android.widget.*;
import com.google.zxing.*;import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.*;
import java.io.*;import java.net.*;import java.util.*;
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
FrameLayout boltView(int size,int ts){FrameLayout f=new FrameLayout(this);
TextView ring=text("✦",16,Color.rgb(250,204,21),true);ring.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL);
ring.setBackground(circle(Color.TRANSPARENT,Color.argb(180,250,204,21),2));f.addView(ring,new FrameLayout.LayoutParams(-1,-1));
TextView core=text("⚡",ts,Color.rgb(250,204,21),true);core.setGravity(Gravity.CENTER);
core.setBackground(grad(Color.rgb(37,99,235),Color.rgb(147,51,234),60));
FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-1,-1);cp.setMargins(dp(6),dp(6),dp(6),dp(6));f.addView(core,cp);
TextView gloss=new TextView(this);gloss.setBackground(grad(Color.argb(150,255,255,255),Color.argb(0,255,255,255),60));
FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(-1,dp(size/2));gp.setMargins(dp(14),dp(10),dp(14),0);f.addView(gloss,gp);
RotateAnimation spin=new RotateAnimation(0,360,1,0.5f,1,0.5f);spin.setDuration(2600);
spin.setRepeatCount(Animation.INFINITE);spin.setInterpolator(new LinearInterpolator());ring.startAnimation(spin);
AlphaAnimation sh=new AlphaAnimation(0.75f,1f);sh.setDuration(900);sh.setRepeatMode(Animation.REVERSE);
sh.setRepeatCount(Animation.INFINITE);core.startAnimation(sh);return f;}
protected void onCreate(Bundle b){super.onCreate(b);
for(ApplicationInfo a:getPackageManager().getInstalledApplications(0))
if(getPackageManager().getLaunchIntentForPackage(a.packageName)!=null){Item i=new Item();
i.name=getPackageManager().getApplicationLabel(a).toString();i.pkg=a.packageName;i.path=a.sourceDir;
i.icon=getPackageManager().getApplicationIcon(a);i.size=new File(a.sourceDir).length();all.add(i);}
Collections.sort(all,(x,y)->x.name.compareToIgnoreCase(y.name));shown.addAll(all);
root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
root.setBackgroundColor(Color.rgb(5,5,10));setContentView(root);showHome();}
void toast(String s){runOnUiThread(()->Toast.makeText(this,s,Toast.LENGTH_LONG).show());}
long selSize(){long s=0;for(Item i:all)if(sel.contains(i.pkg))s+=i.size;return s;}
void updateSel(){if(selText!=null)selText.setText(sel.size()==0?"":"Selected: "+sel.size());}
LinearLayout navItem(String ic,String lb,boolean on){LinearLayout it=new LinearLayout(this);
it.setOrientation(LinearLayout.VERTICAL);it.setGravity(Gravity.CENTER);
TextView a=text(ic,20,on?Color.rgb(59,130,246):Color.rgb(209,213,219),true);a.setGravity(Gravity.CENTER);it.addView(a);
TextView b=text(lb,11,on?Color.rgb(59,130,246):Color.rgb(209,213,219),on);b.setGravity(Gravity.CENTER);it.addView(b);
it.setOnClickListener(v->{if(lb.equals("Home"))showHome();else if(lb.equals("Files"))showFiles();else showSettings();});return it;}
LinearLayout navBar(String active){LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);
nav.setBackground(box(Color.rgb(17,17,24),24));nav.setPadding(dp(8),dp(6),dp(8),dp(8));
nav.addView(navItem("⌂","Home",active.equals("Home")),new LinearLayout.LayoutParams(0,-2,1f));
nav.addView(navItem("▦","Files",active.equals("Files")),new LinearLayout.LayoutParams(0,-2,1f));
LinearLayout mid=new LinearLayout(this);mid.setOrientation(LinearLayout.VERTICAL);mid.setGravity(Gravity.CENTER);
FrameLayout bolt=boltView(62,24);mid.addView(bolt,new LinearLayout.LayoutParams(dp(62),dp(62)));
TextView lb=text("Transfer",11,Color.rgb(59,130,246),true);lb.setGravity(Gravity.CENTER);mid.addView(lb);
mid.setOnClickListener(v->showConnect());bolt.setOnClickListener(v->showConnect());
nav.addView(mid,new LinearLayout.LayoutParams(0,-2,1.2f));
nav.addView(navItem("⚙","Settings",active.equals("Settings")),new LinearLayout.LayoutParams(0,-2,1f));
LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.setMargins(dp(2),dp(8),dp(2),dp(10));nav.setLayoutParams(np);return nav;}
void showHome(){root.removeAllViews();root.setPadding(dp(14),dp(16),dp(14),0);
LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.logo);
head.addView(logo,new LinearLayout.LayoutParams(dp(42),dp(42)));
head.addView(text("  Flash Sender",20,Color.WHITE,true),new LinearLayout.LayoutParams(0,-2,1f));
selText=text("",12,Color.rgb(59,130,246),true);head.addView(selText);
head.addView(text("  ⋮",22,Color.WHITE,true));root.addView(head);
LinearLayout tabs=new LinearLayout(this);tabs.setPadding(0,dp(14),0,0);
for(String s:new String[]{"App","Photo","Video","Audio","Files"}){boolean on=s.equals("App");
LinearLayout tab=new LinearLayout(this);tab.setOrientation(LinearLayout.VERTICAL);tab.setGravity(Gravity.CENTER);
TextView t=text(s,15,on?Color.rgb(59,130,246):Color.rgb(209,213,219),on);t.setGravity(Gravity.CENTER);tab.addView(t);
View line=new View(this);line.setBackgroundColor(on?Color.rgb(59,130,246):Color.TRANSPARENT);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(44),dp(3));lp.setMargins(0,dp(8),0,0);tab.addView(line,lp);
tab.setOnClickListener(v->{if(s.equals("Photo"))pick("image/*");else if(s.equals("Video"))pick("video/*");
else if(s.equals("Audio"))pick("audio/*");else if(s.equals("Files"))showFiles();});
tabs.addView(tab,new LinearLayout.LayoutParams(0,-2,1f));}root.addView(tabs);
View div=new View(this);div.setBackgroundColor(Color.rgb(31,31,40));root.addView(div,new LinearLayout.LayoutParams(-1,dp(1)));
EditText search=new EditText(this);search.setHint("⌕  Search apps...");search.setHintTextColor(Color.GRAY);
search.setTextColor(Color.WHITE);search.setSingleLine(true);search.setTextSize(14);
search.setPadding(dp(16),dp(10),dp(16),dp(10));search.setBackground(box(Color.rgb(24,24,32),14));
LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.setMargins(0,dp(10),0,dp(6));root.addView(search,sp);
GridView grid=new GridView(this);grid.setNumColumns(4);grid.setVerticalSpacing(dp(14));grid.setHorizontalSpacing(dp(6));
adapter=new BaseAdapter(){public int getCount(){return shown.size();}
public Object getItem(int p){return shown.get(p);}public long getItemId(int p){return p;}
public View getView(int p,View v,ViewGroup par){Item i=shown.get(p);boolean on=sel.contains(i.pkg);
LinearLayout cell=new LinearLayout(MainActivity.this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);
if(on)cell.setBackground(box(Color.rgb(23,37,84),14));cell.setPadding(dp(4),dp(8),dp(4),dp(8));
FrameLayout fr=new FrameLayout(MainActivity.this);ImageView iv=new ImageView(MainActivity.this);iv.setImageDrawable(i.icon);
fr.addView(iv,new FrameLayout.LayoutParams(dp(54),dp(54)));
TextView tick=text(on?"✓":"",12,Color.WHITE,true);tick.setGravity(Gravity.CENTER);
tick.setBackground(circle(on?Color.rgb(37,99,235):Color.argb(120,0,0,0),Color.rgb(156,163,175),1));
FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(dp(20),dp(20));tp.gravity=Gravity.TOP|Gravity.END;fr.addView(tick,tp);
cell.addView(fr);TextView nm=text(i.name,12,Color.WHITE,false);nm.setGravity(Gravity.CENTER);nm.setSingleLine(true);
nm.setPadding(0,dp(6),0,0);cell.addView(nm,new LinearLayout.LayoutParams(-1,-2));
TextView sz=text(mb(i.size),10,Color.GRAY,false);sz.setGravity(Gravity.CENTER);cell.addView(sz);return cell;}};
grid.setAdapter(adapter);grid.setOnItemClickListener((p,v,pos,id)->{Item i=shown.get(pos);
if(sel.contains(i.pkg))sel.remove(i.pkg);else sel.add(i.pkg);adapter.notifyDataSetChanged();updateSel();});
root.addView(grid,new LinearLayout.LayoutParams(-1,0,1f));updateSel();
search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){shown.clear();
for(Item i:all)if(i.name.toLowerCase().contains(s.toString().toLowerCase()))shown.add(i);
adapter.notifyDataSetChanged();updateSel();}public void afterTextChanged(Editable s){}});
root.addView(navBar("Home"));}
LinearLayout cardRow(String ic,String ti,String su,int col){LinearLayout r=new LinearLayout(this);
r.setGravity(Gravity.CENTER_VERTICAL);r.setBackground(box(Color.rgb(24,24,32),16));r.setPadding(dp(16),dp(16),dp(16),dp(16));
TextView a=text(ic,22,Color.WHITE,true);a.setGravity(Gravity.CENTER);a.setBackground(grad(col,Color.rgb(17,24,39),14));
r.addView(a,new LinearLayout.LayoutParams(dp(52),dp(52)));
LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),0,0,0);
c.addView(text(ti,16,Color.WHITE,true));c.addView(text(su,12,Color.GRAY,false));
r.addView(c,new LinearLayout.LayoutParams(0,-2,1f));r.addView(text("›",24,Color.GRAY,false));
LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(12));r.setLayoutParams(p);return r;}
void pick(String type){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType(type);
i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,7);}
protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
IntentResult scan=IntentIntegrator.parseActivityResult(req,res,data);
if(scan!=null){if(scan.getContents()!=null)startSend(scan.getContents().trim());return;}
if(req==7&&res==RESULT_OK&&data!=null){picked.clear();
if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++)picked.add(data.getClipData().getItemAt(i).getUri());
else if(data.getData()!=null)picked.add(data.getData());toast(picked.size()+" files selected");showFiles();}}
String uriName(Uri u){Cursor c=getContentResolver().query(u,null,null,null,null);
if(c!=null&&c.moveToFirst()){int i=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);String n=i>=0?
