package com.uvicar.movil2023.common;

import android.app.NotificationManager;
import android.content.Context;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import androidx.core.app.NotificationCompat;

import com.uvicar.movil2023.R;

import java.net.DatagramSocket;

public class Common {
	public static String COOKIE;
	private static NotificationCompat.Builder mBuilder;
	public static final String SERVIDOR_WEB_SERVICE="http://190.119.213.58:2021";
	//public static final String SERVIDOR_WEB_SERVICE="http://192.168.1.119:1433";
	public static final String NOMBRE_PREFERENCIAS="uvi";
	public static final String SHARED_PREFERENCES_INICIADO="iniciado";
	public static String SERVIDORAGENTE = "190.119.213.58";
	//public static String SERVIDORAGENTE = "192.168.1.104";
	public static int PUERTOAGENTE = 241;
	//public static int PUERTOAGENTE = 8989;
	public static DatagramSocket DGSocket;
	public static int RAZON_NORMAL_DENTRO=44;
	public static int RAZON_NORMAL_FUERA=45;
	public static int RAZON_ESTOY_AFUERA=69;
	public static String ANT_LATITUD="anteriorLatitud";
	public static String ANT_LONGITUD="anteriorLongitud";
	public static String PREFERENCIAS_ID_USUARIO="codigo_usuario";
	public static String PREFERENCIAS_NOMBRE="nombre_usuario";
	public static String PREFERENCIAS_DIRECCION="direccion_usuario";
	public static String PREFERENCIAS_TELEFONO="telefono_usuario";
	public static String PREFERENCIAS_PERFIL="perfil_usuario";
	public static String PREFERENCIAS_EMAIL="email_usuario";
	public static String PREFERENCIAS_CODUNI="codUnidad_usuario";
	public static String PREFERENCIAS_GPS="nrogps_usuario";

	public static void Notifica(Context ctx, int id, String titulo, String texto)
	{
		/*NotificationManager mgr= (NotificationManager)ctx.getSystemService(Context.NOTIFICATION_SERVICE)	;
		mgr.cancelAll();
		Notification note=new Notification(R.drawable.ic_launcher, titulo, System.currentTimeMillis());
		note.defaults=Notification.DEFAULT_ALL;
		Intent in = new Intent(ctx,LoginActivity.class);		
		PendingIntent i=PendingIntent.getActivity(ctx, 0, in,	0);
		note.setLatestEventInfo(ctx, "Uvicar Ventas",texto,	i);
		note.flags |= Notification.FLAG_NO_CLEAR;
		mgr.notify(id, note);*/
		NotificationManager mgr=(NotificationManager)ctx.getSystemService(Context.NOTIFICATION_SERVICE)	;
		mBuilder = new NotificationCompat.Builder(ctx);
		mBuilder.setContentTitle("Uvicar Ventas")
				.setContentText(texto)
				.setSmallIcon(R.drawable.ic_launcher)
				.setOngoing(true);
		mgr.notify(id, mBuilder.build());
	}

	public static String getIdNumber(Context ctx){
		TelephonyManager telephonyManager = (TelephonyManager)ctx.getSystemService(Context.TELEPHONY_SERVICE);
		String rpta =telephonyManager.getDeviceId();
		if (rpta == null )
		{
			WifiManager wifiMan = (WifiManager) ctx.getSystemService(
					Context.WIFI_SERVICE);
			WifiInfo wifiInf = wifiMan.getConnectionInfo();
			rpta = wifiInf.getMacAddress();
			rpta = rpta.replace(":", "");
		}
		return rpta;
	}
}
