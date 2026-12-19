package com.khan.flashsender;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.wifi.p2p.*;
import android.os.*;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
    WifiP2pManager mgr; WifiP2pManager.Channel ch;
    TextView status; LinearLayout list; Button sendBtn;
    String peerIp; boolean isOwner=false, connected=false;
    BroadcastReceiver receiver;

    protected void onCreate(Bundle b){
        super.onCreate(b);
        if(Build.VERSION.SDK_INT>=23){
            List<String> p=new ArrayList<>();
            p.add(Manifest.permission.ACCESS_FINE_LOCATION);
            if(Build.VERSION.SDK_INT>=33) p.add("android.permission.NEARBY_WIFI_DEVICES");
            requestPermissions(p.toArray(new String[0]),1);
        }
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.parseColor("#0B1220"));
        root.setPadding(40,60,40,40);

        TextView title=new TextView(this);
        title.setText("⚡ FlashSender");
        title.setTextColor(Color.WHITE); title.setTextSize(30);
        title.setGravity(Gravity.CENTER); root.addView(title);

        status=new TextView(this);
        status.setText("Zapya jaisa connect\nDono phone me CONNECT dabao");
        status.setTextColor(Color.parseColor("#BFD7FF"));
        status.setTextSize(17); status.setGravity(Gravity.CENTER);
        status.setPadding(0,30,0,30); root.addView(status);

        Button connect=new Button(this);
        connect.setText("CONNECT\nKARO");
        connect.setTextColor(Color.WHITE); connect.setTextSize(24);
        GradientDrawable g=new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Color.parseColor("#FF7A00"));
        g.setStroke(8,Color.parseColor("#FFC46B"));
        connect.setBackground(g);
        root.addView(connect,new LinearLayout.LayoutParams(560,560));

        sendBtn=new Button(this);
        sendBtn.setText("📁 FILE BHEJO");
        sendBtn.setTextSize(20); sendBtn.setEnabled(false);
        root.addView(sendBtn,new LinearLayout.LayoutParams(-1,160));

        list=new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv=new ScrollView(this); sv.addView(list);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);

        mgr=(WifiP2pManager)getSystemService(WIFI_P2P_SERVICE);
        ch=mgr.initialize(this,getMainLooper(),null);

        connect.setOnClickListener(v->{
            status.setText("Dusra phone dhund raha hai...\nWiFi aur Location ON rakho");
            mgr.discoverPeers(ch,new WifiP2pManager.ActionListener(){
                public void onSuccess(){}
                public void onFailure(int r){status.setText("Dhundna fail: "+r+"\nWiFi + Location ON karo");}
            });
        });
        sendBtn.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("*/*"); startActivityForResult(i,7);
        });

        receiver=new BroadcastReceiver(){
            public void onReceive(Context c,Intent i){
                String a=i.getAction();
                if(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION.equals(a)){
                    mgr.requestPeers(ch,peers->{
                        list.removeAllViews();
                        for(WifiP2pDevice d:peers.getDeviceList()){
                            final WifiP2pDevice dev=d;
                            Button btn=new Button(MainActivity.this);
                            btn.setText("●  "+dev.deviceName+"\nTap karo, connect ho jayega");
                            btn.setTextSize(18);
                            btn.setOnClickListener(v->connectTo(dev));
                            list.addView(btn,new LinearLayout.LayoutParams(-1,180));
                        }
                        if(peers.getDeviceList().isEmpty())
                            status.setText("Abhi koi phone nahi mila\nDusray phone me bhi CONNECT dabao");
                        else status.setText("Phone mil gaya! Neeche naam par dabao");
                    });
                }
                if(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION.equals(a)){
                    mgr.requestConnectionInfo(ch,info->{
                        if(info.groupFormed){
                            connected=true; isOwner=info.isGroupOwner;
                            peerIp=info.groupOwnerAddress.getHostAddress();
                            status.setText("✅ CONNECT HO GAYA!\nAb FILE BHEJO dabao");
                            sendBtn.setEnabled(true);
                            if(isOwner) startServer();
                        }
                    });
                }
            }
        };
    }
    void connectTo(WifiP2pDevice d){
        WifiP2pConfig cfg=new WifiP2pConfig();
        cfg.deviceAddress=d.deviceAddress;
        status.setText(d.deviceName+" se connect ho raha hai...");
        mgr.connect(ch,cfg,new WifiP2pManager.ActionListener(){
            public void onSuccess(){status.setText("Dusray phone par Accept dabao");}
            public void onFailure(int r){status.setText("Connect fail: "+r+"\nDobara CONNECT dabao");}
        });
    }
    void startServer(){
        new Thread(()->{
            try{
                ServerSocket ss=new ServerSocket(8988);
                while(true){
                    Socket s=ss.accept();
                    DataInputStream in=new DataInputStream(new BufferedInputStream(s.getInputStream()));
                    final String name=in.readUTF(); long size=in.readLong();
                    File dir=new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS),"FlashSender");
                    dir.mkdirs();
                    File out=new File(dir,name);
                    FileOutputStream fos=new FileOutputStream(out);
                    byte[] buf=new byte[65536]; long left=size; int n;
                    while(left>0&&(n=in.read(buf,0,(int)Math.min(buf.length,left)))>0){
                        fos.write(buf,0,n); left-=n;
                    }
                    fos.close(); s.close();
                    runOnUiThread(()->status.setText("✅ File aa gayi!\nDownloads/FlashSender/"+name));
                }
            }catch(final Exception e){
                runOnUiThread(()->status.setText("Lene me masla: "+e.getMessage()));
            }
        }).start();
    }
    protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req!=7||res!=RESULT_OK||data==null)return;
        final Uri uri=data.getData();
        if(isOwner){status.setText("Tum lene walay ho\nDusra phone file bhejega");return;}
        new Thread(()->{
            try{
                String name="file"; long size=0;
                Cursor cur=getContentResolver().query(uri,null,null,null,null);
                if(cur!=null&&cur.moveToFirst()){
                    int ni=cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int si=cur.getColumnIndex(OpenableColumns.SIZE);
                    if(ni>=0)name=cur.getString(ni);
                    if(si>=0)size=cur.getLong(si);
                    cur.close();
                }
                final String fname=name;
                Socket s=new Socket(peerIp,8988);
                DataOutputStream out=new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
                out.writeUTF(fname); out.writeLong(size);
                InputStream in=getContentResolver().openInputStream(uri);
                byte[] buf=new byte[65536]; int n;
                while((n=in.read(buf))>0)out.write(buf,0,n);
                out.flush(); s.close(); in.close();
                runOnUiThread(()->status.setText("✅ File chali gayi!\n"+fname));
            }catch(final Exception e){
                runOnUiThread(()->status.setText("Bhejne me masla: "+e.getMessage()));
            }
        }).start();
    }
    protected void onResume(){
        super.onResume();
        IntentFilter f=new IntentFilter();
        f.addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION);
        f.addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION);
        registerReceiver(receiver,f);
    }
    protected void onPause(){super.onPause();unregisterReceiver(receiver);}
}