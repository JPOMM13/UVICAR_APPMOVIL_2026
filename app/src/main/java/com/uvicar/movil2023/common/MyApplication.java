package com.uvicar.movil2023.common;

import android.app.Application;

public class MyApplication extends Application {
	
	
	private static String username;
	private static String password;
	
	@Override
	public void onCreate() {
	    super.onCreate();
	    username="";
	    password="";
	}
	
	public static String getJSESSIONID () {
	    return username;
	}
	
	public static void setJSESSIONID (String username) {
		MyApplication.username = username;
	}
	
	


}
