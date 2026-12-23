package com.uvicar.movil2023.activity;

import android.Manifest;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uvicar.movil2023.R;
import com.uvicar.movil2023.R.id;
import com.uvicar.movil2023.common.Common;
import com.uvicar.movil2023.common.JSONParser;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

	String[] datosLogin;
	String respuesta = "";
	String nameArchive = "";
	String content = "";
	String passwordMD5;
	Button ingresar;
	EditText usuario;
	EditText password;
	CheckBox sesionActiva;
	ProgressDialog pd = null;
	ProgressDialog myPd_ring;
	int codigo_login;
	Context ctx;
	private static final String[] INITIAL_PERMS={Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION};
	private static final int INITIAL_REQUEST=1337;
	private boolean canAccessLocation() {
		return(hasPermission(Manifest.permission.ACCESS_FINE_LOCATION));
	}
	private boolean hasPermission(String perm) {
		return(PackageManager.PERMISSION_GRANTED== ContextCompat.checkSelfPermission(this, perm));
	}
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_login);
		View content = findViewById(R.id.loginContent);
		ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
			Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
					| WindowInsetsCompat.Type.displayCutout());
			Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
			view.setPadding(bars.left, bars.top, bars.right,
					Math.max(bars.bottom, keyboard.bottom));
			return WindowInsetsCompat.CONSUMED;
		});
		ViewCompat.requestApplyInsets(content);

		try {
			if (!canAccessLocation()) {
				ActivityCompat.requestPermissions(this, INITIAL_PERMS, INITIAL_REQUEST);
				Log.d("ALERTA", "ACEPTAR");
			}
		}catch (Exception e){
			Log.d("ALERTA",e.toString());
		}

		ingresar = (Button) findViewById(id.btnIngresar);
		usuario = (EditText) findViewById(id.txtUsuLoginBloq);
		password = (EditText) findViewById(id.txtContraLoginBloq);
		sesionActiva = (CheckBox) findViewById(id.chkSesionActiva);
		respuesta = openArchive("login.txt");
		if (respuesta.compareTo("Error") == 0) {
		} else {
			datosLogin = respuesta.split(":");
			if (datosLogin.length > 0) {
				usuario.setText(datosLogin[0]);
				password.setText(datosLogin[1]);
				if (datosLogin[2].compareTo("1") == 0) {
					sesionActiva.setChecked(true);
				} else {
					sesionActiva.setChecked(false);
				}
			}
		}
		ctx=this;
		ingresar.setOnClickListener(this);
		StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
		StrictMode.setThreadPolicy(policy);
		validarGPS();
	}
	public static int valGPS(Context ctx) {
		LocationManager locationManager = (LocationManager) ctx.getSystemService(LOCATION_SERVICE);
		if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
			Log.i("About GPS", "GPS is Enabled in your device");
			return 1;
		} else {
			Log.i("About GPS", "GPS is not Enabled in your device");
			AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(ctx);
			alertDialogBuilder.setTitle("GPS Desactivado");
			alertDialogBuilder.setMessage("Active su GPS para un correcto funcionamiento.")
					.setCancelable(false)
					.setNegativeButton("OK", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int id) {
							dialog.cancel();}});
			AlertDialog alertDialog = alertDialogBuilder.create();
			alertDialog.show();
			return 0;
		}
	}
	private void validarGPS(){
		if(valGPS(ctx)==1){
		}else{
			AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
			alertDialogBuilder.setTitle("GPS Desactivado");
			alertDialogBuilder.setMessage("Active su GPS para un correcto funcionamiento.")
					.setCancelable(false)
					.setNegativeButton("OK", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog, int id) {
							dialog.cancel();
							finish();
						}
					});
			AlertDialog alertDialog = alertDialogBuilder.create();
			alertDialog.show();
		}
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		return true;
	}

	public void onClick(View v) {
		switch (v.getId()) {
		case id.btnIngresar:
			myPd_ring = ProgressDialog.show(LoginActivity.this, "Espere:", "Conectando...", true);
			myPd_ring.setCancelable(false);
			new Thread(new Runnable() {
				@Override
				public void run() {
					postData();
				}
			}).start();
			break;
		}
	}

	public String createArchive(String dataUsu, String nameArchive) {
		String mensaje;
		try {
			File file = new File(nameArchive);
			if (file.exists()) {
				Toast.makeText(this.getApplicationContext(),"El Archivo existe", Toast.LENGTH_SHORT).show();
				mensaje = "MAL";
			} else {
				OutputStreamWriter fout = new OutputStreamWriter(openFileOutput(nameArchive, Context.MODE_PRIVATE));
				fout.write(dataUsu);
				fout.close();
				mensaje = "OK";
			}
		} catch (Exception ex) {
			Log.e("Ficheros", "Error al escribir fichero a memoria interna");
			Toast.makeText(this.getApplicationContext(), ex.toString(), Toast.LENGTH_SHORT).show();
			mensaje = ex.toString();
		}
		return mensaje;
	}

	public String openArchive(String archiveName) {
		String content = "";
		try {
			BufferedReader fin = new BufferedReader(new InputStreamReader(openFileInput(archiveName)));
			content = fin.readLine();
			fin.close();
		} catch (Exception ex) {
			Log.e("Ficheros", "Error al leer fichero desde memoria interna");
			content = "Error";
			return content;
		}
		return content;
	}

	public static void message(Context context, String msg) {
		int duration = Toast.LENGTH_SHORT;
		Toast toast = Toast.makeText(context, msg, duration);
		toast.show();
	}

	public ProgressDialog getPd() {
		return pd;
	}

	public void setPd(ProgressDialog pd) {
		this.pd = pd;
	}

	private void postData() {
		passwordMD5 = new String(Hex.encodeHex(DigestUtils.md5(password.getText().toString() + "C4r0nt3")));
		if (sesionActiva.isChecked()) {
			String dataEnvioUsu = usuario.getText().toString() + ":" + password.getText().toString() + ":" + "1";
			nameArchive = "login.txt";
			respuesta = createArchive(dataEnvioUsu, nameArchive);
		} else {
			String dataEnvioUsu = "" + ":" + "" + ":" + "0";
			nameArchive = "login.txt";
			respuesta = createArchive(dataEnvioUsu, nameArchive);
		}

		if (usuario.getText().toString().compareTo("") == 0 || password.getText().toString().compareTo("") == 0) {
			runOnUiThread(new Runnable() {
				public void run() {
					myPd_ring.dismiss();
					AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(LoginActivity.this);
					alertDialogBuilder.setTitle("Error en el Ingreso de Datos");
					alertDialogBuilder
							.setMessage("Por favor, llene todos los datos para ingresar.")
							.setCancelable(false)
							.setNegativeButton("OK",
									new DialogInterface.OnClickListener() {
										public void onClick(
                                                DialogInterface dialog, int id) {
											dialog.cancel();
										}
									});
					AlertDialog alertDialog = alertDialogBuilder.create();
					alertDialog.show();
				}
			});

		} else {
			String[] idsesion3 = new String[0];
			try {
				JSONParser jsonparser = new JSONParser();
				Log.e("ALERTA", usuario.getText().toString());
				Log.e("ALERTA", passwordMD5);
				try {
					Log.e("ALERTA", Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/login/" + usuario.getText().toString() + "/" + passwordMD5);
					String result = jsonparser.getCookie(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/login/" + usuario.getText().toString() + "/" + passwordMD5);
					Log.e("ALERTA","result: "+result);
					String[] idsesion = result.split(":");
					Log.e("ALERTA","idsesion: "+idsesion);
				    idsesion3 = idsesion[1].split("=");
					codigo_login = Integer.parseInt(idsesion[2]);
				} catch (Exception e) {
					Log.e("ALERTA", "error Exception: "+e.toString());
				}
				if (codigo_login == 200) {
					SharedPreferences prefs = LoginActivity.this.getSharedPreferences(Common.NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
					prefs.edit().putString("usuario", usuario.getText().toString()).commit();
					prefs.edit().putString("password", password.getText().toString()).commit();
					Common.COOKIE = "" + idsesion3[1];
					JSONParser jsonparser2 = new JSONParser();
					Log.e("ALERTA", Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/obtenerDatos/" + usuario.getText().toString() + "/" + passwordMD5);
					String result2 = jsonparser2.getResponse(Common.SERVIDOR_WEB_SERVICE + "/WebServiceUvicar/obtenerDatos/" + usuario.getText().toString() + "/" + passwordMD5, Common.COOKIE);
					Log.e("ALERTA","result2: "+result2);
					String[] datos = result2.split(",");
					String[] dato1=datos[0].split(":");
					String cliente=dato1[1].replace((char)34,' ');
					cliente=cliente.trim();
					String[] dato2=datos[1].split(":");
					String nombre=dato2[1].replace((char)34,' ');
					nombre=nombre.trim();
					String[] dato3=datos[2].split(":");
					String codigo=dato3[1].replace((char)34,' ');
					codigo=codigo.trim();
					String[] dato4=datos[3].split(":");
					String perfil=dato4[1].replace((char)34,' ');
					perfil=perfil.trim();
					String[] dato5=datos[4].split(":");
					String direccion=dato5[1].replace((char)34,' ');
					direccion=direccion.trim();
					String[] dato6=datos[5].split(":");
					String telefono=dato6[1].replace((char)34,' ');
					telefono=telefono.trim();
					String[] dato7=datos[6].split(":");
					String nrogps=dato7[1].replace((char)34,' ');
					nrogps=nrogps.trim();
					String[] dato8=datos[7].split(":");
					String codUni=dato8[1].replace((char)34,' ');
					codUni=codUni.trim();
					String[] dato9=datos[8].split(":");
					String email=dato9[1].replace((char)34,' ');
					email=email.replace("}","");
					email=email.replace("]","");
					email=email.trim();
					Log.e("ALERTA",cliente);
					Log.e("ALERTA",nombre);
					Log.e("ALERTA",codigo);
					Log.e("ALERTA",perfil);
					Log.e("ALERTA",direccion);
					Log.e("ALERTA",telefono);
					Log.e("ALERTA",nrogps);
					Log.e("ALERTA",codUni);
					Log.e("ALERTA",email);
					prefs.edit().putString(Common.PREFERENCIAS_NOMBRE,nombre ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_ID_USUARIO,codigo ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_PERFIL,perfil ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_DIRECCION,direccion ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_TELEFONO,telefono ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_GPS,nrogps ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_CODUNI,codUni ).commit();
					prefs.edit().putString(Common.PREFERENCIAS_EMAIL,email ).commit();
					Intent intent = new Intent(LoginActivity.this, MainActivity.class);
					intent.putExtra("flag","0");
					startActivity(intent);
					myPd_ring.dismiss();
					LoginActivity.this.finish();
				} else if (codigo_login == 403) {
					runOnUiThread(new Runnable() {
						public void run() {
							myPd_ring.dismiss();
							AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(LoginActivity.this);
							alertDialogBuilder.setTitle("Usuario Erroneo");
							alertDialogBuilder
									.setMessage("Error en el Usuario o Password")
									.setCancelable(false)
									.setNegativeButton("OK",
											new DialogInterface.OnClickListener() {
												public void onClick(
														DialogInterface dialog,
														int id) {
													dialog.cancel();
												}
											});
							AlertDialog alertDialog = alertDialogBuilder.create();
							alertDialog.show();
						}
					});
				} else {
					runOnUiThread(new Runnable() {
						public void run() {
							myPd_ring.dismiss();
							AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(LoginActivity.this);
							alertDialogBuilder.setTitle("Error al Conectar al Servidor");
							alertDialogBuilder
									.setMessage("Hubo un error al conectar al Servidor, revise que este conectado a Internet y vuelva a intentar en unos minutos.")
									.setCancelable(false)
									.setNegativeButton("OK",
											new DialogInterface.OnClickListener() {
												public void onClick(
														DialogInterface dialog,
														int id) {
													dialog.cancel();
												}
											});
							AlertDialog alertDialog = alertDialogBuilder.create();
							alertDialog.show();
						}
					});
				}
			} catch (NumberFormatException nf) {
				Log.e("ALERTA", "error NumberFormatException: "+nf.toString());
				runOnUiThread(new Runnable() {
					public void run() {
						myPd_ring.dismiss();
						AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(LoginActivity.this);
						alertDialogBuilder.setTitle("Error al Conectar al Servidor");
						alertDialogBuilder
								.setMessage("Hubo un error al conectar al Servidor, revise que este conectado a Internet y vuelva a intentar en unos minutos.")
								.setCancelable(false)
								.setNegativeButton("OK",
										new DialogInterface.OnClickListener() {
											public void onClick(
													DialogInterface dialog,
													int id) {
												dialog.cancel();
											}
										});
						AlertDialog alertDialog = alertDialogBuilder.create();
						alertDialog.show();
					}
				});
			} catch (Exception e) {
				Log.e("ALERTA", "error Exception: "+e.toString());
				runOnUiThread(new Runnable() {
					public void run() {
						myPd_ring.dismiss();
						AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(LoginActivity.this);
						alertDialogBuilder.setTitle("Error al Conectar al Servidor");
						alertDialogBuilder.setMessage("Hubo un error al conectar al Servidor, revise que este conectado a Internet y vuelva a intentar en unos minutos.")
								.setCancelable(false)
								.setNegativeButton("OK",
										new DialogInterface.OnClickListener() {
											public void onClick(
													DialogInterface dialog,
													int id) {
												dialog.cancel();
											}
										});
						AlertDialog alertDialog = alertDialogBuilder.create();
						alertDialog.show();
					}
				});
			}
		}
	}
}
