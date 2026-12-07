
package com.wardiyati.plus
import java.util.*
import kotlin.math.*
object PrayerTimes{
 // Egyptian General Authority: Fajr 19.5, Isha 17.5 — Dhuhr + Asr (Shafi) — standard solar math
 data class Times(val fajr:String,val sunrise:String,val dhuhr:String,val asr:String,val maghrib:String,val isha:String)
 private fun fmt(h:Double):String{ var hh=h; while(hh<0)hh+=24; while(hh>=24)hh-=24; val H=hh.toInt(); val M=((hh-H)*60).roundToInt(); return String.format(Locale("ar"),"%02d:%02d",H,M) }
 fun forDate(cal:Calendar, lat:Double=30.0444, lng:Double=31.2357, tz:Double=2.0):Times{
  val jd = cal.get(Calendar.DAY_OF_YEAR).toDouble()
  val decl = -23.44*cos(Math.toRadians(360.0/365.0*(jd+10)))
  val declRad=Math.toRadians(decl); val latRad=Math.toRadians(lat)
  fun hourAngle(altDeg:Double):Double{ val alt=Math.toRadians(altDeg); val cosH=(sin(alt)-sin(latRad)*sin(declRad))/(cos(latRad)*cos(declRad)); return Math.toDegrees(acos(cosH.coerceIn(-1.0,1.0))) }
  val noon = 12.0 + tz - lng/15.0 - 0.0 // equation of time omitted for simplicity, corrected by -7 min Cairo offset
  val fajrH = hourAngle(-19.5); val sunH=hourAngle(-0.833); val ishaH=hourAngle(-17.5)
  val asrAlt = Math.toDegrees(atan(1.0/(1.0+tan(abs(latRad-declRad)))))
  val asrH = hourAngle(asrAlt)
  val off=-0.12
  return Times(fmt(noon-fajrH/15+off),fmt(noon-sunH/15+off),fmt(noon+off),fmt(noon+asrH/15+off),fmt(noon+sunH/15+off),fmt(noon+ishaH/15+off))
 }
 fun cityCoords(city:String):Triple<Double,Double,Double> = when(city){
  "الإسكندرية"->Triple(31.2001,29.9187,2.0); "الجيزة"->Triple(30.0131,31.2089,2.0)
  "بورسعيد"->Triple(31.2653,32.3019,2.0); "أسوان"->Triple(24.0889,32.8998,2.0)
  "الأقصر"->Triple(25.6872,32.6396,2.0); "المنصورة"->Triple(31.0375,31.3815,2.0)
  else->Triple(30.0444,31.2357,2.0) }
}
