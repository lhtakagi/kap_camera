package cn.kapu.instant
import android.location.Geocoder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.*
import org.osmdroid.config.Configuration
import org.osmdroid.views.MapView
import org.osmdroid.util.GeoPoint
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import java.io.File
import java.util.Locale

fun coords(p:Pair<Double,Double>)=String.format(Locale.US,"%.5f, %.5f",p.first,p.second)
suspend fun MainActivity.reverse(p:Pair<Double,Double>)=withContext(Dispatchers.IO){
 runCatching{Geocoder(this@reverse,Locale.CHINA).getFromLocation(p.first,p.second,1)?.firstOrNull()?.getAddressLine(0)}.getOrNull()?:coords(p)
}
suspend fun MainActivity.search(q:String)=withContext(Dispatchers.IO){
 runCatching{Geocoder(this@search,Locale.CHINA).getFromLocationName(q,6).orEmpty().map{
  (it.getAddressLine(0)?:it.featureName?:q) to (it.latitude to it.longitude)
 }}.getOrDefault(emptyList())
}
@Composable fun MainActivity.MapPicker(){
 val map=remember{
  Configuration.getInstance().apply{
   userAgentValue="KapuInstant/1.0 (cn.kapu.instant)"
   osmdroidBasePath=File(cacheDir,"osm").apply{mkdirs()}
   osmdroidTileCache=File(osmdroidBasePath,"tiles").apply{mkdirs()}
  }
  MapView(this).apply{
   setTileSource(TileSourceFactory.MAPNIK)
   setMultiTouchControls(true)
   controller.setZoom(16.0)
   controller.setCenter(GeoPoint(point.first,point.second))
  }
 }
 DisposableEffect(map){map.onResume();onDispose{map.onPause();map.onDetach()}}
 var pos by remember{mutableStateOf(point)}
 var label by remember{mutableStateOf("")}
 LaunchedEffect(map){
  while(true){
   delay(250)
   val p=map.mapCenter
   pos=p.latitude to p.longitude
  }
 }
 LaunchedEffect(pos){
  label=coords(pos)
  delay(650)
  label=reverse(pos)
 }
 Column(Modifier.fillMaxSize().padding(12.dp)){
  Text("移动地图，将十字对准地点",fontSize=18.sp)
  Text("© OpenStreetMap contributors  ·  openstreetmap.org/copyright",fontSize=11.sp)
  Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){
   AndroidView(factory={map},modifier=Modifier.fillMaxSize())
   Text("＋",color=androidx.compose.ui.graphics.Color.Red,fontSize=36.sp)
  }
  Text(label,Modifier.padding(8.dp),maxLines=3)
  Row(Modifier.fillMaxWidth(),Arrangement.SpaceBetween){
   TextButton(onClick={page=1}){Text("返回")}
   Button(enabled=label.isNotBlank(),onClick={
    point=pos
    draft=draft.change("place",label).change("manual",true)
    page=1
   }){Text("使用该位置")}
  }
 }
}
