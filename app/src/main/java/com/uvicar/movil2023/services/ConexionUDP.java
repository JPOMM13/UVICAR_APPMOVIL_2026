package com.uvicar.movil2023.services;

import android.content.Context;
import android.location.Location;
import android.util.Log;

import com.uvicar.movil2023.common.Common;
import com.uvicar.movil2023.common.Protocol;
import com.uvicar.movil2023.model.UbicacionVO;
import com.uvicar.movil2023.persistance.UbicacionHelper;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.List;

public class ConexionUDP implements Runnable {
	private static final String TAG = "ConexionUDP";
	Location loc2;
	int razonTransmision;
	int bateria;
	Context ctx;
	UbicacionHelper ubicacionHelper;
	String messageStr;
	int deviceID;
	float odometro;
	int idUsuPedido;
	public ConexionUDP(Location l, int razonTransmision, int bat, Context ctx, int deviceID, float odometro, int idUsuPedido) {
		Log.d(TAG, "Location: " + l);
		Log.d(TAG, "razonTransmision: " + razonTransmision);
		Log.d(TAG, "bat: " + bat);
		Log.d(TAG, "ctx: " + ctx);
		loc2 = l;
		this.razonTransmision=razonTransmision;
		bateria= bat;
		this.ctx=ctx;
		ubicacionHelper = new UbicacionHelper(ctx);
		this.deviceID = deviceID;
		this.odometro=odometro;
		this.idUsuPedido=idUsuPedido;
	}
	@Override
	public void run(){
		try{
			Log.d(TAG, "loc2: " + loc2);
			Log.d(TAG, "bateria: " + bateria);
			Log.d(TAG, "razonTransmision: " + razonTransmision);
			Log.d(TAG, "deviceID: " + deviceID);
			messageStr= Protocol.createLocationMessage(true, loc2, bateria, razonTransmision ,deviceID,odometro,idUsuPedido);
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
			List<UbicacionVO> lista = ubicacionHelper.obtenerUbicacion();
			if (lista.size()>0) {
				for (int i=0;i<lista.size();i++) {
					messageStr=lista.get(i).getMensaje();
					msg_length=messageStr.length();
					message = messageStr.getBytes();
					p = new DatagramPacket(message, msg_length,local,server_port);
					ubicacionHelper.borrarUbicacion(lista.get(i).getIdUbicacion());
					Common.DGSocket.send(p);
					//s.receive(p);
				}
			}
		}
		catch (SocketException e) {
			Log.e(TAG,"Error al Conectar", e);
			UbicacionVO vo= new UbicacionVO();
			vo.setMensaje(messageStr);
			ubicacionHelper.ingresarUbicacion(vo);
		}
		catch (IOException e) {
			Log.e(TAG,"Error al Conectar", e);
			UbicacionVO vo= new UbicacionVO();
			vo.setMensaje(messageStr);
			ubicacionHelper.ingresarUbicacion(vo);
		}
	}
}
