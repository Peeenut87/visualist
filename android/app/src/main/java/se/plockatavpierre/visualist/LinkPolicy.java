package se.plockatavpierre.visualist;
import java.net.URI;
final class LinkPolicy {
 static final String PUBLIC="https://peeenut87.github.io/visualist/";
 static final String LOCAL="https://appassets.androidplatform.net/visualist/";
 static String route(String input){
  if(input==null)return null;
  try{
   URI u=new URI(input);
   if(!"https".equalsIgnoreCase(u.getScheme())||!"peeenut87.github.io".equalsIgnoreCase(u.getHost())||u.getRawUserInfo()!=null||(u.getPort()!=-1&&u.getPort()!=443))return null;
   String p=u.getRawPath(); if(!"/visualist/".equals(p)&&!"/visualist/index.html".equals(p))return null;
   String fragment=u.getRawFragment();return LOCAL+(fragment==null?"":"#"+fragment);
  }catch(Exception e){return null;}
 }
 static boolean validExternal(String input){
  try{URI u=new URI(input);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null;}catch(Exception e){return false;}
 }
 static boolean local(String input){
  try{URI u=new URI(input);return "https".equalsIgnoreCase(u.getScheme())&&"appassets.androidplatform.net".equalsIgnoreCase(u.getHost())&&u.getPort()==-1&&u.getRawUserInfo()==null&&u.getRawPath()!=null&&u.getRawPath().startsWith("/visualist/");}catch(Exception e){return false;}
 }
}
