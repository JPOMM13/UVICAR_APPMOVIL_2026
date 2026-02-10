package com.uvicar.movil2023.services;

import android.content.Context;
import android.util.Log;

import com.uvicar.movil2023.common.Common;
import com.uvicar.movil2023.common.ProtocolID;
import com.uvicar.movil2023.model.UbicacionVO;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.SocketException;

public class ConexionUDPID implements Runnable {
	private static final String TAG = "ConexionUDPID";
	Context ctx;
	String messageStr;
	int deviceID;
	int idUsuPedido;
	public ConexionUDPID(Context ctx, int deviceID) {
		Log.d(TAG, "ctx: " + ctx);
		this.ctx=ctx;
		this.deviceID = deviceID;
	}
	@Override
	public void run(){
		try{
			Log.d(TAG, "deviceID: " + deviceID);
			messageStr= ProtocolID.createLocationMessageID(deviceID);
			int server_port = Common.PUERTOAGENTE;
			InetAddress local = InetAddress.getByName(Common.SERVIDORAGENTE);
			Log.d(TAG, "messageStr: " + messageStr);
			int msg_length=messageStr.length();
			byte[] message = messageStr.getBytes();
			Log.d(TAG, "local: " + local);
			Log.d(TAG, "puerto " + server_port);
			DatagramPacket p = new DatagramPacket(message, msg_length,local,server_port);
			//s.send(p);
			Common.DGSocket.send(p);
		}
		catch (SocketException e) {
			Log.e(TAG,"Error al Conectar", e);
			UbicacionVO vo= new UbicacionVO();
			vo.setMensaje(messageStr);
		}
		catch (IOException e) {
			Log.e(TAG,"Error al Conectar", e);
			UbicacionVO vo= new UbicacionVO();
			vo.setMensaje(messageStr);
		}
		catch (Exception e) {
			Log.e(TAG,"Error al Conectar", e);
		}
	}
}
