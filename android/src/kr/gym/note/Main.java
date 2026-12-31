package kr.gym.note;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.webkit.*;import android.widget.Toast;
import java.io.*;
public class Main extends Activity{
 static final int APP=3; // AndroidManifest의 versionCode와 같게
 int shown,asset;volatile boolean busy;long last;final Handler H=new Handler(Looper.getMainLooper());
 SharedPreferences up(){return getSharedPreferences("upd",MODE_PRIVATE);}
 File page(int v){return new File(getFilesDir(),"page-"+v+".html");}
 int best(){int v=up().getInt("ver",0);return v>asset&&v!=up().getInt("bad",0)&&page(v).exists()?v:asset;}
 /** 새 화면이 못 뜨면 그 버전은 버리고 이전 것으로 */
 void loadPage(){int t=up().getInt("try",0);if(t!=0)up().edit().putInt("bad",t).putInt("try",0).commit();
  shown=best();byte[] h=null;
  try{if(shown!=asset){h=Upd.all(new FileInputStream(page(shown)));up().edit().putInt("try",shown).commit();}else h=Upd.all(getAssets().open("index.html"));}
  catch(Exception e){shown=asset;up().edit().putInt("try",0).commit();try{h=Upd.all(getAssets().open("index.html"));}catch(Exception x){say("앱 파일을 열지 못했어요");return;}}
  try{w.loadDataWithBaseURL("file:///android_asset/index.html",new String(h,"UTF-8"),"text/html","UTF-8",null);}catch(UnsupportedEncodingException e){}
  H.removeCallbacks(guard);if(shown!=asset)H.postDelayed(guard,10000);}
 final Runnable guard=new Runnable(){public void run(){if(up().getInt("try",0)!=0)loadPage();}};
 void apply(final boolean tell){if(best()==shown)return;w.evaluateJavascript("window.gymIdle?gymIdle():true",new ValueCallback<String>(){public void onReceiveValue(String v){if("true".equals(v))loadPage();else if(tell)js("wait");}});}
 void js(String m){w.evaluateJavascript("window.gymUpd&&gymUpd('"+m+"')",null);}
 void check(final boolean tell){if(busy)return;busy=true;last=SystemClock.elapsedRealtime();final int have=Math.max(best(),shown),bad=up().getInt("bad",0);
  new Thread(){public void run(){String m;try{int n=Upd.fetch(Upd.BASE,getFilesDir(),have,bad,APP);if(n>0){up().edit().putInt("ver",n).commit();File[] fs=getFilesDir().listFiles();if(fs!=null)for(File f:fs)if(f.getName().startsWith("page-")&&!f.equals(page(n)))f.delete();m="new";}else m=n<0?"apk":"latest";}catch(Exception e){m="fail";}
   final String r=m;busy=false;H.post(new Runnable(){public void run(){if(isDestroyed())return;if(!"new".equals(r)&&best()==shown){if(tell||"apk".equals(r))js(r);}else apply(tell);}});}}.start();}
 WebView w;volatile String out="",in="";
 static SharedPreferences sp(Context c){return c.getSharedPreferences("gym",MODE_PRIVATE);}
 class Api{
  @JavascriptInterface public String seed(){try{return new String(Upd.all(getAssets().open("seed.json")),"UTF-8");}catch(Exception e){return null;}}
  @JavascriptInterface public void ready(int v){up().edit().putInt("try",0).commit();}
  @JavascriptInterface public void checkUpdate(){H.post(new Runnable(){public void run(){check(true);}});}
  @JavascriptInterface public String get(String k){return sp(Main.this).getString(k,null);}
  @JavascriptInterface public boolean set(String k,String v){return sp(Main.this).edit().putString(k,v).commit();}
  @JavascriptInterface public void del(String k){sp(Main.this).edit().remove(k).commit();}
  @JavascriptInterface public void rest(String at){long t=Long.parseLong(at);if(t>System.currentTimeMillis())Alarm.set(Main.this,t);else Alarm.cancel(Main.this);}
  @JavascriptInterface public boolean canNotify(){try{return(Boolean)NotificationManager.class.getMethod("areNotificationsEnabled").invoke(Alarm.nm(Main.this));}catch(Exception e){return true;}}
  @JavascriptInterface public void notifySettings(){go(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE",getPackageName()),0);}
  @JavascriptInterface public void share(String t){go(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,t),"운동 기록 보내기"),0);}
  @JavascriptInterface public void save(String name,String t){out=t;go(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,name),11);}
  @JavascriptInterface public void load(){go(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),12);}
  @JavascriptInterface public String loaded(){String s=in;in="";return s;}
 }
 void go(final Intent i,final int code){runOnUiThread(new Runnable(){public void run(){try{if(code==0)startActivity(i);else startActivityForResult(i,code);}catch(Exception e){say("열 수 있는 앱이 없어요");}}});}
 void say(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 @Override protected void onCreate(Bundle b){super.onCreate(b);Alarm.channels(this);
  w=new WebView(this);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setTextZoom(100);
  w.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,String u){return true;}});
  w.setWebChromeClient(new WebChromeClient());w.addJavascriptInterface(new Api(),"Native");
  setContentView(w);try{asset=Upd.ver(Upd.all(getAssets().open("version.txt")));}catch(Exception e){asset=1;}loadPage();
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){w.evaluateJavascript("window.gymRefresh&&gymRefresh()",null);}
 @Override protected void onResume(){super.onResume();w.onResume();if(last==0||SystemClock.elapsedRealtime()-last>600000)check(false);else apply(false);w.evaluateJavascript("window.gymRefresh&&gymRefresh()",null);}
 @Override protected void onDestroy(){H.removeCallbacks(guard);w.destroy();super.onDestroy();}
 @Override public void onBackPressed(){w.evaluateJavascript("window.gymBack?gymBack():false",new ValueCallback<String>(){public void onReceiveValue(String v){if(!"true".equals(v))moveTaskToBack(true);}});}
 @Override protected void onActivityResult(int q,int r,Intent d){
  if(r!=RESULT_OK||d==null||d.getData()==null)return;Uri u=d.getData();
  try{if(q==11){OutputStream o=getContentResolver().openOutputStream(u,"wt");try{o.write(out.getBytes("UTF-8"));}finally{o.close();}say("백업 파일을 저장했어요");}
   else if(q==12){InputStream i=getContentResolver().openInputStream(u);ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] f=new byte[8192];int n;try{while((n=i.read(f))>0){o.write(f,0,n);if(o.size()>20000000)throw new IOException("big");}}finally{i.close();}
    in=o.toString("UTF-8");w.evaluateJavascript("gymImport()",null);}
  }catch(Exception e){say("파일을 처리하지 못했어요");}}
}
