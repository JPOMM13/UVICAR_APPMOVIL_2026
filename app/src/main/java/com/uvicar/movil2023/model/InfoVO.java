package com.uvicar.movil2023.model;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

public class InfoVO {
	int rumbo;
	int velocidad;
	String referencia;
	String estadoEntrada;
	String estadoSalida;
	String estadoEntradaSalida;
	Double altura;
	
	
	public InfoVO(JSONObject obj)
	{
		try {
			rumbo= obj.getInt("rumbo");
			velocidad=obj.getInt("velocidad");
			referencia= obj.getString("referencia");
			estadoEntrada=obj.getString("estadoEntrada");
			estadoSalida=obj.getString("estadoSalida");
			estadoEntradaSalida=obj.getString("estadoEntradaSalida");
			altura = obj.getDouble("altura");
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
	
	public String getEstadoMotor() {
		/*String rpta;
		String unpadded =  hexaABinario(estadoEntrada); 
		String padded = "0000000000000000".substring(unpadded.length()) + unpadded;
		Log.d("Probando", estadoEntrada);
		Log.d("Probando", padded);
		rpta= padded.substring(8, 9);
		if(rpta.equalsIgnoreCase("1"))
			return "Encendido";
		else
			return "Apagado";*/
		char rpta='0';
		Log.d("Probando","Combiando Motor: "+ estadoEntradaSalida);
		int y = estadoEntradaSalida.length();
		for(int i=0;i<y;i++){
			if(i==5)
				rpta=estadoEntradaSalida.charAt(i);
		}
		//rpta= estadoEntradaSalida.substring(6,7);
		Log.d("Probando","rpta"+ rpta);
		if(rpta=='1')
			return "Encendido";
		else
			return "Apagado";
		
	}
	
	public String getInmovilizado() {
		char rpta='0';
		Log.d("Probando","Combiando Inmovilizado: "+ estadoEntradaSalida);
		int y = estadoEntradaSalida.length();
		for(int i=0;i<y;i++){
			if(i==12)
				rpta=estadoEntradaSalida.charAt(i);
		}
		//rpta= estadoEntradaSalida.substring(6,7);
		Log.d("Probando","rpta"+ rpta);
		if(rpta=='1')
			return "Inmovilizado";
		else
			return "Movilizado";
		/*String rpta;
		String unpadded =  hexaABinario(estadoSalida);
		String padded = "0000000000000000".substring(unpadded.length()) + unpadded;
		Log.d("Probando", estadoEntrada);
		Log.d("Probando", padded);
		rpta= padded.substring(10, 11);
		if(rpta.equalsIgnoreCase("1"))
			return "Inmovilizado";
		else
			return "Movilizado";*/
	}

	public String getPestillos()
	{
		String rpta;
		String unpadded =  hexaABinario(estadoSalida);
		String padded = "0000000000000000".substring(unpadded.length()) + unpadded;
		
		Log.d("Probando", estadoEntrada);
		Log.d("Probando", padded);
		
		rpta= padded.substring(6,7);
		if(rpta.equalsIgnoreCase("1"))
			return "Abierto";
		else
			return "Cerrado";
	}

	
	private String hexaABinario(String hex)
	{
		int numHex = Integer.parseInt(hex, 16);
		String binary = Integer.toBinaryString(numHex);
		return binary;
	}

	public int getRumbo() {
		return rumbo;
	}
	public void setRumbo(int rumbo) {
		this.rumbo = rumbo;
	}
	public int getVelocidad() {
		return velocidad;
	}
	public void setVelocidad(int velocidad) {
		this.velocidad = velocidad;
	}
	public String getReferencia() {
		return referencia;
	}
	public void setReferencia(String referencia) {
		this.referencia = referencia;
	}
	public String getEstadoEntrada() {
		return estadoEntrada;
	}
	public void setEstadoEntrada(String estadoEntrada) {
		this.estadoEntrada = estadoEntrada;
	}
	public String getEstadoSalida() {
		return estadoSalida;
	}
	public void setEstadoSalida(String estadoSalida) {
		this.estadoSalida = estadoSalida;
	}
	public Double getAltura() {
		return altura;
	}
	public void setAltura(Double altura) {
		this.altura = altura;
	}
}
