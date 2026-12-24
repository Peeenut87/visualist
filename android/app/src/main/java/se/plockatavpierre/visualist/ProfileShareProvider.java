package se.plockatavpierre.visualist;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Private cache files. Only a granted, exact URI can be read; never writable. */
public final class ProfileShareProvider extends ContentProvider {
 private static final String AUTHORITY="se.plockatavpierre.visualist.profile";
 private static final String NAME="VisuAList-AI-profil.txt";
 private static final long TTL=24L*60*60*1000;
 private static File dir(Context c){return new File(c.getCacheDir(),"ai-profile-share");}
 static Uri create(Context c,String text)throws IOException{
  File directory=dir(c);if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Cache");
  File[] files=directory.listFiles();if(files!=null)for(File f:files)if(f.isFile()&&f.getName().matches("[a-f0-9-]{36}\\.txt")&&System.currentTimeMillis()-f.lastModified()>TTL)f.delete();
  String id=UUID.randomUUID().toString();File f=new File(directory,id+".txt");
  try(OutputStream o=new FileOutputStream(f)){o.write(text.getBytes(StandardCharsets.UTF_8));}
  return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(id).appendPath(NAME).build();
 }
 private File resolve(Uri uri)throws FileNotFoundException{
  if(uri==null||!"content".equals(uri.getScheme())||!AUTHORITY.equals(uri.getAuthority())||uri.getPathSegments().size()!=2||!NAME.equals(uri.getLastPathSegment())||!uri.getPathSegments().get(0).matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))throw new FileNotFoundException("Invalid URI");
  File f=new File(dir(getContext()),uri.getPathSegments().get(0)+".txt");
  if(!f.isFile()||System.currentTimeMillis()-f.lastModified()>TTL)throw new FileNotFoundException("Expired");
  return f;
 }
 @Override public boolean onCreate(){return true;}
 @Override public String getType(Uri uri){try{resolve(uri);return "text/plain";}catch(FileNotFoundException e){return null;}}
 @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException("Read only");return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
 @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){
  try{File f=resolve(uri);String[] cols=projection!=null?projection:new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};MatrixCursor c=new MatrixCursor(cols);Object[] row=new Object[cols.length];for(int i=0;i<cols.length;i++){if(OpenableColumns.DISPLAY_NAME.equals(cols[i]))row[i]=NAME;else if(OpenableColumns.SIZE.equals(cols[i]))row[i]=f.length();}c.addRow(row);return c;}catch(FileNotFoundException e){return null;}
 }
 @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException("Read only");}
 @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException("Read only");}
 @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException("Read only");}
}
