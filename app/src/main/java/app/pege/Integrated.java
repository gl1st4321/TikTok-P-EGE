package app.pege;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;

public class Integrated extends ContentProvider implements Application.ActivityLifecycleCallbacks {
    public boolean onCreate() {
        ((Application)getContext().getApplicationContext()).registerActivityLifecycleCallbacks(this);
        return true;
    }
    public void onActivityResumed(Activity a) {
        if (a instanceof Home || !a.getClass().getName().contains("MainActivity")) return;
        Window window = a.getWindow();
        FrameLayout root = a.findViewById(android.R.id.content);
        if (root == null || root.findViewWithTag("pege.count") != null) return;
        Study study = new Study(a);
        Button badge = new Button(a);
        badge.setTag("pege.count");
        Runnable refresh = () -> badge.setText("ЕГЭ " + study.prefs.getInt("progress",0) + "/" + study.interval());
        refresh.run();
        badge.setOnClickListener(v -> open(a, study.current()==null ? "settings" : "quiz"));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);
        lp.topMargin = (int)(64*a.getResources().getDisplayMetrics().density);
        root.addView(badge,lp);
        Window.Callback original = window.getCallback();
        window.setCallback((Window.Callback)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{Window.Callback.class},new InvocationHandler(){
            float x,y;
            boolean tracking;
            public Object invoke(Object proxy,Method method,Object[] args) throws Throwable {
                Object result;
                try { result=method.invoke(original,args); }
                catch(InvocationTargetException ex){throw ex.getCause();}
                if (method.getName().equals("dispatchTouchEvent")) {
                    MotionEvent e=(MotionEvent)args[0];
                    switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        x=e.getRawX(); y=e.getRawY(); tracking=true; break;
                    case MotionEvent.ACTION_POINTER_DOWN:
                    case MotionEvent.ACTION_CANCEL: tracking=false; break;
                    case MotionEvent.ACTION_UP:
                        float dy=y-e.getRawY();
                        if(tracking && dy>root.getHeight()*0.16f && dy>2*Math.abs(x-e.getRawX())){
                            boolean due=study.swipe(); refresh.run();
                            if(due && study.prefs.getBoolean("immediate",true)) open(a,"quiz");
                        }
                        tracking=false;
                    }
                }
                return result;
            }
        }));
    }
    private void open(Activity a,String tab){a.startActivity(new Intent(a,Home.class).putExtra("tab",tab));}
    public void onActivityCreated(Activity a,Bundle b){}
    public void onActivityStarted(Activity a){}
    public void onActivityPaused(Activity a){}
    public void onActivityStopped(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}
    public void onActivityDestroyed(Activity a){}
    public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}
    public String getType(Uri u){return null;}
    public Uri insert(Uri u,ContentValues v){return null;}
    public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
    public int delete(Uri u,String s,String[] a){return 0;}
}
