package cn.kapu.instant
import android.content.*
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.time.LocalDateTime
import kotlin.math.*

fun Context.photo(file:File,opts:Options,ratio:Float,time:LocalDateTime,address:String):Uri {
 val exif=ExifInterface(file)
 val info=BitmapFactory.Options().apply{inJustDecodeBounds=true}
 BitmapFactory.decodeFile(file.path,info)
 val limit=listOf(4096,2560,1600)[opts.i("quality")]
 info.inJustDecodeBounds=false
 while(max(info.outWidth,info.outHeight)/info.inSampleSize.coerceAtLeast(1)>limit*1.5)info.inSampleSize=info.inSampleSize.coerceAtLeast(1)*2
 val raw=requireNotNull(BitmapFactory.decodeFile(file.path,info))
 val swap=exif.rotationDegrees%180!=0
 val width=(if(swap)raw.height else raw.width).toFloat()
 val height=(if(swap)raw.width else raw.height).toFloat()
 val cropW=min(width,height*ratio)
 val cropH=cropW/ratio
 val factor=min(1f,limit/max(cropW,cropH))
 val bmp=Bitmap.createBitmap((cropW*factor).roundToInt(),(cropH*factor).roundToInt(),Bitmap.Config.ARGB_8888)
 val c=Canvas(bmp)
 c.save()
 c.translate(bmp.width/2f,bmp.height/2f)
 c.scale(factor,factor)
 c.rotate(exif.rotationDegrees.toFloat())
 if(exif.isFlipped)c.scale(-1f,1f)
 c.drawBitmap(raw,-raw.width/2f,-raw.height/2f,Paint(Paint.FILTER_BITMAP_FLAG))
 c.restore()
 raw.recycle()
 stamp(c,opts,time,address)
 val id=System.currentTimeMillis()
 fun save(original:Boolean):Uri{
  val name="Kapu_"+id+(if(original)"_original" else "")+".jpg"
  val values=ContentValues().apply{
   put("_display_name",name);put("mime_type","image/jpeg")
   put("datetaken",id)
   if(Build.VERSION.SDK_INT>=29){
    put("relative_path","Pictures/Kapu");put("is_pending",1)
   }else{
    val dir=File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),"Kapu")
    dir.mkdirs()
    put("_data",File(dir,name).path)
   }
  }
  val cr=contentResolver
  val uri=requireNotNull(cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,values))
  try{
   requireNotNull(cr.openOutputStream(uri)).use{ out->
    if(original)file.inputStream().use{it.copyTo(out)}
    else check(bmp.compress(Bitmap.CompressFormat.JPEG,listOf(96,91,85)[opts.i("quality")],out))
   }
   if(!original)cr.openFileDescriptor(uri,"rw")?.use{fd->
    val target=ExifInterface(fd.fileDescriptor)
    for(key in listOf("Make","Model","DateTime","DateTimeOriginal","DateTimeDigitized","OffsetTimeOriginal","ExposureTime","FNumber","FocalLength","PhotographicSensitivity","Flash","WhiteBalance","LensModel","SubSecTimeOriginal")){
     exif.getAttribute(key)?.let{target.setAttribute(key,it)}
    }
    target.saveAttributes()
   }
   if(Build.VERSION.SDK_INT>=29)cr.update(uri,ContentValues().apply{put("is_pending",0)},null,null)
   return uri
  }catch(e:Exception){cr.delete(uri,null,null);throw e}
 }
 if(opts.b("original"))save(true)
 return save(false).also{bmp.recycle()}
}
