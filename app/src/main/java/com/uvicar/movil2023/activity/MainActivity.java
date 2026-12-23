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
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.EditorInfo;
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
import androidx.appcompat.widget.SearchView;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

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
	private int idUnidadSeleccionada = -1;
	int flagMasPuntos=0;
	Button botonMasPuntos;
	Button botonAntes;
	Button botonDespues;
	Button botonEnviarComando;
	Button botonInfo;
	EditText ingresar;
	private MenuItem menuBusqueda;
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
		View content = findViewById(R.id.mainContent);
		ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
			Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
					| WindowInsetsCompat.Type.displayCutout());
			Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
			view.setPadding(bars.left, bars.top, bars.right,
					Math.max(bars.bottom, keyboard.bottom));
			return WindowInsetsCompat.CONSUMED;
		});
		ViewCompat.requestApplyInsets(content);
		new WindowInsetsControllerCompat(getWindow(), content)
				.setAppearanceLightStatusBars(true);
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
		initWidgets();
		initServices();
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
			vo.setOrden(0);
			unidades.add(vo);
			seleccionado = 0;
			idUnidadSeleccionada = vo.getId();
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
		menuBusqueda = menu.findItem(R.id.menu_search);
		SearchView buscador = (SearchView) menuBusqueda.getActionView();
		buscador.setQueryHint("Buscar placa");
		buscador.setInputType(InputType.TYPE_CLASS_TEXT
				| InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
				| InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
		buscador.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
		EditText campoPlaca = buscador.findViewById(androidx.appcompat.R.id.search_src_text);
		campoPlaca.setTextColor(Color.WHITE);
		campoPlaca.setHintTextColor(0xFFCCCCCC);
		buscador.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
			@Override
			public boolean onQueryTextSubmit(String query) {
				buscarEnListaUsuarios(query);
				buscador.clearFocus();
				hideKeyboard();
				return true;
			}

			@Override
			public boolean onQueryTextChange(String query) {
				if (containerListView.getVisibility() == View.VISIBLE) {
					buscarEnListaUsuarios(query);
				}
				return true;
			}
		});
		menuBusqueda.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
			@Override
			public boolean onMenuItemActionExpand(MenuItem item) {
				cargasFlotas();
				mostrarContainerLista();
				return true;
			}

			@Override
			public boolean onMenuItemActionCollapse(MenuItem item) {
				hideKeyboard();
				containerListView.setVisibility(View.INVISIBLE);
				return true;
			}
		});
		return true;
	}
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {

		switch (item.getItemId()) {
		case R.id.menu_refresh:
			// TODO: Sincronizar
			esconderContainerLista();
			actualizar();
			return true;
		case R.id.menu_all:
			esconderContainerLista();
			mostrarTodos();
			return true;
		case R.id.menu_search:
			item.expandActionView();
			return true;
		default:
			return super.onOptionsItemSelected(item);
		}
	}
	private void esconderContainerLista() {
		hideKeyboard();
		containerListView.setVisibility(View.INVISIBLE);
		if (menuBusqueda != null && menuBusqueda.isActionViewExpanded()) {
			menuBusqueda.collapseActionView();
		}
	}
	private void mostrarContainerLista() {
		containerListView.bringToFront();
		containerListView.setVisibility(View.VISIBLE);
	}
	public void actualizar() {
		final int idUnidad = idUnidadSeleccionada;
		final boolean mostrarInformacion = idUnidad != -1
				&& containerInfo.getVisibility() == View.VISIBLE;
		final ProgressDialog progreso = ProgressDialog.show(this, "Actualizar", "Actualizando...", true);
		progreso.setCancelable(false);
		new Thread(() -> {
			List<UnidadVO> actualizadas = consultarUnidades();
			UnidadVO unidadActualizada = buscarUnidadPorId(actualizadas, idUnidad);
			List<InfoVO> informacionActualizada = mostrarInformacion && unidadActualizada != null
					? consultarInfo(unidadActualizada, unidadActualizada.getFecha())
					: null;
			if (idUnidad == -1 && actualizadas != null) {
				ontenerflotasDeWebService();
			}
			runOnUiThread(() -> {
				try {
					if (actualizadas == null || (idUnidad != -1 && unidadActualizada == null)) {
						Toast.makeText(this, "No se pudo actualizar. Se conserva la última ubicación.",
								Toast.LENGTH_LONG).show();
						return;
					}
					unidades = actualizadas;
					initLista();
					if (unidadActualizada != null) {
						flagMasPuntos = 0;
						mostrarUnidad(unidadActualizada);
						if (mostrarInformacion) {
							info = informacionActualizada;
							mostrarInformacionUnidad();
						}
					} else {
						mostrarTodos();
					}
				} finally {
					progreso.dismiss();
				}
			});
		}).start();
	}
	private UnidadVO buscarUnidadPorId(List<UnidadVO> lista, int id) {
		if (lista != null && id != -1) {
			for (UnidadVO unidad : lista) {
				if (unidad.getId() == id) {
					return unidad;
				}
			}
		}
		return null;
	}
	private void initWidgets() {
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
		if (flotas == null || flotas.isEmpty()) {
			if (unidades != null) {
				initLista();
			}
			return;
		}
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
		AdapterUnidades adaptersito = new AdapterUnidades(unidades,MainActivity.this);
		unidadesListView.setAdapter(adaptersito);
		seleccionado = vo.getOrden();
		idUnidadSeleccionada = vo.getId();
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
		List<FlotaVO> actualizadas = new ArrayList<>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar c = Calendar.getInstance();
		Date d = c.getTime();
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/devolverflotas", Common.COOKIE);
		if (response == null) {
			return;
		}
		if ("expiro".equalsIgnoreCase(response.trim())) {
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

				actualizadas.add(vo);
			}
			flotas = actualizadas;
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
						mostrarInformacionUnidad();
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
			idUnidadSeleccionada = -1;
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
		List<UnidadVO> actualizadas = consultarUnidades();
		if (actualizadas != null) {
			unidades = actualizadas;
		} else if (unidades == null) {
			unidades = new ArrayList<>();
		}
	}
	private List<UnidadVO> consultarUnidades() {
		List<UnidadVO> actualizadas = new ArrayList<>();
		DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar c = Calendar.getInstance();
		Date d = c.getTime();
		JSONParser jsonparser2 = new JSONParser();
		String response = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/devolverunidadesultimatransmision", Common.COOKIE);
		if (response == null) {
			return null;
		}
		if ("expiro".equalsIgnoreCase(response.trim())) {
			cerrarAplicacion();
			return null;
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
				actualizadas.add(vo);
			}
			return actualizadas;
		} catch (ParseException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	public void mandarComando(View v) {
			crearDialogoComando();
	}
	private void crearDialogoComando() {
		if (unidades == null || seleccionado < 0 || seleccionado >= unidades.size()) {
			Toast.makeText(this, "Seleccione una unidad para enviar comandos.", Toast.LENGTH_LONG).show();
			return;
		}
		String marcaGps = unidades.get(seleccionado).getMarcagps();
		marcaGps = marcaGps == null ? "" : marcaGps.trim();
		Log.d("Lista", "Marca del GPS: " + marcaGps);
		if ("Ruptela".equalsIgnoreCase(marcaGps)) {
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
		}else if ("Suntech".equalsIgnoreCase(marcaGps)) {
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
		}else if ("Cellocator".equalsIgnoreCase(marcaGps)) {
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
		} else {
			new AlertDialog.Builder(this)
					.setTitle("Enviar comandos")
					.setMessage("Los comandos no están disponibles para el GPS "
							+ (marcaGps.isEmpty() ? "sin marca registrada" : marcaGps) + ".")
					.setPositiveButton("Aceptar", null)
					.show();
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
		idUnidadSeleccionada = -1;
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
		if (unidades == null || seleccionado < 0 || seleccionado >= unidades.size()) {
			info = null;
			return;
		}
		UnidadVO unidad = unidades.get(seleccionado);
		Date fecha = unidad.getFecha();
		if (puntoSeleccionado >= 0 && puntoSeleccionado < unidad.getHorasPosiciones().size()) {
			try {
				fecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(
						unidad.getHorasPosiciones().get(puntoSeleccionado));
			} catch (ParseException e) {
				Log.e(TAG, "No se pudo obtener la fecha del punto", e);
				info = null;
				return;
			}
		}
		info = consultarInfo(unidad, fecha);
	}
	private List<InfoVO> consultarInfo(UnidadVO unidad, Date fecha) {
		if (fecha == null) {
			return null;
		}
		String fechaConsulta = new SimpleDateFormat("yyyyMMddHHmmss").format(fecha);
		String response = new JSONParser().getResponse(Common.SERVIDOR_WEB_SERVICE
				+ "/WebServiceUvicar/masinfo/" + unidad.getId() + "/" + fechaConsulta,
				Common.COOKIE);
		if (response == null) {
			return null;
		}
		if ("expiro".equalsIgnoreCase(response.trim())) {
			cerrarAplicacion();
			return null;
		}
		try {
			JSONArray jsonArray = new JSONArray(response);
			List<InfoVO> resultado = new ArrayList<>();
			for (int i = 0; i < jsonArray.length(); i++) {
				resultado.add(new InfoVO(jsonArray.getJSONObject(i)));
			}
			return resultado;
		} catch (Exception e) {
			Log.e(TAG, "No se pudo actualizar la información de la unidad", e);
			return null;
		}
	}
	private void mostrarInformacionUnidad() {
		if (info != null && !info.isEmpty()) {
			try {
				InfoVO datos = info.get(0);
				textViewVelocidad.setText(datos.getVelocidad() + " Km/h");
				textViewMotor.setText(datos.getEstadoMotor());
				textViewMovilizado.setText(datos.getInmovilizado());
				textViewPestillos.setText(datos.getPestillos());
				textViewReferencia.setText(datos.getReferencia());
				return;
			} catch (RuntimeException e) {
				Log.e(TAG, "Información de la unidad incompleta", e);
			}
		}
		Toast.makeText(this, "Error al cargar la información.", Toast.LENGTH_LONG).show();
		textViewVelocidad.setText("—");
		textViewMotor.setText("—");
		textViewMovilizado.setText("—");
		textViewPestillos.setText("—");
		textViewReferencia.setText("—");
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
		int anchoBase = Math.min(size.x, size.y) / 3;
		int altoBase = Math.max(size.x, size.y) / 10;
		int margen = 10;
		int borde = 3;
		String placa = vo.getNombre();
		String fechaHora = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", java.util.Locale.ROOT)
				.format(vo.getFecha());

		Paint color = new Paint(Paint.ANTI_ALIAS_FLAG);
		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		float tamanoPlaca = Math.max(1, (int) (altoBase / 3.5));
		color.setTextSize(tamanoPlaca);
		float anchoPlaca = color.measureText(placa);
		Paint.FontMetrics metricasPlaca = color.getFontMetrics();

		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
		float tamanoFecha = Math.max(1, (int) (altoBase / 4.5));
		color.setTextSize(tamanoFecha);
		float anchoFecha = color.measureText(fechaHora);
		Paint.FontMetrics metricasFecha = color.getFontMetrics();

		Bitmap flechita = BitmapFactory.decodeResource(getResources(), R.drawable.flecha_azul);
		Bitmap hombresito = BitmapFactory.decodeResource(getResources(), R.drawable.ic_user_azul);
		int anchoBitmap = Math.max(anchoBase,
				(int) Math.ceil(Math.max(anchoPlaca, anchoFecha)) + margen * 2);
		float posicionPlaca = margen - metricasPlaca.top;
		float posicionFecha = posicionPlaca + metricasPlaca.bottom + margen / 2f - metricasFecha.top;
		int altoPanel = Math.max(altoBase - flechita.getHeight(),
				(int) Math.ceil(posicionFecha + metricasFecha.bottom) + margen);
		int altoBitmap = altoPanel + flechita.getHeight();

		Bitmap bmp = Bitmap.createBitmap(anchoBitmap, altoBitmap, Bitmap.Config.ARGB_8888);
		Canvas canvas1 = new Canvas(bmp);
		canvas1.drawBitmap(flechita, (anchoBitmap - flechita.getWidth()) / 2f,
				altoPanel, color);
		color.setColor(Color.parseColor("#0007D2"));
		canvas1.drawRect(0, 0, anchoBitmap, altoPanel, color);
		color.setColor(Color.parseColor("#DADADA"));
		canvas1.drawRect(borde, borde, anchoBitmap - borde, altoPanel - borde, color);
		canvas1.drawBitmap(hombresito, (anchoBitmap - hombresito.getWidth()) / 2f, 6, color);

		color.setColor(Color.parseColor("#2B2B2B"));
		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
		color.setTextSize(tamanoPlaca);
		canvas1.drawText(placa, margen, posicionPlaca, color);
		color.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.ITALIC));
		color.setTextSize(tamanoFecha);
		canvas1.drawText(fechaHora, margen, posicionFecha, color);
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
	private void buscarEnListaUsuarios(String s) {
		if (unidades == null) {
			return;
		}
		initLista();
		String consulta = s.trim().toUpperCase(java.util.Locale.ROOT);
		if (consulta.isEmpty()) {
			return;
		}
		List<UnidadVO> listaBusqueda = new ArrayList<UnidadVO>();
		for (UnidadVO unidad : unidades) {
			if (unidad.getNombre() != null
					&& unidad.getNombre().toUpperCase(java.util.Locale.ROOT).contains(consulta)) {
				listaBusqueda.add(unidad);
			}
		}
		unidadesListView.setAdapter(new AdapterUnidades(listaBusqueda, this));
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
