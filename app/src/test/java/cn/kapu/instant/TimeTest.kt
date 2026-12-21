package cn.kapu.instant
import org.junit.Test
import org.junit.Assert.assertEquals
import org.json.JSONObject
import java.time.*

class TimeTest{
 private val t=1800000000000L
 private val base=LocalDateTime.parse("2026-12-31T23:59:50")
 private val config=Options().change("base",base.toString()).change("start",t)
 @Test fun system(){assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(t),ZoneId.systemDefault()),config.time(t))}
 @Test fun fixed(){assertEquals(base,config.change("mode",2).time(t+3600000))}
 @Test fun advance(){assertEquals(LocalDateTime.parse("2027-01-01T00:00:20"),config.change("mode",1).time(t+30000))}
 @Test fun restore(){
  val saved=config.change("mode",1).change("manual",true).change("place","深圳市").j.toString()
  val restored=Options(JSONObject(saved))
  assertEquals(base.plusMinutes(30),restored.time(t+1800000))
  assertEquals("深圳市",restored.s("place"))
 }
}
