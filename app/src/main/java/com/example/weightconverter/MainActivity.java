package com.example.weightconverter;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends android.app.Activity {
    EditText input; TextView result; Spinner fromUnit, toUnit; CheckBox round; float downX;
    final String[] units = {"Фунт (lb)", "Унция (oz)", "Стоун (st)", "Центнер (cwt)"};
    final double[] grams = {453.59237, 28.3495231, 6350.29318, 50802.3454};
    @Override public void onCreate(Bundle b) { super.onCreate(b); build(); }
    TextView tv(String s, int size) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(Color.WHITE); t.setPadding(0,8,0,8); return t; }
    public void build() {
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(28,20,28,20); root.setBackgroundColor(Color.rgb(238,247,245));
        LinearLayout bar=new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); ImageView icon=new ImageView(this); icon.setImageResource(com.example.weightconverter.R.drawable.ic_scale); bar.addView(icon,new LinearLayout.LayoutParams(70,70)); ObjectAnimator pulse=ObjectAnimator.ofFloat(icon,"rotation",-8f,8f); pulse.setDuration(900); pulse.setRepeatMode(ObjectAnimator.REVERSE); pulse.setRepeatCount(ObjectAnimator.INFINITE); pulse.start(); TextView title=tv("КОНВЕРТЕР ВЕСА",24); title.setTextColor(Color.rgb(8,92,86)); title.setTypeface(null,1); bar.addView(title); root.addView(bar);
        TextView hint=tv("Английские меры веса  •  свайп влево — информация",14); hint.setTextColor(Color.rgb(40,105,98)); root.addView(hint);
        Space sp=new Space(this); root.addView(sp,new LinearLayout.LayoutParams(1,18));
        input=new EditText(this); input.setHint("Введите число"); input.setTextColor(Color.rgb(20,45,48)); input.setHintTextColor(Color.rgb(105,135,135)); input.setTextSize(20); input.setSingleLine(true); input.setPadding(12,0,12,0); input.setInputType(2|4096|8192); input.setBackgroundColor(Color.WHITE); root.addView(input,new LinearLayout.LayoutParams(-1,64));
        TextView fromLabel=tv("Из единицы:",14); fromLabel.setTextColor(Color.rgb(40,105,98)); root.addView(fromLabel);
        fromUnit=new Spinner(this); fromUnit.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,units)); root.addView(fromUnit);
        TextView toLabel=tv("В единицу:",14); toLabel.setTextColor(Color.rgb(40,105,98)); root.addView(toLabel);
        toUnit=new Spinner(this); toUnit.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,units)); toUnit.setSelection(1); root.addView(toUnit);
        Button swap=new Button(this); swap.setText("⇅  ПОМЕНЯТЬ МЕСТАМИ"); swap.setOnClickListener(v->{int p=fromUnit.getSelectedItemPosition();fromUnit.setSelection(toUnit.getSelectedItemPosition());toUnit.setSelection(p);}); root.addView(swap);
        round=new CheckBox(this); round.setText("Округлять до 2 знаков"); round.setTextColor(Color.rgb(20,45,48)); root.addView(round);
        Button convert=new Button(this); convert.setText("ПЕРЕСЧИТАТЬ"); convert.setOnClickListener(v->convert()); root.addView(convert);
        ImageView banner=new ImageView(this); banner.setImageResource(com.example.weightconverter.R.drawable.ic_scale); banner.setAlpha(0.18f); root.addView(banner,new LinearLayout.LayoutParams(-1,80));
        result=tv("Здесь появится результат",18); result.setTextColor(Color.rgb(0,115,105)); result.setGravity(Gravity.CENTER); result.setGravity(Gravity.CENTER); result.setPadding(8,18,8,18); result.setMaxLines(4); result.setSingleLine(false); root.addView(result,new LinearLayout.LayoutParams(-1,150));
        Button info=new Button(this); info.setText("О ПРИЛОЖЕНИИ"); info.setOnClickListener(v->startActivity(new Intent(this,InfoActivity.class))); root.addView(info);
        setContentView(root);
    }
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) downX = e.getX();
        if (e.getAction() == MotionEvent.ACTION_UP && downX - e.getX() > 120)
            startActivity(new Intent(this, InfoActivity.class));
        return super.dispatchTouchEvent(e);
    }
    void convert() {
        String text=input.getText().toString().trim(); if(text.isEmpty()){ result.setText("Сначала введите число"); return; }
        double value; try { value=Double.parseDouble(text.replace(',', '.')); } catch(Exception e){ result.setText("Введите корректное число"); return; }
        if(value<=0){ result.setText("Недопустимый ввод: число должно быть больше нуля"); return; }
        double out;
        int source=fromUnit.getSelectedItemPosition(); int target=toUnit.getSelectedItemPosition();
        if (grams[target] == 0) { result.setText("Недопустимая операция: деление на ноль"); return; }
        out=value*grams[source]/grams[target]; result.setText(format(out)+" "+units[target]);
        ObjectAnimator.ofFloat(result,"alpha",0f,1f).setDuration(500).start(); ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
    }
    String format(double x){ return round.isChecked()?String.format(Locale.US,"%.2f",x):String.format(Locale.US,"%.5f",x); }
}
