package se.plockatavpierre.visualist;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.net.Uri;
import android.webkit.*;
import android.view.View;
import android.graphics.Color;
import java.io.*;
import java.util.*;

public final class MainActivity extends Activity {
 private WebView web;
 private ValueCallback<Uri[]> picker;
 private static final int PICK=91;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(209,232,136));getWindow().setNavigationBarColor(Color.rgb(238,240,234));getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  web=new WebView(this);web.setBackgroundColor(Color.rgb(238,240,234));setContentView(web);
  WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(false);w.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);w.setJavaScriptCanOpenWindowsAutomatically(false);w.setSupportMultipleWindows(false);
  web.addJavascriptInterface(new ShareBridge(),"VisuAListNative");
  web.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String url=r.getUrl().toString();if(!LinkPolicy.local(url))return null;return asset(r.getUrl().getPath());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if(!r.isForMainFrame())return true;String url=r.getUrl().toString();if(LinkPolicy.local(url))return false;
    String route=LinkPolicy.route(url);if(route!=null){web.loadUrl(route);return true;}
    if(LinkPolicy.validExternal(url))openExternal(url);return true;
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView view,ValueCallback<Uri[]> callback,FileChooserParams params){
    if(picker!=null)picker.onReceiveValue(null);picker=callback;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);return true;}catch(Exception e){picker.onReceiveValue(null);picker=null;return true;}
   }
   @Override public boolean onJsConfirm(WebView v,String url,String message,JsResult result){
    if(!LinkPolicy.local(url)){result.cancel();return true;}new android.app.AlertDialog.Builder(MainActivity.this).setMessage(message).setPositiveButton("Ja",(d,w)->result.confirm()).setNegativeButton("Avbryt",(d,w)->result.cancel()).setOnCancelListener(d->result.cancel()).show();return true;
   }
  });
  if(state==null||web.restoreState(state)==null)open(getIntent());BirthdayReminders.schedule(this);
 }
 private WebResourceResponse asset(String path){
  String name=path==null?"":path.substring("/visualist/".length());if(name.isEmpty()||name.equals("index.html"))name="index.html";
  String mime;
  if(name.equals("index.html"))mime="text/html";else if(Arrays.asList("app.js","lager.js","native.js","sw.js").contains(name))mime="application/javascript";else if(name.equals("manifest.webmanifest"))mime="application/manifest+json";else if(Arrays.asList("ikoner/ikon-192.png","ikoner/ikon-512.png","ikoner/ikon-maskable-512.png").contains(name))mime="image/png";else return missing();
  try{return new WebResourceResponse(mime,mime.equals("image/png")?null:"UTF-8",getAssets().open(name));}catch(IOException e){return missing();}
 }
 private WebResourceResponse missing(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
 private void open(Intent intent){if(intent!=null&&intent.getBooleanExtra("open_birthdays",false)){web.loadUrl(LinkPolicy.LOCAL+"?birthdays=1");return;}String route=intent==null?null:LinkPolicy.route(intent.getDataString());web.loadUrl(route==null?LinkPolicy.LOCAL:route);}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);open(intent);}
 @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==PICK&&picker!=null){Uri uri=result==RESULT_OK&&data!=null?data.getData():null;picker.onReceiveValue(uri==null?null:new Uri[]{uri});picker=null;}}
 private void openExternal(String url){try{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));i.addCategory(Intent.CATEGORY_BROWSABLE);startActivity(i);}catch(Exception ignored){}}
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==BirthdayReminders.REQUEST_PERMISSION){BirthdayReminders.check(this);BirthdayReminders.schedule(this);}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(picker!=null)picker.onReceiveValue(null);if(web!=null){web.removeJavascriptInterface("VisuAListNative");web.destroy();}super.onDestroy();}
 public final class ShareBridge{
  @JavascriptInterface public void copyText(String text){if(text==null||text.length()>500000)return;runOnUiThread(()->{if(!LinkPolicy.local(web.getUrl()))return;ClipboardManager c=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);c.setPrimaryClip(ClipData.newPlainText("VisuAList",text));});}
  @JavascriptInterface public boolean birthdayPermission(){return BirthdayReminders.permission(MainActivity.this);}
  @JavascriptInterface public void setBirthdayReminders(String data,boolean ask){runOnUiThread(()->{if(!LinkPolicy.local(web.getUrl()))return;if(BirthdayReminders.save(MainActivity.this,data)&&ask&&Build.VERSION.SDK_INT>=33&&!BirthdayReminders.permission(MainActivity.this))requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},BirthdayReminders.REQUEST_PERMISSION);});}
  @JavascriptInterface public void openProduct(String url){if(url==null||url.length()>150000||!LinkPolicy.validExternal(url))return;runOnUiThread(()->{if(!LinkPolicy.local(web.getUrl()))return;String route=LinkPolicy.route(url);if(route!=null)web.loadUrl(route);else openExternal(url);});}
  @JavascriptInterface public boolean shareProfile(String text){
   if(text==null||text.isEmpty()||text.length()>4000000)return false;
   runOnUiThread(()->{
    if(web==null||!LinkPolicy.local(web.getUrl()))return;
    try{Uri uri=ProfileShareProvider.create(MainActivity.this,text);Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_STREAM,uri);i.setClipData(ClipData.newRawUri("VisuAList AI-profil",uri));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Dela AI-profil"));}
    catch(Exception ignored){android.widget.Toast.makeText(MainActivity.this,"Kunde inte dela AI-profilen.",android.widget.Toast.LENGTH_SHORT).show();}
   });return true;
  }
  @JavascriptInterface public void shareUrl(String title,String url){if(url==null||url.length()>150000||LinkPolicy.route(url)==null)return;runOnUiThread(()->{if(!LinkPolicy.local(web.getUrl()))return;Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,url);i.putExtra(Intent.EXTRA_SUBJECT,title==null?"VisuAList":title.substring(0,Math.min(title.length(),80)));startActivity(Intent.createChooser(i,"Dela lista"));});}
 }
}
