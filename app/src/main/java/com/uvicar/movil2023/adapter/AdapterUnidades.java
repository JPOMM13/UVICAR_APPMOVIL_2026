package com.uvicar.movil2023.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.uvicar.movil2023.R;
import com.uvicar.movil2023.model.UnidadVO;

import java.util.List;


public class AdapterUnidades extends BaseAdapter {

	private List<UnidadVO> data;
	private Context ctx;



	public AdapterUnidades(List<UnidadVO> _data, Context _ctx)
	{
		data = _data;
		ctx=_ctx;
	}

	@Override
	public int getCount() {
		return data.size();
	}

	@Override
	public Object getItem(int arg0) {
		return data.get(arg0);
	}

	@Override
	public long getItemId(int arg0) {
		return data.get(arg0).getId();
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		View v = convertView;
		if(v==null)
		{
			LayoutInflater vi = (LayoutInflater)ctx.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			v = vi.inflate(R.layout.unidad_item, null);
		}
		UnidadVO vo = data.get(position);
		TextView titulo = (TextView)v.findViewById(R.id.tv_title);
		
		if (vo.getNombre().length()>16)
		{			
			titulo.setText(vo.getNombre().substring(0, 12)+"...");
		}
		else
		{
			titulo.setText(vo.getNombre());
		}

		
		
		
		return v;
	}

}
