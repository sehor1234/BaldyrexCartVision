package ru.baldyrex.cardvision;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] suits = {"♠", "♥", "♦", "♣"};
    private final String[] ranks36 = {"6","7","8","9","10","J","Q","K","A"};
    private final String[] ranks24 = {"9","10","J","Q","K","A"};
    private final String[] ranks52 = {"2","3","4","5","6","7","8","9","10","J","Q","K","A"};
    private final Set<String> seen = new HashSet<>();
    private LinearLayout root, cardsArea, resultArea;
    private Spinner deckSpinner, handSpinner;
    private TextView summary, status;
    private String[] ranks = ranks36;
    private int deckSize = 36;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
        renderCards();
        updateResults();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(12));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(16),dp(18),dp(16),dp(20)); root.setBackgroundColor(Color.rgb(8,13,22));
        ScrollView scroll = new ScrollView(this); scroll.addView(root);
        setContentView(scroll);

        TextView title = text("BALDYREX  /  CARDVISION",22,Color.rgb(69,230,196),true);
        root.addView(title);
        TextView sub = text("УЧЁТ КАРТ И ВЕРОЯТНОСТИ • OFFLINE",11,0xff91a4b8,true);
        sub.setPadding(0,dp(5),0,dp(16)); root.addView(sub);

        root.addView(text("РАЗМЕР КОЛОДЫ",12,0xff91a4b8,true));
        deckSpinner = new Spinner(this);
        ArrayAdapter<String> da = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"36 карт","24 карты","52 карты"});
        deckSpinner.setAdapter(da); deckSpinner.setSelection(0);
        root.addView(deckSpinner);
        deckSpinner.setOnItemSelectedListener(new SimpleListener(pos -> {
            deckSize = pos==0?36:pos==1?24:52;
            ranks = pos==0?ranks36:pos==1?ranks24:ranks52;
            seen.clear(); renderCards(); updateResults();
        }));

        TextView help = text("Отмечай карты, которые уже известны: свои карты, карты на столе и взятые/открытые карты. Скрытые карты соперника приложение не видит.",13,0xffc2ccd8,false);
        help.setPadding(0,dp(12),0,dp(12)); root.addView(help);

        root.addView(text("КАРТЫ ПО МАСТЯМ  •  НАЖМИ, ЧТОБЫ ОТМЕТИТЬ",12,0xff91a4b8,true));
        cardsArea = new LinearLayout(this); cardsArea.setOrientation(1); root.addView(cardsArea);

        LinearLayout controls = new LinearLayout(this); controls.setOrientation(0);
        controls.setGravity(Gravity.CENTER_VERTICAL); controls.setPadding(0,dp(14),0,dp(8));
        TextView handLabel = text("Карт у соперника:",14,Color.WHITE,true); controls.addView(handLabel);
        handSpinner = new Spinner(this);
        ArrayList<String> hs = new ArrayList<>(); for(int i=1;i<=12;i++) hs.add(i+"");
        ArrayAdapter<String> ha = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,hs);
        handSpinner.setAdapter(ha); handSpinner.setSelection(5);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(90),dp(48)); hp.leftMargin=dp(12);
        controls.addView(handSpinner,hp); root.addView(controls);
        handSpinner.setOnItemSelectedListener(new SimpleListener(pos -> updateResults()));

        Button reset = new Button(this); reset.setText("СБРОСИТЬ ОТМЕТКИ");
        root.addView(reset); reset.setOnClickListener(v->{seen.clear();renderCards();updateResults();});

        status = text("",13,0xff91a4b8,false); status.setPadding(0,dp(10),0,dp(8)); root.addView(status);
        root.addView(text("РАСЧЁТ ВЕРОЯТНОСТЕЙ",12,0xff91a4b8,true));
        resultArea = new LinearLayout(this); resultArea.setOrientation(1); resultArea.setPadding(0,dp(8),0,dp(8)); root.addView(resultArea);
        TextView foot = text("Важно: это комбинаторная оценка по отмеченным картам, а не просмотр закрытой руки. Точность зависит от полноты отметок и правил раздачи.",11,0xff718399,false);
        foot.setPadding(0,dp(12),0,0); root.addView(foot);
    }

    private void renderCards() {
        if(cardsArea==null)return;
        cardsArea.removeAllViews();
        for(int si=0;si<4;si++) {
            final String suit=suits[si];
            TextView label=text(suit+"  "+suitName(si),15,(si==1||si==2)?0xffff6878:0xffd7e1ed,true);
            label.setPadding(0,dp(10),0,dp(5)); cardsArea.addView(label);
            LinearLayout row=new LinearLayout(this); row.setOrientation(0);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for(String rank:ranks) {
                final String key=rank+suit;
                TextView chip=text(key,13,(si==1||si==2)?0xffff6878:0xffe4edf7,true);
                chip.setGravity(Gravity.CENTER);
                chip.setBackground(seen.contains(key)?bg(0xff24443f,0xff45e6c4):bg(0xff172333,0xff30445a));
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(42),1f);
                p.setMargins(dp(2),dp(2),dp(2),dp(2)); row.addView(chip,p);
                chip.setOnClickListener(v->{if(seen.contains(key))seen.remove(key);else seen.add(key);renderCards();updateResults();});
            }
            cardsArea.addView(row);
        }
    }
    private String suitName(int i){return new String[]{"ПИКИ","ЧЕРВИ","БУБНЫ","ТРЕФЫ"}[i];}
    private void updateResults() {
        if(resultArea==null||handSpinner==null)return;
        int hand=Integer.parseInt(handSpinner.getSelectedItem().toString());
        int unseen=deckSize-seen.size();
        status.setText("Известно: "+seen.size()+" / "+deckSize+"    •    Неизвестно: "+unseen);
        resultArea.removeAllViews();
        if(unseen<=0){resultArea.addView(text("Нет неизвестных карт.",14,Color.WHITE,false));return;}
        if(hand>unseen){hand=unseen;}
        addResult("Любая конкретная карта",100.0*hand/unseen);
        for(int si=0;si<4;si++){
            int left=0;
            for(String r:ranks) if(!seen.contains(r+suits[si])) left++;
            double probability=atLeastOne(unseen,left,hand)*100.0;
            String name=suitName(si);
            addResult(name+" (осталось "+left+")",probability);
        }
        for(String r:ranks) {
            int left=0; for(String s:suits)if(!seen.contains(r+s))left++;
            if(left>0)addResult("Хотя бы одна карта "+r,left==0?0:atLeastOne(unseen,left,hand)*100.0);
        }
        summary=text("Оценка предполагает случайное распределение неизвестных карт между оставшейся колодой и рукой соперника.",11,0xff91a4b8,false);
        summary.setPadding(0,dp(10),0,0); resultArea.addView(summary);
    }
    private double atLeastOne(int n,int k,int h) {
        if(k<=0||h<=0)return 0;
        if(n-k<h)return 1;
        double none=1.0;
        for(int i=0;i<h;i++) none *= (double)(n-k-i)/(n-i);
        return 1.0-none;
    }
    private void addResult(String label,double probability) {
        LinearLayout line=new LinearLayout(this); line.setOrientation(0);
        line.setGravity(Gravity.CENTER_VERTICAL); line.setPadding(dp(10),dp(8),dp(10),dp(8));
        line.setBackground(bg(0xff111d2b,0xff25384d));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(3),0,dp(3));resultArea.addView(line,lp);
        TextView l=text(label,13,0xffdce6f1,false);line.addView(l,new LinearLayout.LayoutParams(0,-2,1f));
        TextView v=text(String.format(Locale.US,"%.1f%%",probability),14,0xff45e6c4,true);line.addView(v);
    }
    private interface Pick { void selected(int p); }
    private class SimpleListener implements android.widget.AdapterView.OnItemSelectedListener {
        private final Pick pick; SimpleListener(Pick p){pick=p;}
        public void onItemSelected(android.widget.AdapterView<?> a,View v,int p,long id){pick.selected(p);}
        public void onNothingSelected(android.widget.AdapterView<?> a){}
    }
}
