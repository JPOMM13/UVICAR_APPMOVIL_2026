package com.uvicar.movil2023.common;
import android.util.Log;

import java.util.Formatter;
import java.util.Locale;

/**
 *
 * @author John Manchego
 */
public class ProtocolID {
	/**
	 * Format device id message
	 */
	private static final String TAG = "PROTOCOL";
	public static String createLoginMessage(String id) {
		StringBuilder s = new StringBuilder("$PGID,");
		Formatter f = new Formatter(s, Locale.ENGLISH);
		s.append(id);
		byte checksum = 0;
		for (byte b : s.substring(1).getBytes()) {
			checksum ^= b;
		}
		f.format("*%02x\r\n", (int) checksum);
		f.close();
		return s.toString();
	}

	/**
	 * Format location message
	 */
	public static String createLocationMessageID(int id_device) {
		StringBuilder s = new StringBuilder("$BEAT,");
		Formatter f = new Formatter(s, Locale.ENGLISH);
		f.format("%d", id_device);
		byte checksum = 0;
		for (byte b : s.substring(1).getBytes()) {
			checksum ^= b;
		}
		Log.d(TAG, f.toString());
		f.close();
		//ABN5-DNN8-LC8D
		return s.toString();
	}
}

