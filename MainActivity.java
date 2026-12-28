package com.example.wifispeedmanager;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, rows;
    EditText[] names = new EditText[5], ips = new EditText[5], downs = new EditText[5], ups = new EditText[5];
    TextView total;
    SharedPreferences prefs;

    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    TextView text(String s, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(0xff172033); t.setPadding(dp(4),dp(5),dp(4),dp(5)); return t;
    }
    EditText edit(String key, String fallback, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setText(prefs.getString(key,fallback));
        e.setTextSize(14); e.setInputType(type); e.setPadding(dp(8),dp(4),dp(8),dp(4));
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff8794a8));
        return e;
    }
    LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w<0?w:dp(w), h<0?h:dp(h)); }
    void addField(LinearLayout line, EditText e, int weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,dp(48),weight);
        p.setMargins(dp(2),dp(2),dp(2),dp(2)); line.addView(e,p);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs=getSharedPreferences("profiles",MODE_PRIVATE);
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(16),dp(18),dp(16),dp(20));
        root.setBackgroundColor(0xfff3f6fb); scroll.addView(root); setContentView(scroll);

        TextView title=text("مدير سرعة Wi‑Fi",24,true); title.setTextColor(0xff123b70);
        root.addView(title);
        root.addView(text("V3  •  D-Link DSL-2730U V2",14,false));
        TextView warning=text("تنبيه التوافق: صفحة ME_1.05 التي أرسلتها تعرض أولوية QoS فقط، ولا تعرض تحديد Mbps لكل جهاز. هذه النسخة تحفظ خطط السرعة ولا تستطيع فرضها على الراوتر حالياً.",14,true);
        warning.setBackgroundColor(0xffffedcc); warning.setPadding(dp(12),dp(12),dp(12),dp(12));
        LinearLayout.LayoutParams wp=lp(-1,-2); wp.setMargins(0,dp(12),0,dp(12)); root.addView(warning,wp);

        root.addView(text("أجهزة الشبكة — أدخل بيانات كل جهاز",18,true));
        rows=new LinearLayout(this); rows.setOrientation(1); root.addView(rows);
        int[] defaultDown={8,5,4,2,1};
        for(int i=0;i<5;i++){
            LinearLayout card=new LinearLayout(this); card.setOrientation(1);
            card.setPadding(dp(8),dp(8),dp(8),dp(8)); card.setBackgroundColor(0xffffffff);
            LinearLayout.LayoutParams cp=lp(-1,-2); cp.setMargins(0,dp(5),0,dp(5)); rows.addView(card,cp);
            card.addView(text("الجهاز "+(i+1),16,true));
            LinearLayout line1=new LinearLayout(this); line1.setOrientation(0); card.addView(line1);
            names[i]=edit("n"+i,"الجهاز "+(i+1),InputType.TYPE_CLASS_TEXT); addField(line1,names[i],1);
            ips[i]=edit("ip"+i,"192.168.1."+ (100+i),InputType.TYPE_CLASS_TEXT|InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); addField(line1,ips[i],1);
            LinearLayout line2=new LinearLayout(this); line2.setOrientation(0); card.addView(line2);
            downs[i]=edit("d"+i,String.valueOf(defaultDown[i]),InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); addField(line2,downs[i],1);
            ups[i]=edit("u"+i,"1",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); addField(line2,ups[i],1);
            card.addView(text("الحقول: الاسم و IP في السطر الأول، التحميل والرفع Mbps في السطر الثاني",11,false));
        }
        total=text("",16,true); root.addView(total);
        Button save=new Button(this); save.setText("حفظ إعدادات الأجهزة"); root.addView(save);
        save.setOnClickListener(v->saveProfiles());
        Button router=new Button(this); router.setText("فتح صفحة الراوتر 192.168.1.1"); root.addView(router);
        router.setOnClickListener(v->{ try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://192.168.1.1"))); } catch(Exception ex) { Toast.makeText(this,"تعذر فتح المتصفح",Toast.LENGTH_SHORT).show(); }});
        Button reset=new Button(this); reset.setText("استعادة التوزيع الافتراضي"); root.addView(reset);
        reset.setOnClickListener(v->{int[] d={8,5,4,2,1}; for(int i=0;i<5;i++){downs[i].setText(""+d[i]); ups[i].setText("1");} updateTotal();});
        root.addView(text("ملاحظة: مجموع التحميل الافتراضي 20 Mbps. يلزم دعم Rate Control في الراوتر أو وسيط شبكي لفرض حدود السرعة فعلياً. لا تُدخل كلمة مرور الراوتر داخل التطبيق.",12,false));
        updateTotal();
    }
    void updateTotal(){
        double sum=0; for(EditText e:downs) if(e!=null) try{sum+=Double.parseDouble(e.getText().toString());}catch(Exception ignored){}
        if(total!=null) total.setText(String.format(Locale.US,"مجموع حدود التحميل: %.2f Mbps / 20 Mbps",sum));
    }
    void saveProfiles(){
        SharedPreferences.Editor ed=prefs.edit();
        for(int i=0;i<5;i++){ed.putString("n"+i,names[i].getText().toString());ed.putString("ip"+i,ips[i].getText().toString());ed.putString("d"+i,downs[i].getText().toString());ed.putString("u"+i,ups[i].getText().toString());}
        ed.apply(); updateTotal(); Toast.makeText(this,"تم حفظ الإعدادات على الهاتف",Toast.LENGTH_LONG).show();
    }
}
