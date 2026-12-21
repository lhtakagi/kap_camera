package cn.kapu.instant
import android.graphics.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*
import org.json.JSONObject

class Options(val j:JSONObject=JSONObject()) {
 fun i(k:String,d:Int=0)=j.optInt(k,d)
 fun b(k:String,d:Boolean=false)=j.optBoolean(k,d)
 fun s(k:String)=j.optString(k,"")
 fun f(k:String,d:Float)=j.optDouble(k,d.toDouble()).toFloat().coerceIn(0f,1f)
 fun change(k:String,v:Any)=Options(JSONObject(j.toString()).put(k,v))
 fun time(now:Long=System.currentTimeMillis()):LocalDateTime {
  val sys=LocalDateTime.ofInstant(Instant.ofEpochMilli(now),ZoneId.systemDefault())
  val base=runCatching{ LocalDateTime.parse(s("base")) }.getOrNull()?:return sys
  return when(i("mode")){
   1->base.plusSeconds((now-j.optLong("start",now))/1000)
   2->base
   else->sys
  }
 }
}
val styles=listOf("经典打卡","简约透明","工程记录","大字时间")
val colors=listOf(Color.WHITE,0xffffb633.toInt(),Color.BLACK,0xff86e7d6.toInt(),0xfffe8176.toInt())
fun stamp(c:Canvas,o:Options,t:LocalDateTime,place:String,w:Float=c.width.toFloat(),h:Float=c.height.toFloat()):Pair<Float,Float>{
 val scale=min(w,h)/360f
 val size=o.i("size",15).toFloat()
 val style=o.i("style")
 val fg=colors[o.i("fg")]
 val bg=colors[o.i("bg",2)]
 val p=Paint(Paint.ANTI_ALIAS_FLAG)
 val date=t.format(DateTimeFormatter.ofPattern((if(o.b("year",true)) listOf("yyyy.","yyyy-","yyyy年")[o.i("date")] else "")+listOf("MM.dd","MM-dd","MM月dd日")[o.i("date")]+if(o.b("week",true))"  EEEE" else "",Locale.CHINA))
 val clock=t.format(DateTimeFormatter.ofPattern(if(o.b("seconds"))"HH:mm:ss" else "HH:mm"))
 val rows=mutableListOf<Pair<String,Float>>()
 fun line(str:String,m:Float=1f){
  p.textSize=size*m
  p.isFakeBoldText=m>1
  var rest=str.trim()
  while(rest.isNotEmpty()){
   val count=p.breakText(rest,true,w/scale-54,null).coerceAtLeast(1)
   rows.add(rest.take(count) to p.textSize)
   rest=rest.drop(count)
  }
 }
 when(style){
  0,3->{line(clock,if(style==0)2.1f else 3.25f);line(date)}
  1->line("$date  $clock")
  2->{line(o.s("project").ifBlank{"现场记录"},1.3f);line("时间  $date  $clock")}
 }
 if(o.b("address",true)) line((if(style==2)"地点  " else "")+place)
 line(o.s("note"))
 val width=rows.maxOf{p.textSize=it.second;p.isFakeBoldText=it.second>size;p.measureText(it.first)}+26
 val height=rows.sumOf{it.second.toDouble()*1.32}.toFloat()+16
 val factor=min(scale,min(w/(width+16),h/(height+16)))
 val dx=w-(width+16)*factor
 val dy=h-(height+16)*factor
 c.save()
 c.translate(dx*o.f("x",0f)+8*factor,dy*o.f("y",1f)+8*factor)
 c.scale(factor,factor)
 p.color=bg
 p.alpha=o.i("opacity",if(style==1)0 else 85)
 c.drawRoundRect(0f,0f,width,height,7f,7f,p)
 if(style==0 || style==2){
  p.color=colors[1]
  c.drawRoundRect(4f,10f,7f,height-10,2f,2f,p)
 }
 var y=8f
 for((str,sz) in rows){
  p.textSize=sz
  p.isFakeBoldText=sz>size
  p.color=fg
  p.alpha=o.i("alpha",255)
  p.setShadowLayer(2f,0f,1f,if(fg==Color.BLACK)0x66ffffff else 0x99000000.toInt())
  c.drawText(str,14f,y+sz*.96f,p)
  y+=sz*1.32f
 }
 c.restore()
 return dx.coerceAtLeast(1f) to dy.coerceAtLeast(1f)
}
