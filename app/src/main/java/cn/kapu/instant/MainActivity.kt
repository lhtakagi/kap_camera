package cn.kapu.instant
import android.Manifest.permission.*
import android.content.*
import android.content.pm.PackageManager
import android.location.*
import android.net.Uri
import android.os.*
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.camera.core.*
import androidx.camera.view.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import java.io.File
import java.util.Locale
import org.json.JSONObject

val gold=Color(0xffffb633)
val ink=Color(0xff101113)
val panel=Color(0xff202226)
val theme=darkColorScheme(primary=gold,background=ink,surface=panel,onPrimary=Color.Black)
class MainActivity:ComponentActivity(),LocationListener{
 val prefs by lazy{getSharedPreferences("kapu",0)}
 var options by mutableStateOf(Options())
 var draft by mutableStateOf(Options())
 var auto by mutableStateOf("正在定位…")
 var point by mutableStateOf(39.9042 to 116.4074)
 var page by mutableIntStateOf(0)
 var access by mutableStateOf(false)
 var busy by mutableStateOf(false)
 var countdown by mutableIntStateOf(0)
 var last:Uri?=null
 val lm by lazy{getSystemService(LocationManager::class.java)!!}
 lateinit var controller:LifecycleCameraController
 fun allowed(key:String)=checkSelfPermission(key)==PackageManager.PERMISSION_GRANTED
 fun msg(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
 fun commit(o:Options){
  options=o
  prefs.edit().putString("config",o.j.toString()).apply()
 }
 fun address(o:Options)=if(o.b("manual"))o.s("place") else auto
 val ask=registerForActivityResult(RequestMultiplePermissions()){refresh()}
 fun request(){
  val list=mutableListOf(CAMERA)
  if(!options.b("manual") && options.b("address",true))list.addAll(listOf(ACCESS_COARSE_LOCATION,ACCESS_FINE_LOCATION))
  if(Build.VERSION.SDK_INT<29)list.add(WRITE_EXTERNAL_STORAGE)
  ask.launch(list.toTypedArray())
 }
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  options=Options(JSONObject(prefs.getString("config","{}")!!))
  last=prefs.getString("last",null)?.let{Uri.parse(it)}
  controller=LifecycleCameraController(this)
  controller.setEnabledUseCases(CameraController.IMAGE_CAPTURE)
  setContent{MaterialTheme(colorScheme=cn.kapu.instant.theme){
   Surface(Modifier.fillMaxSize(),color=ink,contentColor=Color.White){
   Box(Modifier.fillMaxSize().safeDrawingPadding()){
    BackHandler(page!=0){page=if(page==2)1 else 0}
    when(page){
     0->Camera()
     1->Settings()
     2->MapPicker()
    }
   }
  }}}
  if(!prefs.contains("asked")){
   prefs.edit().putBoolean("asked",true).apply()
   request()
  }
 }
 override fun onResume(){super.onResume();refresh()}
 override fun onPause(){lm.removeUpdates(this);super.onPause()}
 @Suppress("MissingPermission")
 fun refresh(){
  access=allowed(CAMERA)
  lm.removeUpdates(this)
  if(options.b("manual") || !options.b("address",true))return
  if(!allowed(ACCESS_COARSE_LOCATION)){auto="未授权定位";return}
  val providers=lm.getProviders(true).filter{it=="network" || it=="gps" || it=="fused"}
  auto=if(providers.isEmpty())"请开启定位" else "正在定位…"
  providers.mapNotNull{runCatching{lm.getLastKnownLocation(it)}.getOrNull()}
   .filter{SystemClock.elapsedRealtimeNanos()-it.elapsedRealtimeNanos<120000000000L}
   .maxByOrNull{it.elapsedRealtimeNanos}?.let{onLocationChanged(it)}
  providers.forEach{runCatching{lm.requestLocationUpdates(it,15000,20f,this)}}
 }
 override fun onProviderEnabled(p:String){refresh()}
 override fun onProviderDisabled(p:String){refresh()}
 override fun onStatusChanged(p:String?,s:Int,b:Bundle?){}
 override fun onLocationChanged(l:Location){
  val pos=l.latitude to l.longitude
  point=pos
  auto=coords(pos)
  lifecycleScope.launch{val name=reverse(pos);if(point==pos)auto=name}
 }
 fun openSettings(){draft=options;page=1}
 fun shoot(ratio:Float){
  if(busy)return
  if(Build.VERSION.SDK_INT<29&&!allowed(WRITE_EXTERNAL_STORAGE)){request();return}
  busy=true
  lifecycleScope.launch{
   val o=options
   for(n in listOf(0,3,5,10)[o.i("timer")] downTo 1){countdown=n;delay(1000)}
   countdown=0
   val place=address(o)
   if(!o.b("manual")&&o.b("address",true)&&place in listOf("未授权定位","正在定位…","请开启定位")){
    msg("尚未获取地址，请稍候或在设置中输入、关闭地址");busy=false;return@launch
   }
   val t=o.time()
   val temp=File(cacheDir,"shot.jpg")
   try{
    controller.takePicture(ImageCapture.OutputFileOptions.Builder(temp).build(),ContextCompat.getMainExecutor(this@MainActivity),object:ImageCapture.OnImageSavedCallback{
     override fun onError(e:ImageCaptureException){busy=false;temp.delete();msg("拍摄失败，请重试")}
     override fun onImageSaved(r:ImageCapture.OutputFileResults){
      lifecycleScope.launch{
       try{
        last=withContext(Dispatchers.IO){photo(temp,o,ratio,t,place)}
        prefs.edit().putString("last",last.toString()).apply()
        msg("已保存到相册 · Kapu")
       }catch(e:Throwable){msg("保存失败，请检查空间或降低画质")}
       finally{temp.delete();busy=false}
      }
     }
    })
   }catch(e:Exception){busy=false;msg("相机尚未就绪")}
  }
 }
 @Composable fun Camera(){
  var front by remember{mutableStateOf(controller.cameraSelector==CameraSelector.DEFAULT_FRONT_CAMERA)}
  var flash by remember{mutableIntStateOf(0)}
  var zone by remember{mutableStateOf(IntSize.Zero)}
  val o=options
  val preview=remember{PreviewView(this).apply{implementationMode=PreviewView.ImplementationMode.COMPATIBLE}}
  DisposableEffect(access){
   if(access)runCatching{
    preview.controller=controller
    controller.bindToLifecycle(this@MainActivity)
   }.onFailure{msg("无法启动相机")}
   onDispose{preview.controller=null;controller.unbind()}
  }
  SideEffect{controller.imageCaptureFlashMode=listOf(ImageCapture.FLASH_MODE_OFF,ImageCapture.FLASH_MODE_AUTO,ImageCapture.FLASH_MODE_ON)[flash]}
  BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black)){
   val wide=maxWidth>maxHeight
   val ratio=listOf(.75f,1f,9f/16)[o.i("ratio")].let{if(wide)1f/it else it}
   Column(Modifier.fillMaxSize().padding(end=if(wide)100.dp else 0.dp),horizontalAlignment=Alignment.CenterHorizontally){
    Row(Modifier.fillMaxWidth().height(48.dp),Arrangement.SpaceEvenly,Alignment.CenterVertically){
     TextButton(enabled=!busy,onClick={flash=(flash+1)%3}){Text(listOf("闪光关","自动闪光","闪光开")[flash])}
     TextButton(enabled=!busy,onClick={commit(o.change("ratio",(o.i("ratio")+1)%3))}){Text(listOf("3:4","1:1","9:16")[o.i("ratio")])}
     TextButton(enabled=!busy,onClick={openSettings()}){Text("⚙  设置")}
    }
    Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){
     if(!access)Button(onClick={request()}){Text("授权使用相机")}
     else Box(Modifier.aspectRatio(ratio).onSizeChanged{zone=it}){
      AndroidView(factory={preview},modifier=Modifier.fillMaxSize())
      var tick by remember{mutableLongStateOf(System.currentTimeMillis())}
      LaunchedEffect(Unit){while(true){tick=System.currentTimeMillis();delay(500)}}
      var range by remember{mutableStateOf(1f to 1f)}
      Canvas(Modifier.fillMaxSize()){range=stamp(drawContext.canvas.nativeCanvas,o,o.time(tick),address(o),size.width,size.height)}
      Box(Modifier.offset{IntOffset((range.first*o.f("x",0f)).toInt(),(range.second*o.f("y",1f)).toInt())}
       .size(with(androidx.compose.ui.platform.LocalDensity.current){(zone.width-range.first).coerceAtLeast(1f).toDp()},
             with(androidx.compose.ui.platform.LocalDensity.current){(zone.height-range.second).coerceAtLeast(1f).toDp()})
       .clickable(enabled=!busy){openSettings()}.pointerInput(busy){
       if(!busy)detectDragGesturesAfterLongPress(onDragEnd={commit(options)}){_,d->
        options=options.change("x",(options.f("x",0f)+d.x/range.first).coerceIn(0f,1f)).change("y",(options.f("y",1f)+d.y/range.second).coerceIn(0f,1f))
       }
      })
      if(countdown>0)Text("$countdown",Modifier.align(Alignment.Center),color=Color.White,fontSize=58.sp)
     }
    }
    if(!wide)Spacer(Modifier.height(110.dp))
   }

   val bar=if(wide)Modifier.align(Alignment.CenterEnd).width(100.dp).fillMaxHeight() else Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(110.dp)
   val gallery:@Composable ()->Unit={
    TextButton(onClick={
     runCatching{
      startActivity(if(last!=null)Intent(Intent.ACTION_VIEW).setDataAndType(last,"image/jpeg").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        else Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY))
     }.onFailure{msg("请在系统相册中查看 Kapu")}
    }){Text("相册")}
   }
   val shutter:@Composable ()->Unit={
    Box(Modifier.size(74.dp).border(3.dp,gold,CircleShape).padding(6.dp).background(if(busy)gold else Color.White,CircleShape)
      .clickable(enabled=access&&!busy&&zone.width>0){shoot(zone.width.toFloat()/zone.height)},contentAlignment=Alignment.Center){
      if(busy)CircularProgressIndicator(color=ink)
    }
   }
   val flip:@Composable ()->Unit={
    TextButton(enabled=!busy&&access,onClick={
     val selector=if(front)CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
     runCatching{check(controller.hasCamera(selector));controller.cameraSelector=selector;front=!front}.onFailure{msg("该镜头不可用")}
    }){Text("切换")}
   }
   if(wide)Column(bar,Arrangement.SpaceEvenly,Alignment.CenterHorizontally){gallery();shutter();flip()}
   else Row(bar,Arrangement.SpaceEvenly,Alignment.CenterVertically){gallery();shutter();flip()}
  }
 }
}
