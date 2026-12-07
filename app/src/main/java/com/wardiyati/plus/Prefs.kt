
package com.wardiyati.plus
import android.content.Context
import android.content.SharedPreferences
object Prefs{
 fun of(c:Context):SharedPreferences=c.getSharedPreferences("wardiyati_plus",Context.MODE_PRIVATE)
 fun isActivated(c:Context)=of(c).getBoolean("activated",false)
 fun setActivated(c:Context,v:Boolean)=of(c).edit().putBoolean("activated",v).apply()
 fun get(c:Context,k:String,def:String="")=of(c).getString(k,def)?:def
 fun set(c:Context,k:String,v:String)=of(c).edit().putString(k,v).apply()
 fun getBool(c:Context,k:String,def:Boolean)=of(c).getBoolean(k,def)
 fun setBool(c:Context,k:String,v:Boolean)=of(c).edit().putBoolean(k,v).apply()
 fun getInt(c:Context,k:String,def:Int)=of(c).getInt(k,def)
 fun setInt(c:Context,k:String,v:Int)=of(c).edit().putInt(k,v).apply()
}
