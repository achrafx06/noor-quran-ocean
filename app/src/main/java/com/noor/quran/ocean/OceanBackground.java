package com.noor.quran.ocean;

import android.graphics.*;
import android.view.*;
import android.content.Context;

public class OceanBackground extends View {
    Paint p = new Paint(3);
    float phase = 0;
    float density;

    public OceanBackground(Context c) {
        super(c);
        density = getResources().getDisplayMetrics().density;
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight();

        c.drawColor(Color.rgb(3,18,34));

        p.setShader(new LinearGradient(0,0,w,h,
            new int[]{
                Color.rgb(3,25,48),
                Color.rgb(4,48,68),
                Color.rgb(2,15,32)
            },null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p);
        p.setShader(null);

        for(int i=0;i<7;i++) {
            float x=(float)(w*(0.12+0.13*i)+Math.sin(phase+i)*25*density);
            p.setShader(new RadialGradient(x,0,h*.8f,
                new int[]{Color.argb(48,30,205,220),
                Color.argb(0,30,205,220)},
                null,Shader.TileMode.CLAMP));
            c.drawCircle(x,0,h*.8f,p);
            p.setShader(null);
        }

        p.setColor(Color.argb(24,90,225,235));
        p.setStrokeWidth(1.2f*density);
        for(int i=0;i<5;i++) {
            float y=(h*(i+1)/6f)+(float)Math.sin(phase+i)*12*density;
            Path path=new Path();
            path.moveTo(0,y);
            path.cubicTo(w*.3f,y-18*density,w*.65f,y+18*density,w,y);
            c.drawPath(path,p);
        }

        phase+=.012f;
        postInvalidateDelayed(45);
    }
}
