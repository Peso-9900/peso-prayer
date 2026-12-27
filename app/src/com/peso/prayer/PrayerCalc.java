package com.peso.prayer;
import java.util.Calendar;
import java.util.TimeZone;
/** Prayer times for Barhamtosh, Sinbillawin (30.883, 31.463), Egyptian General Authority method. */
public class PrayerCalc {
    public static final double LAT = 30.883, LNG = 31.463;
    public static final String[] NAMES = {"الفجر","الشروق","الظهر","العصر","المغرب","العشاء"};
    private static double dtr(double d){return d*Math.PI/180;}
    private static double rtd(double r){return r*180/Math.PI;}
    private static double fix(double a,double m){return a-m*Math.floor(a/m);}
    private static double julian(int y,int m,int d){
        if(m<=2){y--;m+=12;}
        int A=y/100, B=2-A+A/4;
        return (int)(365.25*(y+4716))+(int)(30.6001*(m+1))+d+B-1524.5;
    }
    private static double[] sunPos(double jd){
        double D=jd-2451545.0;
        double g=fix(357.529+0.98560028*D,360), q=fix(280.459+0.98564736*D,360);
        double L=fix(q+1.915*Math.sin(dtr(g))+0.020*Math.sin(dtr(2*g)),360);
        double e=23.439-0.00000036*D;
        double RA=rtd(Math.atan2(Math.cos(dtr(e))*Math.sin(dtr(L)),Math.cos(dtr(L))))/15;
        double decl=rtd(Math.asin(Math.sin(dtr(e))*Math.sin(dtr(L))));
        double eqt=q/15-fix(RA,24);
        return new double[]{decl,eqt};
    }
    /** Returns 6 Calendars: Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha for the given day. */
    public static Calendar[] timesFor(Calendar day){
        int y=day.get(Calendar.YEAR), m=day.get(Calendar.MONTH)+1, d=day.get(Calendar.DAY_OF_MONTH);
        double tz=TimeZone.getDefault().getOffset(day.getTimeInMillis())/3600000.0;
        final double jd=julian(y,m,d)-LNG/(15*24);
        double[] t={5.0/24,6.0/24,12.0/24,15.0/24,18.0/24,19.0/24};
        double[] angles={19.5,0.833,0,0,0.833,17.5};
        for(int iter=0;iter<3;iter++){
            double[] nt=new double[6];
            for(int i=0;i<6;i++){
                double[] sp=sunPos(jd+t[i]);
                double noon=fix(12-sp[1],24);
                if(i==2){nt[i]=noon;continue;}
                double angle=angles[i];
                if(i==3) angle=-rtd(Math.atan(1.0/(1+Math.tan(dtr(Math.abs(LAT-sp[0]))))));
                double cosH=(-Math.sin(dtr(angle))-Math.sin(dtr(sp[0]))*Math.sin(dtr(LAT)))
                        /(Math.cos(dtr(sp[0]))*Math.cos(dtr(LAT)));
                cosH=Math.max(-1,Math.min(1,cosH));
                double H=rtd(Math.acos(cosH))/15;
                nt[i]=noon+((i<2)?-H:H);
            }
            for(int i=0;i<6;i++) t[i]=nt[i]/24;
        }
        Calendar[] out=new Calendar[6];
        for(int i=0;i<6;i++){
            double v=fix(t[i]*24+tz-LNG/15,24);
            int hh=(int)v, mm=(int)Math.round((v-hh)*60);
            if(mm==60){hh++;mm=0;}
            Calendar c=(Calendar)day.clone();
            c.set(Calendar.HOUR_OF_DAY,hh%24);c.set(Calendar.MINUTE,mm);
            c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
            out[i]=c;
        }
        return out;
    }
    public static String fmt(Calendar c){
        int h=c.get(Calendar.HOUR_OF_DAY), m=c.get(Calendar.MINUTE);
        String ap=h<12?"ص":"م"; int h12=h%12; if(h12==0)h12=12;
        return String.format("%d:%02d %s",h12,m,ap);
    }
}
