package com.apksahl.dareeba;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

/** حاسبة ضريبة القيمة المضافة — APKSahl. إضافة الضريبة أو استخراجها، بنسب دول الخليج والعالم العربي. */
public class MainActivity extends Activity {
    private Ui u;
    private final int c1 = 0xFF8A5A12, c2 = 0xFFD9A441;
    private final String[] CN = {"السعودية 15%", "الإمارات 5%", "عُمان 5%", "البحرين 10%", "مصر 14%", "الأردن 16%", "نسبة مخصصة"};
    private final double[] CR = {15, 5, 5, 10, 14, 16, -1};
    private TextView[] chips = new TextView[7];
    private TextView addChip, extChip, big, sub, hint, rateLabel;
    private EditText amount, custom;
    private boolean inclusive = false;
    private int country = 0;
    private LinearLayout out, res, customBox;
    private final TextView[] vals = new TextView[4];
    private final String[] keys = {"المبلغ قبل الضريبة", "قيمة الضريبة", "الإجمالي شامل الضريبة", "نسبة الضريبة المطبّقة"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة ضريبة القيمة المضافة", "أضف الضريبة إلى السعر أو استخرجها منه — نسب السعودية والإمارات وعُمان والبحرين ومصر والأردن أو نسبة مخصصة.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("اختر الدولة والنسبة", 16, u.ink, true));
        for (int rowIx = 0; rowIx < 3; rowIx++) {
            LinearLayout r = u.row();
            r.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
            for (int i = rowIx * 3; i < rowIx * 3 + 3 && i < 7; i++) {
                final int idx = i;
                chips[i] = u.chip(CN[i], i == 0, c1);
                chips[i].setTextSize(12.5f);
                chips[i].setPadding(u.dp(4), u.dp(9), u.dp(4), u.dp(9));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                lp.setMarginEnd(u.dp(6)); lp.topMargin = u.dp(6);
                r.addView(chips[i], lp);
                chips[i].setOnClickListener(new View.OnClickListener() { public void onClick(View v) { country = idx; syncChips(); } });
            }
            card.addView(r, u.match(0));
        }
        rateLabel = u.tv("نسبة الضريبة (%)", 13, u.muted, false);
        rateLabel.setVisibility(View.GONE);
        card.addView(rateLabel, u.match(12));
        custom = u.input("نسبة الضريبة %", true);
        custom.setVisibility(View.GONE);
        card.addView(custom, u.match(4));

        card.addView(u.tv("طريقة الحساب", 13.5f, u.muted, false), u.match(14));
        LinearLayout mode = u.row();
        mode.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        addChip = u.chip("السعر لا يشمل الضريبة (إضافة)", true, c1);
        extChip = u.chip("السعر يشمل الضريبة (استخراج)", false, c1);
        addChip.setTextSize(12.5f); extChip.setTextSize(12.5f);
        LinearLayout.LayoutParams m1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f); m1.setMarginEnd(u.dp(6));
        mode.addView(addChip, m1); mode.addView(extChip, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(mode, u.match(8));
        addChip.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { inclusive = false; styleMode(); } });
        extChip.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { inclusive = true; styleMode(); } });

        card.addView(u.tv("المبلغ (ر.س / درهم / ريال عُماني …)", 13.5f, u.muted, false), u.match(14));
        amount = u.input("أدخل المبلغ", true);
        card.addView(amount, u.match(4));
        hint = u.tv("مثال: 1000 ريال سعودي مع ضريبة 15% ← الضريبة 150 والإجمالي 1150.", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("احسب الضريبة", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF2A1F0C, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("النتيجة", 13, 0xFFEBC77E, true));
        big = u.tv("", 30, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF6D58E, true);
        out.addView(sub, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("تفصيل الفاتورة", 16, u.ink, true));
        res.addView(u.divider());
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(View.GONE);
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void syncChips() {
        for (int i = 0; i < 7; i++) {
            boolean on = i == country;
            chips[i].setTextColor(on ? 0xFFFFFFFF : u.ink);
            chips[i].setTypeface(on ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
            chips[i].setBackground(on ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        }
        boolean customOn = country == 6;
        custom.setVisibility(customOn ? View.VISIBLE : View.GONE);
        rateLabel.setVisibility(customOn ? View.VISIBLE : View.GONE);
    }

    private void styleMode() {
        addChip.setTextColor(!inclusive ? 0xFFFFFFFF : u.ink);
        addChip.setTypeface(!inclusive ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        addChip.setBackground(!inclusive ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
        extChip.setTextColor(inclusive ? 0xFFFFFFFF : u.ink);
        extChip.setTypeface(inclusive ? Ui.heavy() : android.graphics.Typeface.DEFAULT);
        extChip.setBackground(inclusive ? u.rd(c1, 20) : u.rdStroke(u.card, 20, u.line, 1.2f));
    }

    private void calc() {
        double r = CR[country];
        if (r < 0) {
            r = Ui.parse(custom.getText().toString());
            if (Double.isNaN(r) || r < 0 || r > 100) { hint.setText("أدخل نسبة ضريبة صحيحة بين 0 و100."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        }
        double amt = Ui.parse(amount.getText().toString());
        if (Double.isNaN(amt) || amt < 0) { hint.setText("أدخل المبلغ بالأرقام."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        hint.setTextColor(u.muted);
        double base, tax, total;
        if (!inclusive) { base = amt; tax = amt * r / 100.0; total = amt + tax; }
        else { total = amt; base = amt / (1 + r / 100.0); tax = total - base; }
        big.setText(Ui.num(total, 2));
        sub.setText(inclusive ? "الإجمالي شامل ضريبة " + Ui.num(r, 2) + "% — الضريبة المستخرجة " + Ui.num(tax, 2) : "الإجمالي مع ضريبة " + Ui.num(r, 2) + "% — الضريبة المضافة " + Ui.num(tax, 2));
        vals[0].setText(Ui.num(base, 2));
        vals[1].setText(Ui.num(tax, 2));
        vals[2].setText(Ui.num(total, 2));
        vals[3].setText(Ui.num(r, 2) + "%" + (country == 6 ? " (مخصصة)" : " — " + CN[country].split(" ")[0]));
        out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
    }
}
