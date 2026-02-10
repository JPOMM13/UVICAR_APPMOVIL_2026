package com.uvicar.movil2023.model;

import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class UnidadVO {
	private int orden;
	private int id;
	private String key;
	private String nombre;
	private Date fecha;
	private int hace;
	private LatLng ultimaPosicion;
	private List<LatLng> posiciones;
	private List<String> horasPosiciones;
	private String marcagps;
	private String cNroGps;

	public UnidadVO(){
		id=-1;
		nombre="";
		key="";
		fecha=null;
		hace =-1;
		posiciones = new ArrayList<LatLng>();
		horasPosiciones = new ArrayList<String>();
		orden =-1;
		marcagps="";
	}

	public LatLng getUltimaPosicion() {
		return ultimaPosicion;
	}

	public void setUltimaPosicion(LatLng ultimaPosicion) {
		this.ultimaPosicion = ultimaPosicion;
	}

	public List<String> getHorasPosiciones() {
		return horasPosiciones;
	}

	public void setHorasPosiciones(List<String> horasPosiciones) {
		this.horasPosiciones = horasPosiciones;
	}

	public int getOrden() {
		return orden;
	}

	public void setOrden(int orden) {
		this.orden = orden;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public Date getFecha() {
		return fecha;
	}

	public void setFecha(Date fecha) {
		this.fecha = fecha;
	}

	public int getHace() {
		calcularHace();
		return hace;
	}

	public void setHace(int hace) {
		this.hace = hace;
	}

	public List<LatLng> getPosiciones() {
		return posiciones;
	}

	public void setPosiciones(List<LatLng> posiciones) {
		this.posiciones = posiciones;
	}

	private void calcularHace()
	{
		hace=(int) ((new Date().getTime()-fecha.getTime())/1000/60) ;
	}

	public String getMarcagps() {return marcagps;}

	public void setMarcagps(String marcagps) {this.marcagps = marcagps;}

	public String getcNroGps() {
		return cNroGps;
	}

	public void setcNroGps(String cNroGps) {this.cNroGps = cNroGps;}


}
