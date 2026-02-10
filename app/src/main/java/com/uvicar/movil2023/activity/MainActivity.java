package com.uvicar.movil2023.activity;

import static java.lang.Thread.sleep;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;

import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMap.OnMarkerClickListener;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.LatLngBounds.Builder;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.nineoldandroids.animation.Animator;
import com.uvicar.movil2023.R;
import com.uvicar.movil2023.adapter.AdapterFlotas;
import com.uvicar.movil2023.adapter.AdapterUnidades;
import com.uvicar.movil2023.common.Common;
import com.uvicar.movil2023.common.JSONParser;
import com.uvicar.movil2023.model.FlotaVO;
import com.uvicar.movil2023.model.InfoVO;
import com.uvicar.movil2023.model.UnidadVO;
import com.uvicar.movil2023.services.ConexionUDPID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback,GoogleMap.OnMapClickListener, GoogleMap.OnMapLongClickListener {

	SharedPreferences prefs;
	String nombreUsuario;
	int seleccionado;
	int flagMasPuntos=0;
	Button botonMasPuntos;
	Button botonAntes;
	Button botonDespues;
	Button botonEnviarComando;
	Button botonInfo;
	EditText ingresar;
	EditText textBusqueda;
	LinearLayout containerListView;
	ScrollView containerInfo;
	TextView textViewVelocidad;
	TextView textViewMotor;
	TextView textViewMovilizado;
	TextView textViewPestillos;
	TextView textViewReferencia;
	Dialog dialogoComando;
	AlertDialog confirmacionDialog;
	int puntoSeleccionado = 0;
	long primerClick;
	boolean esPrimero;
	HashMap<Marker, UnidadVO> markerMap;
	HashMap<Marker, Integer> markerPuntos;
	List<Marker> puntosMarker;
	private List<UnidadVO> unidades;
	private List<FlotaVO> flotas;
	private List<InfoVO> info;
	ListView unidadesListView;
	GoogleMap mapa;
	NotificationCompat.Builder mBuilder;
	NotificationManager mgr;
	Context ctx;
	String nCodUniG;
	String codigos;
	String datos;
	String product[];
	String response1;
	private static final String TAG = "MAINACTIVITY";

	@Override
	public void onMapReady(@NonNull GoogleMap googleMap) {
		mapa = googleMap;
		this.mapa.setOnMapClickListener(this);
		this.mapa.setOnMapLongClickListener(this);
		Log.i(TAG, "Entro mapa 1");
		try{
			LatLng aqp = new LatLng(-9.785528, -74.904785);
			CameraPosition camPos = new CameraPosition.Builder().target(aqp).zoom(5).bearing(0).tilt(0).build();
			CameraUpdate camUpd3 = CameraUpdateFactory.newCameraPosition(camPos);
			mapa.animateCamera(camUpd3);
		}catch (Exception E){
			Log.i(TAG, E.toString());
		}
	}
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		Log.i(TAG, "ENTRO MAIN");
		setContentView(R.layout.activity_main);
		esPrimero = false;
		setTitle("");
		Intent intent=getIntent();
		Log.i(TAG,"INTENT: "+intent.toString());
		Bundle extras=intent.getExtras();
		Log.i(TAG,"EXTRAS: "+extras);
		if(extras!=null){
			String Dato = extras.getString("flag");
			Log.i(TAG,"DATO: "+Dato);
			if (Dato.compareToIgnoreCase("0")==0) {
				Log.i(TAG,"No hace nada");
			}else{
				mostrarEvento(Dato);
				Log.i(TAG,"Entro flag");
			}
		}
		initServices();
		initWidgets();
		//actualizar5min();
		ctx=this;
		mgr=(NotificationManager)this.getSystemService(Context.NOTIFICATION_SERVICE);
		mBuilder = new NotificationCompat.Builder(this);
	}
	private void initMapa() {
		Log.i(TAG, "Entro init mapa");
		try{
			SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
			assert mapFragment != null;
			mapFragment.getMapAsync(this);
		}catch (Exception E){
			Log.i(TAG, E.toString());
		}
	}

	@Override
	public void onMapClick(@NonNull LatLng latLng) {
	}
	@Override
	public void onMapLongClick(@NonNull LatLng latLng) {
	}
	/*public class UDPClient1 extends AsyncTask<Void, Void, Void> {
		private static final String TAG = "UDPCLIENTE";
		String result;
		@Override
		protected Void doInBackground(Void... params) {
			byte[] mensaje = new byte[16];
			DatagramPacket dPacket= new DatagramPacket(mensaje,mensaje.length);
			while(true){
				try{
					Common.DGSocket.receive(dPacket);
					result= new String(dPacket.getData());
					Log.e(TAG,"result1: "+ result);
					valorFinal=result.split("-");
					razTra=valorFinal[0];
					CodUni=valorFinal[1];
					MatUni=valorFinal[2];
					result=result.substring(0,3);
					Log.e(TAG,"razTra"+ razTra);
					Log.e(TAG,"CodUni"+ CodUni);
					Log.e(TAG,"MatUni"+ MatUni);
					if(razTra.compareToIgnoreCase("217") == 0) {
						Log.e(TAG, "ENTRO: " + result);
						mBuilder.setContentTitle("UVICAR")
								.setContentText("La unidad "+MatUni+" registró evento de choque")
								.setSmallIcon(R.drawable.ic_launcher)
								.setVibrate(new long[]{1000, 1000, 1000, 1000, 1000})
								.setLights(Color.RED, 3000, 3000)
								.setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
								.setOngoing(false);

						mgr.notify(0, mBuilder.build());
						mBuilder.getNotification().flags |= Notification.FLAG_AUTO_CANCEL;
						mBuilder.setAutoCancel(true);

					}if(razTra.compareToIgnoreCase("214") == 0) {
						Log.e(TAG, "ENTRO: " + result);
						mBuilder.setContentTitle("UVICAR")
								.setContentText("La unidad "+MatUni+" registró evento de remolque")
								.setSmallIcon(R.drawable.ic_launcher)
								.setVibrate(new long[]{1000, 1000, 1000, 1000, 1000})
								.setLights(Color.RED, 3000, 3000)
								.setSound(Settings.System.DEFAULT_NOTIFICATION_URI)
								.setOngoing(false);
						mgr.notify(0, mBuilder.build());
						mBuilder.getNotification().flags |= Notification.FLAG_AUTO_CANCEL;
						mBuilder.setAutoCancel(true);
					}
					notIntent = new Intent(MainActivity.this, MainActivity.class);
					notIntent.setAction(CodUni);
					notIntent.putExtra("flag", CodUni);
					contIntent = PendingIntent.getActivity(MainActivity.this, 0, notIntent, PendingIntent.FLAG_UPDATE_CURRENT);
					mBuilder.setContentIntent(contIntent);
				}catch (Exception e){
					Log.e(TAG, e.toString());
				}
			}
		}
	}*/
	public void mostrarEvento(String CodUni){
		nCodUniG=CodUni;
		//Leo los datos de la unidad
		new Thread(new Runnable() {
			@Override
			public void run() {
				sincronizarDatosUnidad(nCodUniG);
				runOnUiThread(new Runnable() {
					public void run() {
						mostrarDatosUnidad();
					}
				});
			}
		}).start();
	}
	public void mostrarDatosUnidad(){
		try {
			Log.d("INFO", "response1: "+response1);
			JSONArray jsonArray1 = new JSONArray(response1);
			Log.d("INFO", "jsonArray1.length(): "+jsonArray1.length());
			for (int i = 0; i < jsonArray1.length(); i++) {
				JSONObject jsonObject = jsonArray1.getJSONObject(i);
				codigos=jsonObject.getString("codigo");
				datos=jsonObject.getString("placa");
				product=datos.split("\\|");
				//Log.d("INFO", "codigos: " + codigos);
				//Log.d("INFO", "Nombre: " + product[0]);
				//Log.d("INFO", "Lat: " + product[1]);
				//Log.d("INFO", "Long: " + product[2]);
				//Log.d("INFO", "Fecha: " + product[3]);
			}
			UnidadVO vo= new UnidadVO();
			vo.setId(Integer.parseInt(nCodUniG));
			Log.d("INFO","ID: "+ nCodUniG);
			LatLng posicion=new LatLng( Double.parseDouble(product[1]), Double.parseDouble(product[2]));
			DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			try {
				Date result = df.parse(product[3]);
				Log.d("INFO", "Fecha: " + result);
				vo.setFecha(result);
			} catch (ParseException e) {
				e.printStackTrace();
			}
			vo.setNombre(product[0]);
			vo.setUltimaPosicion(posicion);
			mapa.setOnMarkerClickListener(null);
			mapa.clear();
			mapa.setPadding(0, 0, 0, 0);
			Marker markerAgregado = mapa.addMarker(new MarkerOptions()
					.position(vo.getUltimaPosicion()).icon(obtenerIcono(vo))
					.anchor(0.5f, 1));
			Log.d(TAG, "10");
			CameraUpdate location = CameraUpdateFactory.newLatLngZoom(posicion, 18);
			mapa.animateCamera(location);
			unidades.clear();
			Log.d("INFO", "ASGINA LAS UNIDADES ");
			unidades.add(vo);
			aparecer(botonInfo);
			//mgr.cancelAll();
			//mBuilder
			//mgr.flags |= Notification.FLAG_AUTO_CANCEL;
			markerMap.put(markerAgregado, vo);
		} catch (JSONException e) {
			Log.d(TAG,e.toString());
			runOnUiThread(new Runnable() {
				public void run() {
					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
					alertDialogBuilder.setTitle("Error en el webService");
					alertDialogBuilder.setMessage("Hubo un error al conectar al Servidor, revise que este conectado a la red correcta.")
							.setCancelable(false)
							.setNegativeButton("OK", new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog, int id) {
									dialog.cancel();
								}
							});
					AlertDialog alertDialog = alertDialogBuilder.create();
					alertDialog.show();
				}
			});
		} catch (Exception e) {
			Log.d(TAG, "ERROR 5 " + e.toString());
		}
	}
	public void sincronizarDatosUnidad(String CodUni){
		Log.d("Lista", "UNIDAD: "+ CodUni);
		try {
			JSONParser jsonparser1 = new JSONParser();
			response1 = jsonparser1.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/listardatosUnidades/"+CodUni );
			Log.d(TAG, "URL: " + Common.SERVIDOR_WEB_SERVICE  + "/WebServiceUvicar/listardatosUnidades/"+CodUni);
			Log.d(TAG, "response1: " + response1);
		} catch (Exception e) {
			AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
			alertDialogBuilder.setTitle("El servidor no esta activo");
			alertDialogBuilder.setMessage("Hubo un error al conectar al Servidor, revise que este conectado a la red correcta.")
					.setCancelable(false)
					.setNegativeButton("OK", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int id) {
							dialog.cancel();
						}
					});
			AlertDialog alertDialog = alertDialogBuilder.create();
			alertDialog.show();
		}
	}
	public void actualizar5min() {
		Log.i(TAG,"ENTRO actualizar5min");
		new Thread(new Runnable() {
			public void run() {
				while (true) {
					Log.i(TAG,"ENTRO actualizar5min");
					//Log.i(TAG, "This'll run");
					enviarTrama();
				}
			}
		}).start();
	}
	/*public void obtenerUbicacion(){
		try {
			LocationManager locationManager = (LocationManager)getSystemService(Context.LOCATION_SERVICE);
			Criteria criteria = new Criteria();
			location = locationManager.getLastKnownLocation(locationManager.getBestProvider(criteria, false));
			latitudemap = location.getLatitude();
			//Log.d(TAG,"latitudemap"+ latitudemap);
		}catch(Exception e) {
			Log.d(TAG,"Exception 1 "+ e.toString());
			try {
				ub = new Ubicacion(this);
				location = ub.getLocation(this);
				latitudemap = location.getLatitude();
				//Log.d(TAG,"latitudemap"+ latitudemap);
			}catch (Exception ee){
				Log.d(TAG,"Exception 2 "+ ee.toString());
			}
		}
	}*/
	public void enviarTrama(){
		try {
			try {
				Log.i(TAG,"enviarTrama");
				//Thread.sleep(90000);
				sleep(120 *1000);

				runOnUiThread(new Runnable() {
					public void run() {
						//obtenerUbicacion();
						Log.i(TAG,"enviarTrama ENVIO");
						try {
							Log.d(TAG, "ENVIO");
							String deviceID=prefs.getString(Common.PREFERENCIAS_ID_USUARIO, "-1");
							//Log.d(TAG, Double.toString(location.getLatitude()));
							//Log.d(TAG, Integer.toString(Common.RAZON_NORMAL_DENTRO));
							//Log.d(TAG, deviceID);
							//new Thread(new ConexionUDP(location, Common.RAZON_NORMAL_DENTRO, 1, ctx,Integer.parseInt(deviceID),1,1)).start();
							new Thread(new ConexionUDPID(ctx, Integer.parseInt(deviceID))).start();
						} catch (Exception e) {
							Log.d(TAG, e.toString());
						}
					}
				});
			} catch (InterruptedException e) {
				Log.d(TAG, e.toString());
			}
		} catch (Exception e) {
			Log.d(TAG, e.toString());
		}
	}
	@SuppressLint("NewApi")
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.main, menu);
		//if (Build.VERSION.SDK_INT > Build.VERSION_CODES.ICE_CREAM_SANDWICH)
	//		getActionBar().setIcon(R.drawable.uvicar);
		return true;
	}
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {

		switch (item.getItemId()) {
		case R.id.menu_refresh:
			// TODO: Sincronizar
			actualizar();
			return true;
		case R.id.menu_all:
			mostrarTodos();
			return true;
		case R.id.menu_search:
			if (containerListView.getVisibility() == View.VISIBLE) {
				esconderContainerLista();
			} else {
				cargasFlotas();
				mostrarContainerLista();
			}
			return true;
		default:
			return super.onOptionsItemSelected(item);
		}
	}
	private void esconderContainerLista() {
		YoYo.with(Techniques.FadeOutLeft).duration(350)
			.withListener(new Animator.AnimatorListener() {
				@Override
				public void onAnimationStart(Animator animation) {
				}
				@Override
				public void onAnimationEnd(Animator animation) {
					containerListView.setVisibility(View.INVISIBLE);
				}
				@Override
				public void onAnimationCancel(Animator animation) {
					Toast.makeText(MainActivity.this, "canceled",
							Toast.LENGTH_SHORT).show();
				}
				@Override
				public void onAnimationRepeat(Animator animation) {

				}
			}).playOn(containerListView);
	}
	private void mostrarContainerLista() {
		YoYo.with(Techniques.FadeInLeft).duration(350)
			.withListener(new Animator.AnimatorListener() {
				@Override
				public void onAnimationStart(Animator animation) {
					containerListView.setVisibility(View.VISIBLE);
				}
				@Override
				public void onAnimationEnd(Animator animation) {
				}
				@Override
				public void onAnimationCancel(Animator animation) {
					Toast.makeText(MainActivity.this, "canceled",
							Toast.LENGTH_SHORT).show();
				}
				@Override
				public void onAnimationRepeat(Animator animation) {
				}
			}).playOn(containerListView);
	}
	public void actualizar() {
		final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Actualizar:", "Actualizando...", true);
		myPd_ring.setCancelable(false);
		new Thread(new Runnable() {
			@Override
			public void run() {
			obtenerunidadesDeWebService();
			ontenerflotasDeWebService();
			runOnUiThread(new Runnable() {
				public void run() {
				mostrarTodos();
				if (myPd_ring != null)
					if (myPd_ring.isShowing())
						myPd_ring.dismiss();
				}
			});
			}
		}).start();
	}
	private void initWidgets() {
		initTextBusqueda();
		containerListView = (LinearLayout) findViewById(R.id.containerListViewUnidades);
		containerInfo = (ScrollView) findViewById(R.id.containerInfo);
		botonMasPuntos = (Button) findViewById(R.id.buttonPuntos);
		botonAntes = (Button) findViewById(R.id.buttonAntes);
		botonDespues = (Button) findViewById(R.id.buttonDespues);
		botonEnviarComando = (Button) findViewById(R.id.buttonComando);
		botonInfo = (Button) findViewById(R.id.buttonInfo);
		unidadesListView = (ListView) findViewById(R.id.listViewUnidades);
		Log.d("WIDGETS", "1");
		textViewVelocidad = (TextView) findViewById(R.id.textViewVelocidad);
		textViewMotor = (TextView) findViewById(R.id.textViewMotor);
		textViewMovilizado = (TextView) findViewById(R.id.textViewMovilizado);
		textViewPestillos = (TextView) findViewById(R.id.textViewPestillos);
		textViewReferencia = (TextView) findViewById(R.id.textViewReferencia);
		Log.d("WIDGETS", "2");
		botonAntes.setText("<<");
		botonDespues.setText(">>");
		Log.d("WIDGETS", "3");
		botonMasPuntos.setVisibility(View.INVISIBLE);
		botonAntes.setVisibility(View.INVISIBLE);
		botonDespues.setVisibility(View.INVISIBLE);
		botonEnviarComando.setVisibility(View.INVISIBLE);
		Log.d("WIDGETS", "4");
	}
	private void cargasFlotas() {
		AdapterFlotas adapter = new AdapterFlotas(flotas, this);
		unidadesListView.setAdapter(adapter);
		unidadesListView.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapter, View view, int position, long arg3) {
				FlotaVO vo = (FlotaVO) adapter.getItemAtPosition(position);
				//Toast.makeText(MainActivity.this,String.valueOf(vo.getId()),Toast.LENGTH_SHORT).show();
				int idFlota=vo.getId();
				Log.i(TAG, "vo.getId()::"+vo.getId());
				initListaUnidades(idFlota);
			}
		});
	}
	private void initListaUnidades(int idFlota) {
		obtenerunidadesFlotaDeWebService(idFlota);
		AdapterUnidades adapter = new AdapterUnidades(unidades, this);
		unidadesListView.setAdapter(adapter);
		unidadesListView.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> adapter, View view,
                                    int position, long arg3) {
				UnidadVO vo = (UnidadVO) adapter.getItemAtPosition(position);
				mostrarUnidad(vo);
				esconderContainerLista();
			}
		});
	}
	private void obtenerunidadesFlotaDeWebService(int idFlota) {
		unidades = new ArrayList<UnidadVO>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar c = Calendar.getInstance();
		Date d = c.getTime();
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE
				+ "/WebServiceUvicar/devolverunidadesporflotaultimatransmision"+ "/" + idFlota,
				Common.COOKIE);
		if (response.equalsIgnoreCase("expiro\n")) {
			cerrarAplicacion();
			return;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			for (int i = 0; i < jsonArray.length(); i++) {
				UnidadVO vo = new UnidadVO();
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				vo.setId(jsonObject.getInt("id"));
				vo.setNombre(jsonObject.getString("nombre"));
				Date result = df.parse(jsonObject.getString("fecha"));
				vo.setFecha(result);
				vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
				vo.setUltimaPosicion(new LatLng(jsonObject.getDouble("latitud"), jsonObject.getDouble("longitud")));
				vo.setKey(jsonObject.getString("key"));
				vo.setOrden(i);
				vo.setMarcagps(jsonObject.getString("marcaGPS"));
				vo.setcNroGps(jsonObject.getString("cNroGps"));
				unidades.add(vo);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void mostrarUnidad(final UnidadVO vo) {
		//MUESTRA EL DETALLE DE LA UNIDAD EN EL MARKER
	    //Log.d("MOSTRARUNIDAD","LLEGO MOSTRAR UNA UNIDAD");
	    hideKeyboard();
		Log.d("Lista", "+Puntos Nombre: "+ vo.getNombre());
		Log.d("Lista", "+Puntos: "+ vo.getMarcagps());

		setTitle(vo.getNombre());
		textBusqueda.setText("");
		AdapterUnidades adaptersito = new AdapterUnidades(unidades,MainActivity.this);
		unidadesListView.setAdapter(adaptersito);
		seleccionado = vo.getOrden();
		Log.d("Lista", "seleccionado: "+ seleccionado);
		puntoSeleccionado = 0;
		if (botonMasPuntos.getVisibility() == View.INVISIBLE) {
			aparecer(botonMasPuntos);
		}
		if (botonEnviarComando.getVisibility() == View.INVISIBLE) {
			aparecer(botonEnviarComando);
		}
		if (botonInfo.getVisibility() == View.INVISIBLE) {
			aparecer(botonInfo);
		}
		Log.d("Lista", "vo.getPosiciones(): "+ vo.getPosiciones());
		Log.d("Lista", "vo.getPosiciones().size(): "+ vo.getPosiciones().size());
		if (vo.getPosiciones().size() > 0) {
			if (botonAntes.getVisibility() == View.INVISIBLE) {
				aparecer(botonAntes);
				aparecer(botonDespues);
			}
		} else {
			desaparecer(botonAntes);
			desaparecer(botonDespues);
		}
		markerMap = new HashMap<Marker, UnidadVO>();
		markerPuntos = new HashMap<Marker, Integer>();
		puntosMarker = new ArrayList<Marker>();
		mapa.setOnMarkerClickListener(null);
		mapa.clear();
		mapa.setPadding(0, 0, 0, 0);
		Marker markerAgregado = mapa.addMarker(new MarkerOptions()
				.position(vo.getUltimaPosicion()).icon(obtenerIcono(vo))
				.anchor(0.5f, 1));
		markerMap.put(markerAgregado, vo);
		PolylineOptions lineas = new PolylineOptions();
		lineas.add(vo.getUltimaPosicion());
		lineas.width(8);
		lineas.color(Color.RED);
		Builder builder = LatLngBounds.builder();
		builder.include(vo.getUltimaPosicion());
		//Toast toast1=Toast.makeText(getApplicationContext(),String.valueOf(vo.getPosiciones().size()), Toast.LENGTH_SHORT);
	    //toast1.show();
		Integer cantidadMensajes=0;
		Log.d("Lista", "flagMasPuntos: "+ flagMasPuntos);
		if(flagMasPuntos==1){
			cantidadMensajes=vo.getPosiciones().size();
			flagMasPuntos=0;
		}else{
			cantidadMensajes=0;
		}
		for (int i = 0; i < cantidadMensajes; i++) {
			builder.include(vo.getPosiciones().get(i));
			//Log.d("Lista", "vo.getPosiciones().get(i): "+ vo.getPosiciones().get(i));
			lineas.add(vo.getPosiciones().get(i));
			Marker markerPunto = mapa.addMarker(new MarkerOptions()
					.position(vo.getPosiciones().get(i))
					.icon(obtenerIconoPunto(vo.getPosiciones().get(i)))
					.anchor(0.5f, 1).title(vo.getHorasPosiciones().get(i)));
			markerPuntos.put(markerPunto, i);
			puntosMarker.add(markerPunto);
		}
		mapa.addPolyline(lineas);
		if (vo.getPosiciones().size() - 1 > 0) {
			LatLngBounds bounds = builder.build();
			Display display = getWindowManager().getDefaultDisplay();
			int width = display.getWidth();
			int height = display.getHeight();
			int padding = (int) Math.floor(obtenerPX(70));
			CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngBounds(
					bounds, width, height, padding);
			mapa.moveCamera(cameraUpdate);
			// mapa.animateCamera( CameraUpdateFactory.zoomTo(
			// mapa.getCameraPosition().zoom-1) );
		} else {
			CameraPosition camPos = new CameraPosition.Builder()
					.target(vo.getUltimaPosicion()) // Centramos el mapa en
					.zoom(17) // Establecemos el zoom en 19
					.bearing(0) // Establecemos la orientaci�n con el noreste arriba
					.tilt(0) // Bajamos el punto de vista de la c�mara 70 grados
					.build();
			CameraUpdate camUpd3 = CameraUpdateFactory.newCameraPosition(camPos);
			mapa.animateCamera(camUpd3);
		}
	}
	private void initLista() {
		AdapterUnidades adapter = new AdapterUnidades(unidades, this);
		unidadesListView.setAdapter(adapter);
		unidadesListView.setOnItemClickListener(new OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> adapter, View view,
                                    int position, long arg3) {
				UnidadVO vo = (UnidadVO) adapter.getItemAtPosition(position);
				//Toast.makeText(MainActivity.this,String.valueOf(vo.getId()),Toast.LENGTH_SHORT).show();
				mostrarUnidad(vo);
				esconderContainerLista();

			}
		});

	}
	private void initServices() {
		initMapa();
		prefs = this.getSharedPreferences(Common.NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
		nombreUsuario = "Joselo";
		final ProgressDialog myPd_ring = new ProgressDialog(MainActivity.this);
		myPd_ring.setTitle("Actualizando.");
		myPd_ring.setMessage("Actualizando ubicación de Unidades");
		myPd_ring.setProgressStyle(ProgressDialog.STYLE_SPINNER);
		myPd_ring.setProgress(0);
		myPd_ring.setMax(20);
		myPd_ring.show();
		Log.i(TAG, "Entro init services");
		// ProgressDialog.show(MainActivity.this, "Espere:", "Conectando...",
		// true);
		myPd_ring.setCancelable(false);
		if (myPd_ring != null)
			if (myPd_ring.isShowing())
				myPd_ring.dismiss();
		myPd_ring.show();
		new Thread(new Runnable() {
			@Override
			public void run() {
				// crearunidadesDePrueba();
				// cargarNombre();
				obtenerunidadesDeWebService();
				ontenerflotasDeWebService();
				runOnUiThread(new Runnable() {
					public void run() {
						initLista();
						// mostrarTodos();
						if (myPd_ring != null)
							if (myPd_ring.isShowing())
								myPd_ring.dismiss();
					}
				});
			}

			
		}).start();
	}
	private void ontenerflotasDeWebService() {
		flotas = new ArrayList<FlotaVO>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar c = Calendar.getInstance();
		Date d = c.getTime();
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/devolverflotas", Common.COOKIE);
		if (response.equalsIgnoreCase("expiro\n")) {
			cerrarAplicacion();
			return;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			for (int i = 0; i < jsonArray.length(); i++) {
				FlotaVO vo = new FlotaVO();
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				vo.setId(jsonObject.getInt("floId"));
				vo.setNombre(jsonObject.getString("floNombre"));
				vo.setKey(jsonObject.getString("key"));
				vo.setOrden(i);

				flotas.add(vo);
			}
		}  catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void info(View v) {
		if (containerInfo.getVisibility() == View.INVISIBLE) {
			final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Cargando Información:", "Cargando...", true);
			myPd_ring.setCancelable(false);
			new Thread(new Runnable() {
				@Override
				public void run() {
				obtenerInfo();
				runOnUiThread(new Runnable() {
					public void run() {
						if (info != null && info.size() > 0) {
							textViewVelocidad.setText(String.valueOf(info
									.get(0).getVelocidad()) + " Km/h");
							textViewMotor.setText(String.valueOf(info
									.get(0).getEstadoMotor()));
							textViewMovilizado.setText(String.valueOf(info
									.get(0).getInmovilizado()));
							textViewPestillos.setText(String.valueOf(info
									.get(0).getPestillos()));
							textViewReferencia.setText(String.valueOf(info
									.get(0).getReferencia()));
						} else {
							Toast.makeText(MainActivity.this,
									"Error al Cargar la Información.",
									Toast.LENGTH_LONG).show();
							textViewVelocidad.setText("");
							textViewMotor.setText("");
							textViewMovilizado.setText("");
							textViewPestillos.setText("");
							textViewReferencia.setText("");
						}
						if (myPd_ring != null)
							if (myPd_ring.isShowing())
								myPd_ring.dismiss();
						aparecer(containerInfo);

						}
				});
				}
			}).start();
		} else {
			desaparecer(containerInfo);
		}
	}
	private float obtenerPX(int dpi) {
		float px;
		Resources r = getResources();
		px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dpi, r.getDisplayMetrics());
		return px;
	}
	private void mostrarAlgunos(List<UnidadVO> filtrada) {

		if (filtrada != null) {
			setTitle("");
			botonMasPuntos.setVisibility(View.INVISIBLE);
			botonAntes.setVisibility(View.INVISIBLE);
			botonDespues.setVisibility(View.INVISIBLE);
			botonEnviarComando.setVisibility(View.INVISIBLE);
			botonInfo.setVisibility(View.INVISIBLE);
			mapa.clear();
			if (filtrada.size() < 300) {
				mapa.setOnMarkerClickListener(null);
				markerMap = new HashMap<Marker, UnidadVO>();
				markerPuntos = new HashMap<Marker, Integer>();
				Builder builder = LatLngBounds.builder();
				for (int i = 0; i < filtrada.size(); i++) {
					// filtrada.get(i).setOrden(i);
					if (!nombreUsuario.equalsIgnoreCase(filtrada.get(i).getNombre())) {
						Marker marker = mapa.addMarker(new MarkerOptions()
								.position(filtrada.get(i).getUltimaPosicion())
								.icon(obtenerIcono(filtrada.get(i)))
								.anchor(0.5f, 1));
						markerMap.put(marker, filtrada.get(i));
					}
					builder.include(filtrada.get(i).getUltimaPosicion());
				}
				if (filtrada.size() > 0) {
					LatLngBounds bounds = builder.build();
					Display display = getWindowManager().getDefaultDisplay();
					int width = display.getWidth();
					int height = display.getHeight();
					int padding = (int) Math.floor(obtenerPX(110));
					CameraUpdate cameraUpdate = CameraUpdateFactory
							.newLatLngBounds(bounds, width, height, padding);
					mapa.moveCamera(cameraUpdate);
					mapa.setPadding(padding, padding, 0, padding);
					mapa.animateCamera(CameraUpdateFactory.zoomTo(mapa.getCameraPosition().zoom - 1));
				}
				mapa.setOnMarkerClickListener(new OnMarkerClickListener() {
					public boolean onMarkerClick(Marker marker) {
						UnidadVO vo = markerMap.get(marker);
						mostrarUnidad(vo);
						esconderContainerLista();
						return false;
					}
				});
			} else {
			}
		} else {
			Intent intent = getIntent();
			startActivity(intent);
			finish();

		}
	}
	private void obtenerunidadesDeWebService() {
		unidades = new ArrayList<UnidadVO>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar c = Calendar.getInstance();
		Date d = c.getTime();
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/devolverunidadesultimatransmision", Common.COOKIE);
		if (response.equalsIgnoreCase("expiro\n")) {
			cerrarAplicacion();
			return;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			for (int i = 0; i < jsonArray.length(); i++) {
				UnidadVO vo = new UnidadVO();
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				vo.setId(jsonObject.getInt("id"));
				vo.setNombre(jsonObject.getString("nombre"));
				Date result = df.parse(jsonObject.getString("fecha"));
				vo.setFecha(result);
				//Log.d("INFO", "Fecha2: " + result);
				vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
				vo.setUltimaPosicion(new LatLng(jsonObject.getDouble("latitud"), jsonObject.getDouble("longitud")));
				vo.setKey(jsonObject.getString("key"));
				vo.setOrden(i);
				vo.setMarcagps(jsonObject.getString("marcaGPS"));
				vo.setcNroGps(jsonObject.getString("cNroGps"));
				unidades.add(vo);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void mandarComando(View v) {
			crearDialogoComando();
	}
	private void crearDialogoComando() {
		//Log.d("Lista", "Nombre: "+unidades.get(seleccionado).getNombre());
		//Log.d("Lista", "Marca: "+ unidades.get(seleccionado).getMarcagps());
		Log.d("Lista", "Marca del GPS: "+ unidades.get(seleccionado).getMarcagps());
		if(unidades.get(seleccionado).getMarcagps().compareTo("Ruptela")==0){
			final String comandos[] = { "Inmovilizar", "Movilizar", "Abrir Pestillos", "Cerrar Pestillos", "Reiniciar GPS" };
			final String claves[] = { "1080700", "1080701", "1080702", "1080703", "1080704" };
			Log.d("Lista","ENTRO RUPTELA");
			dialogoComando = new Dialog(this);
			dialogoComando.requestWindowFeature(Window.FEATURE_NO_TITLE);
			dialogoComando.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			dialogoComando.setCancelable(false);
			dialogoComando.setContentView(R.layout.dialogo_enviar_comando);
			// Selection of the spinner
			final Spinner comando = (Spinner) dialogoComando.findViewById(R.id.spinnerComando);
			// Application of the Array to the Spinner
			ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, comandos);
			spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			comando.setAdapter(spinnerArrayAdapter);
			Button aceptar = (Button) dialogoComando.findViewById(R.id.btnagrega);
			Button cancelar = (Button) dialogoComando.findViewById(R.id.btncancela);
			cancelar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					dialogoComando.dismiss();
				}
			});
			aceptar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					final int num = comando.getSelectedItemPosition();
					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
					alertDialogBuilder.setTitle("Envio de Comandos");
					alertDialogBuilder.setMessage("¿Desea enviar el comando de: " + comandos[num].toUpperCase() + " ? ")
							.setCancelable(false)
							.setPositiveButton("Aceptar",
									new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int id) {
											Log.d("Lista", "ENTRO SOLO PA RUPTELA: "+ unidades.get(seleccionado).getMarcagps());
											envioDeComandoWebServiceRuptela(claves[num]);
											dialog.dismiss();
										}
									})
							.setNegativeButton("Cancelar",
									new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog,
															int which) {
											dialog.cancel();
										}
									});
					confirmacionDialog = alertDialogBuilder.create();
					confirmacionDialog.show();
					dialogoComando.dismiss();
				}
			});
			dialogoComando.show();
		}else if(unidades.get(seleccionado).getMarcagps().compareTo("Suntech")==0){
			final String comandosSuntech[] = { "Inmovilizar", "Movilizar", "Reiniciar GPS" };
			final String clavesSuntech[] = { "102", "103", "-1" };
			Log.d("Lista","ENTRO SUNTECH");
			Log.d("Lista",comandosSuntech[0]);
			Log.d("Lista",comandosSuntech[1]);
			Log.d("Lista",comandosSuntech[2]);
			dialogoComando = new Dialog(this);
			dialogoComando.requestWindowFeature(Window.FEATURE_NO_TITLE);
			dialogoComando.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			dialogoComando.setCancelable(false);
			dialogoComando.setContentView(R.layout.dialogo_enviar_comando);

			// Selection of the spinner
			final Spinner comandoSuntech = (Spinner) dialogoComando.findViewById(R.id.spinnerComando);
			// Application of the Array to the Spinner
			ArrayAdapter<String> spinnerArrayAdapterSuntech = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, comandosSuntech);
			spinnerArrayAdapterSuntech.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			comandoSuntech.setAdapter(spinnerArrayAdapterSuntech);
			Button aceptar = (Button) dialogoComando.findViewById(R.id.btnagrega);
			Button cancelar = (Button) dialogoComando.findViewById(R.id.btncancela);
			cancelar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					dialogoComando.dismiss();
				}
			});
			aceptar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					final int num = comandoSuntech.getSelectedItemPosition();
					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
					alertDialogBuilder.setTitle("Envio de Comandos");
					alertDialogBuilder.setMessage("¿Desea enviar el comando de:   " + comandosSuntech[num].toUpperCase() + " ? ")
							.setCancelable(false)
							.setPositiveButton("Aceptar",
									new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int id) {
										Log.d("Lista", "MARCA: "+ unidades.get(seleccionado).getMarcagps());
										Log.d("Lista", "claves[num]: "+ clavesSuntech[num]);
										envioDeComandoWebServiceSuntech(clavesSuntech[num]);
										dialog.dismiss();
										}
									})
							.setNegativeButton("Cancelar",
									new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog,
															int which) {
											dialog.cancel();
										}
									});
					confirmacionDialog = alertDialogBuilder.create();
					confirmacionDialog.show();
					dialogoComando.dismiss();
				}
			});
			dialogoComando.show();
		}else if(unidades.get(seleccionado).getMarcagps().compareTo("Cellocator")==0){
			final String comandos[] = { "Inmovilizar", "Movilizar", "Abrir Pestillos", "Cerrar Pestillos", "Reiniciar GPS" };
			final String claves[] = { "21", "21", "29", "22", "-1" };
			Log.d("Lista","ENTRO CELLOCATOR");
			dialogoComando = new Dialog(this);
			dialogoComando.requestWindowFeature(Window.FEATURE_NO_TITLE);
			dialogoComando.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
			dialogoComando.setCancelable(false);
			dialogoComando.setContentView(R.layout.dialogo_enviar_comando);
			// Selection of the spinner
			final Spinner comando = (Spinner) dialogoComando.findViewById(R.id.spinnerComando);
			// Application of the Array to the Spinner
			ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, comandos);
			spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
			comando.setAdapter(spinnerArrayAdapter);
			Button aceptar = (Button) dialogoComando.findViewById(R.id.btnagrega);
			Button cancelar = (Button) dialogoComando.findViewById(R.id.btncancela);
			cancelar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					dialogoComando.dismiss();
				}
			});
			aceptar.setOnClickListener(new OnClickListener() {
				public void onClick(View v) {
					final int num = comando.getSelectedItemPosition();
					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
					alertDialogBuilder.setTitle("Envio de Comandos");
					alertDialogBuilder.setMessage("¿Desea enviar el comando de: " + comandos[num].toUpperCase() + " ? ")
							.setCancelable(false)
							.setPositiveButton("Aceptar",
									new DialogInterface.OnClickListener() {
										public void onClick(DialogInterface dialog, int id) {
											Log.d("Lista", "ENTRO SOLO PA CELLOCATOR: "+ unidades.get(seleccionado).getMarcagps());
											envioDeComandoWebServiceCellocator(claves[num],comandos[num]);
											dialog.dismiss();
										}
									})
							.setNegativeButton("Cancelar",
									new DialogInterface.OnClickListener() {
										@Override
										public void onClick(DialogInterface dialog,
															int which) {
											dialog.cancel();
										}
									});
					confirmacionDialog = alertDialogBuilder.create();
					confirmacionDialog.show();
					dialogoComando.dismiss();
				}
			});
			dialogoComando.show();
		}
	}
	String ResultadoRuptela="";
	private void envioDeComandoWebServiceRuptela (final String key) {
		final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Enviar Comando:", "Enviando...", true);
		myPd_ring.setCancelable(false);
		Log.d("Lista", "key: "+key);
		Log.d("Lista", "Nombre: "+unidades.get(seleccionado).getNombre());
		Log.d("Lista", "Marca: "+ unidades.get(seleccionado).getMarcagps());
		Log.d("Lista", "NroGps: "+ unidades.get(seleccionado).getcNroGps());
		final String Marca=unidades.get(seleccionado).getMarcagps();
		final String NroGps=unidades.get(seleccionado).getcNroGps();
		new Thread(new Runnable() {
			@Override
			public void run() {
				/*"Ruptela", "RU861359039094204", "command", "22", "ACTIVO"
				Comandos:
				Reinicio: -1
				Inmovilizacion: 22 y ACTIVO
				Movilizacion: 22 e INACTIVO
				Cierre Pestillos: 29 y ACTIVO
				Apertura Pestillos: 29 e INACTIVO
				http://190.119.213.58:2021/GPSServerRMI/enviocomando/".$marGps."/".$nroGps."/".$pinCom."/".$flag*/
				JSONParser jsonparser2 = new JSONParser();
				try{
					if(key.compareTo("1080700")==0) {//Inmovilizar
						Log.d("Lista", "Inmovilizar");
						Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/22/1" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/22/1" );
					}else if(key.compareTo("1080701")==0){//Movilizar
						Log.d("Lista", "Movilizar");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString()+ "/" +   NroGps.toString() + "/22/0" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +   NroGps.toString() + "/22/0" );
					}else if(key.compareTo("1080702")==0){//Abrir Pestillos
						Log.d("Lista", "Abrir Pestillos");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" +   NroGps.toString() + "/29/1" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/1" );
					}else if(key.compareTo("1080703")==0){//Cerrar Pestillos
						Log.d("Lista", "Cerrar Pestillos");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString() + "/" +  NroGps.toString() + "/29/0" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/0" );
					}else if(key.compareTo("1080704")==0){//Reiniciar GPS
						Log.d("Lista", "Reiniciar GPS");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
					}
					/*if(key.compareTo("1080700")==0) {//Inmovilizar
						Log.d("Lista", "Inmovilizar");
						Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/" +Marca.toString()+ "/" + NroGps.toString() + "/22/1" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/"+ Marca.toString() + "/" +  NroGps.toString() + "/22/1" );
					}else if(key.compareTo("1080701")==0){//Movilizar
						Log.d("Lista", "Movilizar");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/" + Marca.toString()+ "/" +   NroGps.toString() + "/22/0" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/"+ Marca.toString() + "/" +   NroGps.toString() + "/22/0" );
					}else if(key.compareTo("1080702")==0){//Abrir Pestillos
						Log.d("Lista", "Abrir Pestillos");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/" +Marca.toString()+ "/" +   NroGps.toString() + "/29/1" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/1" );
					}else if(key.compareTo("1080703")==0){//Cerrar Pestillos
						Log.d("Lista", "Cerrar Pestillos");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/" + Marca.toString() + "/" +  NroGps.toString() + "/29/0" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/0" );
					}else if(key.compareTo("1080704")==0){//Reiniciar GPS
						Log.d("Lista", "Reiniciar GPS");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/" + Marca.toString() + "/" +   NroGps.toString() + "/-1/" );
						ResultadoRuptela=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/WebServiceUvicar/enviocomandoRuptela/"+ Marca.toString() + "/" +   NroGps.toString() + "/-1/" );
					}*/
					runOnUiThread(new Runnable() {
						public void run() {
							//if (myPd_ring != null)
								/*if (myPd_ring.isShowing())
									myPd_ring.dismiss();*/
							ResultadoRuptela=ResultadoRuptela.replaceAll("\\s","");
							Log.d("Lista", "Resultado: "+ ResultadoRuptela +"/");
							Log.d("Lista", "Resultado: "+ ResultadoRuptela +"/");
							Log.d("Lista", "Resultado1: "+ResultadoRuptela.equals("SUCCESS"));
							Log.d("Lista", "Resultado1: "+ResultadoRuptela.equalsIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado2: "+ResultadoRuptela.compareToIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado3: "+ResultadoRuptela.compareTo("SUCCESS"));
							if(ResultadoRuptela.compareToIgnoreCase("SUCCESS")==0){
								Toast.makeText(MainActivity.this, "Se envió el comando correctamente", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}else{
								Toast.makeText(MainActivity.this, "No se pudo enviar el Comando comuniquese con el CCMF al numero 080010380.", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}
						}
					});
					myPd_ring.dismiss();
				}catch (Exception e){
					Log.d("Lista", "Error: "+ e.toString());
				}
				/*JSONParser jsonparser2 = new JSONParser();
				Log.i("ALERTA", Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/enviarcomando/" + key + "/" + unidades.get(seleccionado).getId());
				String placas = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE
						+ "/WebServiceUvicar/enviarcomando/" + key
						+ "/" + unidades.get(seleccionado).getId(), Common.COOKIE);
				Log.i("ALERTA", placas);
				if (placas.equalsIgnoreCase("expiro\n")) {
					cerrarAplicacion();
					return;
				}
				//Log.d("Lista", "myPd_ring: "+ myPd_ring);
				if (placas.equalsIgnoreCase("NO\n")) {
					runOnUiThread(new Runnable() {
						public void run() {
							if (myPd_ring != null)
								if (myPd_ring.isShowing())
									myPd_ring.dismiss();
							Toast.makeText(MainActivity.this, "No se pudo enviar el Comando.", Toast.LENGTH_LONG).show();
						}
					});
				} else {
					runOnUiThread(new Runnable() {
						public void run() {
							if (myPd_ring != null)
								if (myPd_ring.isShowing())
									myPd_ring.dismiss();
							Toast.makeText(MainActivity.this, "Comando Enviado.", Toast.LENGTH_LONG).show();
						}
					});
				}
				Log.e("Server", placas);*/
			}
		}).start();
	}
	String ResultadoSuntech="";
	private void envioDeComandoWebServiceSuntech(final String key) {
		final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Enviar Comando:", "Enviando...", true);
		myPd_ring.setCancelable(false);
		Log.d("Lista", "key: "+key);
		Log.d("Lista", "Nombre: "+unidades.get(seleccionado).getNombre());
		Log.d("Lista", "Marca: "+ unidades.get(seleccionado).getMarcagps());
		Log.d("Lista", "NroGps: "+ unidades.get(seleccionado).getcNroGps());
		final String Marca=unidades.get(seleccionado).getMarcagps();
		final String NroGps=unidades.get(seleccionado).getcNroGps();
		new Thread(new Runnable() {
			@Override
			public void run() {
				//RESET:
				//serv.sendRequest("Suntech", "ST007519836", "command", "-1", "ACTIVO");
				//Inmovilizacion:
				//serv.sendRequest("Suntech", "ST007519836", "command", "102", "ACTIVO");
				//Movilizacion:
				//serv.sendRequest("Suntech", "ST007519836", "command", "102", "INACTIVO");
				JSONParser jsonparser2 = new JSONParser();
				try{
					if(key.compareTo("102")==0) {//Inmovilizar
						Log.d("Lista", "Inmovilizar");
						Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/22/1" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/22/1" );
					}else if(key.compareTo("103")==0){//Movilizar
						Log.d("Lista", "Movilizar");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString()+ "/" +   NroGps.toString() + "/22/0" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +   NroGps.toString() + "/22/0" );
					}else if(key.compareTo("-1")==0){//Reiniciar GPS
						Log.d("Lista", "Reiniciar GPS");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
					}
					runOnUiThread(new Runnable() {
						public void run() {
							//if (myPd_ring != null)
								/*if (myPd_ring.isShowing())
									myPd_ring.dismiss();*/
							ResultadoSuntech=ResultadoSuntech.replaceAll("\\s","");
							Log.d("Lista", "Resultado: "+ ResultadoSuntech +"/");
							Log.d("Lista", "Resultado: "+ ResultadoSuntech +"/");
							Log.d("Lista", "Resultado1: "+ResultadoSuntech.equals("SUCCESS"));
							Log.d("Lista", "Resultado1: "+ResultadoSuntech.equalsIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado2: "+ResultadoSuntech.compareToIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado3: "+ResultadoSuntech.compareTo("SUCCESS"));
							if(ResultadoSuntech.compareToIgnoreCase("SUCCESS")==0){
								Toast.makeText(MainActivity.this, "Se envió el comando correctamente", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}else{
								Toast.makeText(MainActivity.this, "No se pudo enviar el Comando comuniquese con el CCMF al numero 080010380.", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}
						}
					});
					myPd_ring.dismiss();
				}catch (Exception e){
					Log.d("Lista", "Error: "+ e.toString());
				}
			}
		}).start();
	}
	private void envioDeComandoWebServiceCellocator(final String key,final String comandos) {
		final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Enviar Comando:", "Enviando...", true);
		myPd_ring.setCancelable(false);
		Log.d("Lista", "key: "+key);
		Log.d("Lista", "comandos: "+comandos);
		Log.d("Lista", "Nombre: "+unidades.get(seleccionado).getNombre());
		Log.d("Lista", "Marca: "+ unidades.get(seleccionado).getMarcagps());
		Log.d("Lista", "NroGps: "+ unidades.get(seleccionado).getcNroGps());
		final String Marca=unidades.get(seleccionado).getMarcagps();
		final String NroGps=unidades.get(seleccionado).getcNroGps();
		new Thread(new Runnable() {
			@Override
			public void run() {
				//Reset:
				//ans = serv.sendRequest("cellocator", aGps[i], "command", "-1", "ACTIVO");
				//Inmovilizacion:
				//ans = serv.sendRequest("cellocator", aGps[i], "command", "21", "ACTIVO");
				//Movilizacion
				//	ans = serv.sendRequest("cellocator", aGps[i], "command", "21", "INACTIVO");
				//Apertura de pestillos
				//if(aGps.length() > 6)
				//	ans = serv.sendRequest("cellocator", aGps[i], "command", "29", "ACTIVO");
				//else
				//	ans = serv.sendRequest("cellocator", aGps[i], "command", "22", "ACTIVO");
				//Cierre de pestillos
				//if(aGps.length() > 6)
				//	ans = serv.sendRequest("cellocator", aGps[i], "command", "29", "INACTIVO");
				//else
				//	ans = serv.sendRequest("cellocator", aGps[i], "command", "22", "INACTIVO");
				JSONParser jsonparser2 = new JSONParser();
				try{
					if(key.compareTo("21")==0 && comandos.compareTo("Inmovilizar")==0) {//Inmovilizar
						Log.d("Lista", "Inmovilizar");
						Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/21/1" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/21/1" );
					}else if(key.compareTo("21")==0 && comandos.compareTo("Movilizar")==0){//Movilizar
						Log.d("Lista", "Movilizar");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString()+ "/" +   NroGps.toString() + "/21/0" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +   NroGps.toString() + "/21/0" );
					}else if(key.compareTo("29")==0 && comandos.compareTo("Abrir Pestillos")==0) {//Inmovilizar
						Log.d("Lista", "Abrir Pestillos");
						if(NroGps.length() > 6){
							Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/29/1" );
							ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/1" );
						}else{
							Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/22/1" );
							ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/22/1" );
						}
					}else if(key.compareTo("22")==0 && comandos.compareTo("Cerrar Pestillos")==0){//Movilizar
						Log.d("Lista", "Cerrar Pestillos");
						if(NroGps.length() > 6){
							Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/29/0" );
							ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/29/0" );
						}else{
							Log.i("Lista",Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" +Marca.toString()+ "/" + NroGps.toString() + "/22/0" );
							ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +  NroGps.toString() + "/22/0" );
						}
					}else if(key.compareTo("-1")==0  && comandos.compareTo("Reiniciar GPS")==0){//Reiniciar GPS
						Log.d("Lista", "Reiniciar GPS");
						Log.i("Lista", Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/" + Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
						ResultadoSuntech=jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE +"/GPSServerRMI/enviocomando/"+ Marca.toString() + "/" +   NroGps.toString() + "/-1/1" );
					}
					runOnUiThread(new Runnable() {
						public void run() {
							ResultadoSuntech=ResultadoSuntech.replaceAll("\\s","");
							Log.d("Lista", "Resultado: "+ ResultadoSuntech +"/");
							Log.d("Lista", "Resultado: "+ ResultadoSuntech +"/");
							Log.d("Lista", "Resultado1: "+ResultadoSuntech.equals("SUCCESS"));
							Log.d("Lista", "Resultado1: "+ResultadoSuntech.equalsIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado2: "+ResultadoSuntech.compareToIgnoreCase("SUCCESS"));
							Log.d("Lista", "Resultado3: "+ResultadoSuntech.compareTo("SUCCESS"));
							if(ResultadoSuntech.compareToIgnoreCase("SUCCESS")==0){
								Toast.makeText(MainActivity.this, "Se envió el comando correctamente", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}else{
								Toast.makeText(MainActivity.this, "No se pudo enviar el Comando comuniquese con el CCMF al numero 080010380.", Toast.LENGTH_LONG).show();
								myPd_ring.dismiss();
							}
						}
					});
					myPd_ring.dismiss();
				}catch (Exception e){
					Log.d("Lista", "Error: "+ e.toString());
				}
			}
		}).start();
	}
	@Override
	public void onSaveInstanceState(Bundle savedInstanceState) {
		if (dialogoComando != null) {
			if (dialogoComando.isShowing())
				dialogoComando.dismiss();
		}
		if (confirmacionDialog != null) {
			if (confirmacionDialog.isShowing())
				confirmacionDialog.dismiss();
		}

		super.onSaveInstanceState(savedInstanceState);
	}
	private void obtenerMasUbicacionesDeWebService(final UnidadVO vo) {
		Log.d("Lista", "ENTRO OBTENER MAS UBICACIONES: ");
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String fechaConsulta="";
		Date date2;
		long fecha=0L;
		DateFormat df2 = new SimpleDateFormat("yyyyMMddHHmmss");
		if (vo.getPosiciones().size() > 0) {
			Date result;
			try {
				result = df.parse(vo.getHorasPosiciones().get(
						vo.getHorasPosiciones().size() - 1));
				fecha = result.getTime();
				date2=new Date(fecha);
				fechaConsulta=df2.format(date2);
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			//fecha = vo.getFecha().getTime();
			date2=new Date(vo.getFecha().getTime());
			fechaConsulta=df2.format(date2);
		}
		//Log.d("Lista", "fechaConsulta: "+ vo.getId());
		//Log.d("Lista", "fechaConsulta: "+fechaConsulta);
		JSONParser jsonparser2 = new JSONParser();
		//Log.d("jsonparser2.getResponse", "jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE"
		//		+ "/WebServiceUvicar/masubicaciones/" + vo.getId() + "/"
		//		+ fechaConsulta);
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE
				+ "/WebServiceUvicar/masubicaciones/" + vo.getId() + "/"
				+ fechaConsulta, Common.COOKIE);
		if (response.equalsIgnoreCase("expiro\n")) {
			cerrarAplicacion();
			return;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				vo.getHorasPosiciones().add(jsonObject.getString("fecha"));
				vo.getPosiciones().add(
						new LatLng(jsonObject.getDouble("latitud"), jsonObject
								.getDouble("longitud")));
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void mostrarTodos() {
		setTitle("");
		desaparecer(botonMasPuntos);
		desaparecer(botonAntes);
		desaparecer(botonDespues);
		desaparecer(botonEnviarComando);
		desaparecer(botonInfo);
		desaparecer(containerInfo);

		mapa.clear();
		if (unidades.size() < 300) {

			mapa.setOnMarkerClickListener(null);

			markerMap = new HashMap<Marker, UnidadVO>();
			markerPuntos = new HashMap<Marker, Integer>();

			mapa.setPadding(0, 0, 0, 0);

			Builder builder = LatLngBounds.builder();

			for (int i = 0; i < unidades.size(); i++) {

				// unidades.get(i).setOrden(i);

				if (!nombreUsuario
						.equalsIgnoreCase(unidades.get(i).getNombre())) {
					Marker marker = mapa.addMarker(new MarkerOptions()
							.position(unidades.get(i).getUltimaPosicion())
							.icon(obtenerIcono(unidades.get(i)))
							.anchor(0.5f, 1));
					markerMap.put(marker, unidades.get(i));
				}

				builder.include(unidades.get(i).getUltimaPosicion());

			}

			if (unidades.size() > 0) {
				LatLngBounds bounds = builder.build();

				Display display = getWindowManager().getDefaultDisplay();

				int width = display.getWidth();
				int height = display.getHeight();

				int padding = (int) Math.floor(obtenerPX(70));
				CameraUpdate cameraUpdate = CameraUpdateFactory
						.newLatLngBounds(bounds, width, height, padding);
				mapa.moveCamera(cameraUpdate);
				// mapa.animateCamera( CameraUpdateFactory.zoomTo(
				// mapa.getCameraPosition().zoom-1) );

			}
			mapa.setOnMarkerClickListener(new OnMarkerClickListener() {
				public boolean onMarkerClick(Marker marker) {
					UnidadVO vo = markerMap.get(marker);
					mostrarUnidad(vo);
					esconderContainerLista();
					return false;
				}
			});
		} else {
		}
	}
	private void mostrarPosicion(LatLng pos) {
		int padding = (int) Math.floor(obtenerPX(110));
		mapa.setPadding(0, 0, padding, 0);
		CameraPosition camPos = new CameraPosition.Builder().target(pos).zoom(17).bearing(0).tilt(70).build();
		CameraUpdate camUpd3 = CameraUpdateFactory.newCameraPosition(camPos);
		mapa.animateCamera(camUpd3);
		for (int i = 0; i < unidades.get(seleccionado).getPosiciones().size(); i++) {
			if (puntoSeleccionado == i) {
				puntosMarker.get(i).showInfoWindow();
			} else {
				puntosMarker.get(i).hideInfoWindow();
			}
		}

	}
	private void obtenerInfo() {
		Log.d("INFO", "ENTRO OBTENER INFO");
		info = new ArrayList<InfoVO>();
		info.clear();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		final UnidadVO vo = unidades.get(seleccionado);
		//Log.d("INFO", "unidades: "+unidades.get(0));
		//Log.d("INFO", "seleccionado: "+seleccionado);
		//Log.d("INFO", "vo.getcNroGps(): "+vo.getcNroGps());
		//Log.d("INFO", "vo.getPosiciones(): "+vo.getPosiciones().size());
		//Log.d("INFO", "puntoSeleccionado: "+puntoSeleccionado);
		//Log.d("INFO", "vo.getFecha(): "+vo.getFecha());
		//Log.d("INFO", "vo.getFecha().getTime(): "+vo.getFecha().getTime());
		long fecha = 0L;
		String fechaConsulta="";
		Date date2;
		DateFormat df2 = new SimpleDateFormat("yyyyMMddHHmmss");
		if (puntoSeleccionado != vo.getPosiciones().size()) {
			Date result;
			try {
				result = df.parse(vo.getHorasPosiciones()
						.get(puntoSeleccionado));
				fecha = result.getTime();
				date2=new Date(fecha);
				fechaConsulta=df2.format(date2);
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			//fecha = vo.getFecha().getTime();
			date2=new Date(vo.getFecha().getTime());
			fechaConsulta=df2.format(date2);
			//Log.d("INFO", "df2.format(date2): "+df2.format(date2));
		}
		Log.d("INFO","ID: "+ vo.getId());
		Log.d("INFO", "fechaConsulta: "+fechaConsulta);
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE
				+ "/WebServiceUvicar/masinfo/" + vo.getId() + "/" + fechaConsulta,
				Common.COOKIE);
		Log.d("Probando", response);

		if (response.equalsIgnoreCase("expiro\n")) {
			cerrarAplicacion();
			return;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				info.add(new InfoVO(jsonObject));
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void antes(View v) {
		if (containerInfo.getVisibility() == View.VISIBLE)
			desaparecer(containerInfo);

		if (puntoSeleccionado + 1 > unidades.get(seleccionado).getPosiciones()
				.size())
			puntoSeleccionado = 0;
		else
			puntoSeleccionado++;
		if (unidades.get(seleccionado).getPosiciones().size() == puntoSeleccionado) {
			mostrarPosicion(unidades.get(seleccionado).getUltimaPosicion());
			YoYo.with(Techniques.Shake).duration(1000)
					.withListener(new Animator.AnimatorListener() {
						@Override
						public void onAnimationStart(Animator animation) {
						}
						@Override
						public void onAnimationEnd(Animator animation) {
							YoYo.with(Techniques.Shake)
									.duration(1000)
									.withListener(
											new Animator.AnimatorListener() {
												@Override
												public void onAnimationStart(
														Animator animation) {

												}
												@Override
												public void onAnimationEnd(
														Animator animation) {
													YoYo.with(Techniques.Shake)
															.duration(1000)
															.playOn(botonMasPuntos);
												}
												@Override
												public void onAnimationCancel(
														Animator animation) {
													Toast.makeText(
															MainActivity.this,
															"canceled",
															Toast.LENGTH_SHORT)
															.show();
												}
												@Override
												public void onAnimationRepeat(
														Animator animation) {

												}
											}).playOn(botonMasPuntos);
						}
						@Override
						public void onAnimationCancel(Animator animation) {
							Toast.makeText(MainActivity.this, "canceled",
									Toast.LENGTH_SHORT).show();
						}
						@Override
						public void onAnimationRepeat(Animator animation) {
						}
					}).playOn(botonMasPuntos);
		} else
			mostrarPosicion(unidades.get(seleccionado).getPosiciones().get(puntoSeleccionado));
	}
	public void despues(View v) {
		if (containerInfo.getVisibility() == View.VISIBLE)
			desaparecer(containerInfo);
		if (puntoSeleccionado - 1 >= 0)
			puntoSeleccionado--;
		else
			puntoSeleccionado = unidades.get(seleccionado).getPosiciones().size();
		if (unidades.get(seleccionado).getPosiciones().size() == puntoSeleccionado)
			mostrarPosicion(unidades.get(seleccionado).getUltimaPosicion());
		else
			mostrarPosicion(unidades.get(seleccionado).getPosiciones().get(puntoSeleccionado));
	}
	private void cargarMasPuntos(final UnidadVO vo) {
		flagMasPuntos=1;
		final ProgressDialog myPd_ring = ProgressDialog.show(MainActivity.this, "Espere:", "Conectando...", true);
		myPd_ring.setCancelable(false);
		new Thread(new Runnable() {
			@Override
			public void run() {
				// cargarMasPuntosDePrueba(vo);
				obtenerMasUbicacionesDeWebService(vo);
				runOnUiThread(new Runnable() {
					public void run() {
						mostrarUnidad(vo);
						if (myPd_ring != null)
							if (myPd_ring.isShowing())
								myPd_ring.dismiss();
					}
				});
			}
		}).start();
	}
	private void cargarMasPuntosDePrueba(UnidadVO vo) {

		for (int i = 0; i < 6; i++) {
			double randomNum1 = 0 + (Math.random() * 50) / 4000;
			double randomNum2 = 0 + (Math.random() * 50) / 4000;
			int randomNum3 = 0 + (int) (Math.random() * 4);

			switch (randomNum3) {
			case 0:
				vo.getPosiciones().add(
						new LatLng(-16.418297 + randomNum1, -71.548634
								+ randomNum2));
				break;
			case 1:
				vo.getPosiciones().add(
						new LatLng(-16.418297 - randomNum1, -71.548634
								+ randomNum2));
				break;
			case 2:
				vo.getPosiciones().add(
						new LatLng(-16.418297 + randomNum1, -71.548634
								- randomNum2));
				break;
			default:
				vo.getPosiciones().add(
						new LatLng(-16.418297 - randomNum1, -71.548634
								- randomNum2));
				break;
			}
			vo.getHorasPosiciones().add("2014-09-23 07:41");
		}
		mostrarUnidad(vo);
	}
	public void puntos(View v) {
		Log.d("LISTA","ENTRO PUNTOS: ");
		Log.d("LISTA","seleccionado: "+seleccionado);
		Log.d("LISTA","unidades.get(seleccionado): "+unidades.get(seleccionado).getNombre());
		Log.d("LISTA","unidades.get(seleccionado): "+unidades.get(seleccionado).getUltimaPosicion());
		cargarMasPuntos(unidades.get(seleccionado));
	}
	private BitmapDescriptor obtenerIconoPunto(LatLng pos) {
		Bitmap.Config conf = Bitmap.Config.ARGB_8888;
		Bitmap bmp = Bitmap.createBitmap(15, 15, conf);
		Canvas canvas1 = new Canvas(bmp);
		Paint color = new Paint();
		color.setColor(Color.parseColor("#D20000"));
		canvas1.drawRect(0, 0, 15, 15, color);
		return BitmapDescriptorFactory.fromBitmap(bmp);
	}
	@SuppressLint("NewApi")
	private Point obtenerTamanioPantalla() {
		int width = 0;
		int height = 0;
		Display display = getWindowManager().getDefaultDisplay();
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB_MR2) {
			width = display.getWidth();
			height = display.getHeight();
			Point size = new Point();
			size.set(width, height);
			return size;
			// only for android older than gingerbread
		} else {
			Point size = new Point();
			display.getSize(size);
			return size;
		}
	}
	private void aparecer(final View v) {
		YoYo.with(Techniques.FlipInX).duration(500).withListener(new Animator.AnimatorListener() {
		@Override
		public void onAnimationStart(Animator animation) {
			v.setVisibility(View.VISIBLE);
		}
		@Override
		public void onAnimationEnd(Animator animation) {
		}
		@Override
		public void onAnimationCancel(Animator animation) {
			Toast.makeText(MainActivity.this, "canceled", Toast.LENGTH_SHORT).show();
		}
		@Override
		public void onAnimationRepeat(Animator animation) {
		}
		}).playOn(v);
	}
	private void desaparecer(final View v) {
		YoYo.with(Techniques.FlipOutX).duration(500).withListener(new Animator.AnimatorListener() {
		@Override
		public void onAnimationStart(Animator animation) {
		}
		@Override
		public void onAnimationEnd(Animator animation) {
			v.setVisibility(View.INVISIBLE);
		}
		@Override
		public void onAnimationCancel(Animator animation) {
			Toast.makeText(MainActivity.this, "canceled", Toast.LENGTH_SHORT).show();
		}
		@Override
		public void onAnimationRepeat(Animator animation) {
		}
		}).playOn(v);
	}
	private BitmapDescriptor obtenerIcono(UnidadVO vo) {
		Point size = obtenerTamanioPantalla();
		int width = size.x;
		int height = size.y;
		int anchoBitmap = 0;
		int altoBitmap = 0;

		if (width < height) {
			anchoBitmap = width / 3;
			altoBitmap = height / 10;
		} else {
			anchoBitmap = height / 3;
			altoBitmap = width / 10;
		}
		Bitmap.Config conf = Bitmap.Config.ARGB_8888;
		// Bitmap bmp = Bitmap.createBitmap(220, 115, conf);
		Bitmap bmp = Bitmap.createBitmap(anchoBitmap, altoBitmap, conf);
		Canvas canvas1 = new Canvas(bmp);

		// paint defines the text color,
		// stroke width, size
		Paint color = new Paint();
		color.setTextSize(22);

		// canvas1.drawBitmap(BitmapFactory.decodeResource(getResources(),
		// R.drawable.flecha_azul), 85,75, color);

		BitmapFactory.Options optflech = new BitmapFactory.Options();
		optflech.outHeight = 20;
		Bitmap flechita = BitmapFactory.decodeResource(getResources(), R.drawable.flecha_azul, optflech);
		canvas1.drawBitmap(flechita, (anchoBitmap / 2) - 10, altoBitmap - flechita.getHeight() - 2, color);

		color.setColor(Color.parseColor("#0007D2"));
		// canvas1.drawRect(0, 0, 220, 95, color);
		canvas1.drawRect(0, 0, anchoBitmap, altoBitmap - 20, color);

		color.setColor(Color.parseColor("#dAdAdA"));
		// canvas1.drawRect(3, 3, 217, 92, color);
		canvas1.drawRect(3, 3, anchoBitmap - 3, altoBitmap - 23, color);

		// canvas1.drawBitmap(BitmapFactory.decodeResource(getResources(),
		// R.drawable.ic_user_azul), 65,10, color);
		BitmapFactory.Options opt = new BitmapFactory.Options();
		opt.outHeight = altoBitmap - 25;

		Bitmap hombresito = BitmapFactory.decodeResource(getResources(),
				R.drawable.ic_user_azul, opt);

		canvas1.drawBitmap(hombresito,
				(anchoBitmap / 2) - (hombresito.getWidth() / 2), 6, color);

		color.setColor(Color.parseColor("#2B2B2B"));
		// modify canvas

		int tamanoLetra = (int) (altoBitmap / 3.5);

		// color.setTextSize(26);
		color.setTextSize(tamanoLetra);

		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

		if (vo.getNombre().length() > 14) {
			canvas1.drawText(vo.getNombre().substring(0, 12) + "...", 10,
					tamanoLetra, color);
		} else {
			canvas1.drawText(vo.getNombre(), 10, tamanoLetra, color);
		}

		// color.setTextSize(23);
		color.setTextSize((int) (altoBitmap / 4.5));
		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));

		Log.d("MAIN", vo.getFecha() + "");

		DateFormat fecha = new SimpleDateFormat("yyyy/MM/dd");
		String convertidoF = fecha.format(vo.getFecha());
		Log.d("MAIN", convertidoF);

		// Tambien se puede obtener solo la hora
		DateFormat hora = new SimpleDateFormat("HH:mm:ss");
		String convertidoH = hora.format(vo.getFecha());
		Log.d("MAIN", convertidoH);

		canvas1.drawText(convertidoF + " " + convertidoH, 0, tamanoLetra * 2 + 10, color);
		return BitmapDescriptorFactory.fromBitmap(bmp);
	}
	@Override
	protected void onResume() {
		super.onResume();
	}
	private void cerrarAplicacion() {
		runOnUiThread(new Runnable() {
			public void run() {
			AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
			alertDialogBuilder.setTitle("La sesi�n ha expirado.");
			alertDialogBuilder
					.setMessage("Para continuar vuelva a iniciar Sesi�n.")
					.setCancelable(false)
					.setNegativeButton("OK",
							new DialogInterface.OnClickListener() {
								public void onClick(DialogInterface dialog,
                                                    int id) {
									Intent intent = new Intent(
											MainActivity.this,
											LoginActivity.class);
									startActivity(intent);
									MainActivity.this.finish();
									dialog.cancel();
								}
							});
			AlertDialog alertDialog = alertDialogBuilder.create();
			alertDialog.show();
			}
		});

	}
	private void initTextBusqueda() {
		textBusqueda = (EditText) this.findViewById(R.id.txtBusquedaUnidad);
		textBusqueda.addTextChangedListener(new TextWatcher() {
			@Override
			public void afterTextChanged(Editable s) {
			}
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				seleccionado = -1;
				buscarEnListaUsuarios(s.toString());
			}
		});
	}
	private void buscarEnListaUsuarios(String s) {
		//desaparecer(containerInfo);
		Log.d("Lista", "ENtrada: "+ s);
		if (!s.equalsIgnoreCase("")) {
			initLista();
			List<UnidadVO> listaBusqueda = new ArrayList<UnidadVO>();
			for (int i = 0; i < unidades.size(); i++) {
				if (unidades.get(i).getNombre().toUpperCase().contains(s.toUpperCase())) {
					listaBusqueda.add(unidades.get(i));
				}
			}
			AdapterUnidades adapter = new AdapterUnidades(listaBusqueda,MainActivity.this);
			unidadesListView.setAdapter(adapter);
			if (listaBusqueda.size() > 0) {
				// mostrarAlgunos(listaBusqueda);
			} else
				mapa.clear();
		} else {
			mostrarAlgunos(unidades);
		}

	}
	/*private void crearunidadesDePrueba() {
		unidades = new ArrayList<UnidadVO>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Calendar c = Calendar.getInstance();
		Date d = c.getTime();

		UnidadVO vo = new UnidadVO();
		vo.setNombre("Pedro Rodriguez");
		try {
			Date result = df.parse("2014-09-22 14:58:00");
			vo.setFecha(result);
		} catch (ParseException e) {
			e.printStackTrace();
		}

		vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
		vo.setUltimaPosicion(new LatLng(-16.345051, -71.566342));

		unidades.add(vo);

		vo = new UnidadVO();
		vo.setNombre("Juan Caceres");
		try {
			Date result = df.parse("2014-09-22 15:00:00");
			vo.setFecha(result);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
		vo.setUltimaPosicion(new LatLng(-16.389683, -71.533069));

		unidades.add(vo);
		// b7l964

		vo = new UnidadVO();
		vo.setNombre("Jose Valdivia");
		try {
			Date result = df.parse("2014-09-22 15:01:00");
			vo.setFecha(result);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		d = new Date();
		vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
		vo.setUltimaPosicion(new LatLng(-16.41, -71.540));

		unidades.add(vo);

		vo = new UnidadVO();
		vo.setNombre("Un Nombre BIEN PINCHE LARGO");
		try {
			Date result = df.parse("2014-09-22 15:02:00");
			vo.setFecha(result);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		d = new Date();
		vo.setHace((int) ((d.getTime() - vo.getFecha().getTime()) / (1000 * 60)));
		vo.setUltimaPosicion(new LatLng(-16.418297, -71.548634));
		vo.getPosiciones().add(new LatLng(-16.418297, -71.548634));
		vo.getPosiciones().add(new LatLng(-16.418297, -71.548634));
		vo.getPosiciones().add(new LatLng(-16.416548, -71.548634));
		vo.getPosiciones().add(new LatLng(-16.414582, -71.544872));
		vo.getPosiciones().add(new LatLng(-16.413058, -71.542058));
		vo.getPosiciones().add(new LatLng(-16.412055, -71.54));

		vo.getHorasPosiciones().add("2014-09-23 08:41");
		vo.getHorasPosiciones().add("2014-09-23 08:31");
		vo.getHorasPosiciones().add("2014-09-23 08:21");
		vo.getHorasPosiciones().add("2014-09-23 08:11");
		vo.getHorasPosiciones().add("2014-09-23 08:01");
		vo.getHorasPosiciones().add("2014-09-23 07:51");

		unidades.add(vo);

	}*/
	private void hideKeyboard() {
		// Check if no view has focus:
		View view = this.getCurrentFocus();
		if (view != null) {
			InputMethodManager inputManager = (InputMethodManager) this
					.getSystemService(Context.INPUT_METHOD_SERVICE);
			inputManager.hideSoftInputFromWindow(view.getWindowToken(),
					InputMethodManager.HIDE_NOT_ALWAYS);
		}
	}
}