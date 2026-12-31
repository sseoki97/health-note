package kr.gym.note;
import java.io.*;import java.net.*;import java.security.MessageDigest;
/** 화면 파일 업데이트. version.txt = "화면버전 필요한앱버전 sha256" */
class Upd{
 static final String BASE="https://raw.githubusercontent.com/sseoki97/health-note/main/";
 static byte[] all(InputStream i)throws IOException{try{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=i.read(b))>0){o.write(b,0,n);if(o.size()>5000000)throw new IOException("big");}return o.toByteArray();}finally{i.close();}}
 static byte[] get(String base,String f)throws IOException{HttpURLConnection c=(HttpURLConnection)new URL(base+f+"?t="+System.currentTimeMillis()).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(15000);c.setUseCaches(false);
  try{if(c.getResponseCode()!=200)throw new IOException("http "+c.getResponseCode());return all(c.getInputStream());}finally{c.disconnect();}}
 static String sha(byte[] b)throws Exception{StringBuilder s=new StringBuilder();for(byte x:MessageDigest.getInstance("SHA-256").digest(b))s.append(String.format("%02x",x&255));return s.toString();}
 static int ver(byte[] v)throws IOException{return Integer.parseInt(new String(v,"UTF-8").trim().split("\\s+")[0]);}
 /** 받으면 새 버전 번호, 최신이면 0, 새 설치 파일이 필요하면 -1 */
 static int fetch(String base,File dir,int have,int bad,int app)throws Exception{
  String[] v=new String(get(base,"version.txt"),"UTF-8").trim().split("\\s+");int n=Integer.parseInt(v[0]);
  if(n<=have||n==bad)return 0;if(Integer.parseInt(v[1])>app)return -1;
  byte[] h=get(base,"index.html");if(!sha(h).equals(v[2]))throw new IOException("sha");
  File t=new File(dir,"new.tmp");FileOutputStream o=new FileOutputStream(t);try{o.write(h);o.getFD().sync();}finally{o.close();}
  if(!t.renameTo(new File(dir,"page-"+n+".html")))throw new IOException("rename");return n;}
}
