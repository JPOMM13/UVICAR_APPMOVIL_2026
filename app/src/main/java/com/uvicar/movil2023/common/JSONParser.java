package com.uvicar.movil2023.common;

import android.util.Log;

import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.params.ClientPNames;
import org.apache.http.client.params.CookiePolicy;
import org.apache.http.impl.client.DefaultHttpClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.GZIPInputStream;

public class JSONParser {


    private String cookie="";

    public String getResponse(String url)
    {
        Log.d("ALERTA", "URL: " + url);
        String resultado=null;
        DefaultHttpClient httpclient = new DefaultHttpClient();
        //httpclient.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        HttpGet getRequest = new HttpGet(url);
        getRequest.setHeader("Accept", "application/json");
        getRequest.setHeader("Accept-Encoding", "gzip"); //
        //getRequest.setHeader("Cookie", "JSESSIONID=" +cook+"=/");
        try {
            HttpResponse response = (HttpResponse) httpclient.execute(getRequest);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                Header contentEncoding = response.getFirstHeader("Content-Encoding");

                if (contentEncoding != null && contentEncoding.getValue().equalsIgnoreCase("gzip")) {
                    instream = new GZIPInputStream(instream);
                }
                String result = readStream(instream);
                instream.close();
                resultado=result;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return e.toString();
        }
        return resultado;
    }


    public String getResponse(String url, String cook)
    //public  String getResponse(String url)
     {

        String resultado=null;
        DefaultHttpClient httpclient = new DefaultHttpClient();
        httpclient.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        HttpGet getRequest = new HttpGet(url);
        getRequest.setHeader("Accept", "application/json");
        // Use GZIP encoding
        getRequest.setHeader("Accept-Encoding", "gzip"); //
        getRequest.setHeader("Cookie", "JSESSIONID="+cook+"=/");
        //getRequest.setHeader("Set-Cookie", "");
        //

        String JSONID =null;
        try {

            HttpResponse response = (HttpResponse) httpclient.execute(getRequest);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                Header contentEncoding = response
                        .getFirstHeader("Content-Encoding");
                if (contentEncoding != null
                        && contentEncoding.getValue().equalsIgnoreCase("gzip")) {
                    instream = new GZIPInputStream(instream);
                }
                //Header header=
                //cookie=	response.getLastHeader("Set-Cookie").toString();


                //HeaderElement[] headerlements=header.getElements();
                //JSONID = headerlements[0].getValue();
                //convert content stream to a String
                String result = readStream(instream);
                instream.close();
                resultado=result;

                // Log.i("JSON", result);
            }
        } catch (Exception e) {
            resultado=null;
            e.printStackTrace();
            return e.toString();
        }

        return resultado;
     }

    public String postResponse(String url, String cook)
     {

        String resultado=null;
        DefaultHttpClient httpclient = new DefaultHttpClient();
        httpclient.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        HttpPost getRequest = new HttpPost(url);
        getRequest.setHeader("Accept", "application/json");
        // Use GZIP encoding
        getRequest.setHeader("Accept-Encoding", "gzip"); //
        getRequest.setHeader("Cookie", "JSESSIONID="+cook+"=/");
        //getRequest.setHeader("Set-Cookie", "");
        //

        String JSONID =null;
        try {

            HttpResponse response = (HttpResponse) httpclient.execute(getRequest);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                Header contentEncoding = response
                        .getFirstHeader("Content-Encoding");
                if (contentEncoding != null
                        && contentEncoding.getValue().equalsIgnoreCase("gzip")) {
                    instream = new GZIPInputStream(instream);
                }
                //Header header=
                //cookie=	response.getLastHeader("Set-Cookie").toString();
                String codigo="";
                //codigo= response.getStatusLine().getStatusCode();
                codigo=response.getStatusLine().getReasonPhrase();

                //HeaderElement[] headerlements=header.getElements();
                //JSONID = headerlements[0].getValue();
                //convert content stream to a String
                String result = readStream(instream);
                instream.close();
                resultado=result;
                resultado=resultado+"|"+codigo;

                // Log.i("JSON", result);
            }
        } catch (Exception e) {
            resultado=null;
            e.printStackTrace();
            return e.toString();
        }

        return resultado;
     }


    public String getResponsePestillos(String url, String cook)
    //public  String getResponse(String url)
     {

        String resultado=null;
        DefaultHttpClient httpclient = new DefaultHttpClient();
        httpclient.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        HttpGet getRequest = new HttpGet(url);
        getRequest.setHeader("Accept", "application/json");
        // Use GZIP encoding
        getRequest.setHeader("Accept-Encoding", "gzip"); //
        getRequest.setHeader("Cookie", "JSESSIONID="+cook+"=/");
        //getRequest.setHeader("Set-Cookie", "");
        //

        String JSONID =null;
        try {

            HttpResponse response = (HttpResponse) httpclient.execute(getRequest);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                Header contentEncoding = response
                        .getFirstHeader("Content-Encoding");
                if (contentEncoding != null
                        && contentEncoding.getValue().equalsIgnoreCase("gzip")) {
                    instream = new GZIPInputStream(instream);
                }
                //Header header=
                //cookie=	response.getLastHeader("Set-Cookie").toString();


                //HeaderElement[] headerlements=header.getElements();
                //JSONID = headerlements[0].getValue();
                //convert content stream to a String
                String result = readStream(instream);
                instream.close();
                resultado=result;

                // Log.i("JSON", result);
                //resultado=	response.getLastHeader().toString();
                resultado=response.getStatusLine().toString();
                //resultado=response.getStatusLine().toString()+":"+result;
            }
        } catch (Exception e) {
            resultado=null;
            e.printStackTrace();
            return e.toString();
        }

        return resultado;
     }


    public String getCookie(String url)
     {

        String resultado="";
        DefaultHttpClient httpclient = new DefaultHttpClient();
        httpclient.getParams().setParameter(ClientPNames.COOKIE_POLICY, CookiePolicy.RFC_2109);
        HttpPost getRequest = new HttpPost(url);
        getRequest.setHeader("Accept", "application/json");
        // Use GZIP encoding
        getRequest.setHeader("Accept-Encoding", "gzip"); //
        //getRequest.setHeader("Cookie", "PHPSESSID=lc89a2uu0rj6t2p219gc2cq4i2; path=/");
        getRequest.setHeader("Cookie", "");
        //
        HttpResponse response =null;
        String JSONID =null;
        try {

             response = (HttpResponse) httpclient.execute(getRequest);
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                InputStream instream = entity.getContent();
                Header contentEncoding = response
                        .getFirstHeader("Content-Encoding");
                if (contentEncoding != null
                        && contentEncoding.getValue().equalsIgnoreCase("gzip")) {
                    instream = new GZIPInputStream(instream);
                }
                //Header header=

                int codigo_login=0;
                codigo_login= response.getStatusLine().getStatusCode();

                if(codigo_login==200)
                {
                    cookie=	response.getLastHeader("Set-Cookie").toString();
                    cookie=cookie+":"+ String.valueOf(codigo_login);
                }
                else
                {
                    cookie="a:b=c;d=e:"+ String.valueOf(codigo_login);
                }



                //HeaderElement[] headerlements=header.getElements();
                //JSONID = headerlements[0].getValue();
                //convert content stream to a String
                String result = readStream(instream);
                instream.close();
                resultado=result;

                // Log.i("JSON", result);
            }
        } catch (Exception e) {
            resultado=null;
            e.printStackTrace();
            return e.toString();
        }


        return cookie;
     }



private static String readStream(InputStream is) {
    BufferedReader reader = new BufferedReader(new InputStreamReader(is));
    StringBuilder sb = new StringBuilder();

    String line = null;
    try {
        while ((line = reader.readLine()) != null) {
            sb.append(line + "\n");
        }
    } catch (IOException e) {
        e.printStackTrace();
    } finally {
        try {
            is.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    return sb.toString();


}
}
	
	
	
	

