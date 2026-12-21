package cn.kapu.instant
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.provider.Settings as SystemSettings
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable fun MainActivity.Settings(){
 val o=draft
 fun set(key:String,value:Any){draft=draft.change(key,value)}
 fun base(t:LocalDateTime){draft=draft.change("base",t.toString()).change("start",System.currentTimeMillis())}
 var query by remember{mutableStateOf("")}
 var results by remember{mutableStateOf(listOf<Pair<String,Pair<Double,Double>>>())}
 val scope=rememberCoroutineScope()
 var favorites by remember{mutableStateOf(prefs.getStringSet("stars",emptySet())!!.toList())}
 val history=remember{prefs.getString("history","")!!.lines().filter{it.isNotBlank()}}
 @Composable fun section(name:String){
  Spacer(Modifier.height(12.dp))
  Text(name,color=gold,fontSize=18.sp)
 }
 @Composable fun toggle(name:String,key:String,default:Boolean=false){
  Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween,Alignment.CenterVertically){
   Text(name);Switch(o.b(key,default),{set(key,it)})
  }
 }
 @Composable fun select(key:String,items:List<String>){
  Row(Modifier.horizontalScroll(rememberScrollState()),Arrangement.spacedBy(7.dp)){
   items.forEachIndexed{i,label->FilterChip(o.i(key)==i,{
    if(key=="mode"&&i!=o.i(key))base(o.time())
    set(key,i)
   },{Text(label)})}
  }
 }
 @Composable fun field(label:String,key:String,len:Int=64){
  OutlinedTextField(o.s(key),{set(key,it.take(len).replace("\n"," "))},Modifier.fillMaxWidth(),singleLine=true,label={Text(label)})
 }
 @Composable fun slider(label:String,key:String,default:Int,start:Int=0,end:Int=255){
  val n=o.i(key,default)
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
   Text(label,Modifier.width(86.dp));Slider(n.toFloat(),{set(key,it.toInt())},Modifier.weight(1f),valueRange=start.toFloat()..end.toFloat())
  }
 }
 @Composable fun palette(name:String,key:String,d:Int){
  Row(Modifier.fillMaxWidth(),Arrangement.spacedBy(14.dp),Alignment.CenterVertically){
   Text(name)
   colors.forEachIndexed{i,v->Box(Modifier.size(31.dp).border(if(o.i(key,d)==i)3.dp else 1.dp,if(o.i(key,d)==i)gold else Color.Gray,CircleShape).padding(4.dp).background(Color(v),CircleShape).clickable{set(key,i)})}
  }
 }
 Column(Modifier.fillMaxSize().padding(horizontal=16.dp)){
  Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween,Alignment.CenterVertically){
   TextButton(onClick={page=0}){Text("取消")}
   Text("水印设置",fontSize=19.sp)
   TextButton(onClick={
    val name=o.s("place").trim()
    if(o.b("address",true)&&o.b("manual")&&name.isEmpty())msg("请先输入地址")
    else{
     if(o.b("manual")&&name.isNotBlank())prefs.edit().putString("history",(listOf(name)+history).distinct().take(8).joinToString("\n")).apply()
     commit(o.change("place",name));page=0;refresh()
     if(!o.b("manual")&&o.b("address",true)&&!allowed(android.Manifest.permission.ACCESS_COARSE_LOCATION))request()
    }
   }){Text("保存")}
  }
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
   section("时间")
   select("mode",listOf("系统时间","自定义递增","固定时间"))
   if(o.i("mode")!=0){
    val time=o.time()
    Row(verticalAlignment=Alignment.CenterVertically){
     OutlinedButton(onClick={DatePickerDialog(this@Settings,{_,y,m,d->base(LocalDateTime.of(java.time.LocalDate.of(y,m+1,d),time.toLocalTime()))},time.year,time.monthValue-1,time.dayOfMonth).show()}){Text(time.toLocalDate().toString())}
     TextButton(onClick={TimePickerDialog(this@Settings,{_,h,m->base(time.withHour(h).withMinute(m).withSecond(0))},time.hour,time.minute,true).show()}){Text(time.format(DateTimeFormatter.ofPattern("HH:mm")))}
     TextButton(onClick={
      val picker=android.widget.NumberPicker(this@Settings).apply{minValue=0;maxValue=59;value=time.second}
      android.app.AlertDialog.Builder(this@Settings).setTitle("秒").setView(picker).setPositiveButton("确定"){_,_->base(time.withSecond(picker.value))}.show()
     }){Text("${time.second} 秒")}
    }
   }
   section("地址")
   toggle("显示地址","address",true)
   if(o.b("address",true)){
    toggle("自定义地址","manual")
    if(!o.b("manual"))Text(if(options.b("manual"))"保存后自动获取位置" else auto,color=Color.LightGray)
    else{
     field("水印地址","place",120)
     val name=o.s("place").trim()
     Row{
      TextButton(onClick={page=2}){Text("地图选点")}
      TextButton(enabled=name.isNotEmpty(),onClick={
       favorites=if(name in favorites)favorites-name else favorites+name
       prefs.edit().putStringSet("stars",favorites.toSet()).apply()
      }){Text(if(name in favorites)"取消收藏" else "收藏地址")}
     }
     OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,label={Text("搜索地点，建议带城市名")},trailingIcon={TextButton(enabled=query.isNotBlank(),onClick={scope.launch{
      results=search(query)
      if(results.isEmpty())msg("系统未返回地点，可手动输入或地图选点")
     }}){Text("搜索")}})
     results.forEach{(label,pos)->TextButton(onClick={point=pos;set("place",label);results=emptyList()}){Text(label)}}
     if(favorites.isNotEmpty()||history.isNotEmpty())Row(Modifier.horizontalScroll(rememberScrollState()),Arrangement.spacedBy(6.dp)){
      (favorites+history).distinct().forEach{a->AssistChip(onClick={set("place",a)},label={Text((if(a in favorites)"★ " else "最近 · ")+a)})}
     }
    }
   }
   OutlinedButton(onClick={draft=draft.change("mode",0).change("manual",false).change("address",true)}){Text("恢复系统时间和自动定位")}
   section("水印样式")
   Canvas(Modifier.fillMaxWidth().height(185.dp).background(Color(0xff40454b),RoundedCornerShape(12.dp))){
    stamp(drawContext.canvas.nativeCanvas,o,o.time(),address(o),size.width,size.height)
   }
   select("style",styles)
   if(o.i("style")==2)field("项目名称","project",32)
   field("备注","note")
   slider("字号","size",15,10,24)
   palette("文字","fg",0)
   slider("文字透明度","alpha",255,40)
   palette("背景","bg",2)
   slider("背景透明度","opacity",if(o.i("style")==1)0 else 85)
   Text("在取景画面长按水印拖动位置",color=Color.LightGray)
   TextButton(onClick={draft=o.change("x",0).change("y",1)}){Text("复位到左下角")}
   select("date",listOf("年月日 · 点","短横线","中文日期"))
   toggle("显示年份","year",true);toggle("显示星期","week",true);toggle("显示秒数","seconds")
   section("拍摄")
   Text("倒计时");select("timer",listOf("关闭","3 秒","5 秒","10 秒"))
   Text("画质");select("quality",listOf("精细","标准","省空间"))
   toggle("另存无水印原片","original")
   TextButton(onClick={startActivity(Intent(SystemSettings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName")))}){Text("管理相机与位置权限")}
   Text("咔谱咔立得  1.0    ·    照片保存在 Pictures/Kapu",color=Color.Gray,fontSize=12.sp)
   Spacer(Modifier.height(24.dp))
  }
 }
}
