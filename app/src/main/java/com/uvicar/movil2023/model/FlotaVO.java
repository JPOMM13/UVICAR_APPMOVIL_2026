package com.uvicar.movil2023.model;

import com.google.android.gms.maps.model.LatLng;

import java.util.Date;

public class FlotaVO {
	private int orden;
	private int id;
	private String key;
	private String nombre;
	private Date fecha;
	private int hace;
	private LatLng ultimaPosicion;

	public FlotaVO(){
		id=-1;
		nombre="";
		fecha=null;
		hace =-1;
		orden =-1;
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

	public int getId(int id) {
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
	private void calcularHace()
	{
		hace=(int) ((new Date().getTime()-fecha.getTime())/1000/60) ;
	}
	public void setUltimaPosicion(LatLng ultimaPosicion) {
		this.ultimaPosicion = ultimaPosicion;
	}
}
