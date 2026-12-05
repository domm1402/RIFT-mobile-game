package com.dom1402.rift
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/** Entirely native Kotlin/Android Canvas gameplay. No WebView or web assets. */
class RiftGameView(context: Context) : View(context) {
    private enum class Screen { MENU, RUN, PAUSE, RESULT, HANGAR, SETTINGS }
    private enum class Pickup { SHARD, SHIELD, SLOW }
    private data class Hazard(var y: Float, val lane: Int, var angle: Float, val spin: Float)
    private data class Drop(var y: Float, val lane: Int, val kind: Pickup)
    private val prefs = context.getSharedPreferences("rift_native", Context.MODE_PRIVATE)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val type = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD) }
    private val random = Random(System.currentTimeMillis())
    private val hazards = mutableListOf<Hazard>()
    private val drops = mutableListOf<Drop>()
    private val stars = Array(100) { floatArrayOf(random.nextFloat(), random.nextFloat(), .5f + random.nextFloat() * 1.5f) }
    private val colors = intArrayOf(0xFF50E8FF.toInt(),0xFFFF70C8.toInt(),0xFFFFC45C.toInt(),0xFFB28AFF.toInt(),0xFF70FFB5.toInt(),0xFFF4F7FF.toInt())
    private val names = arrayOf("NEON","PULSE","SOLAR","VOID","MINT","POLAR")
    private val costs = intArrayOf(0,80,160,260,400,600)
    private var unlocked = (prefs.getStringSet("owned", setOf("0")) ?: setOf("0")).toMutableSet()
    private var selected = prefs.getInt("skin",0).coerceIn(0,5)
    private var shards = prefs.getInt("shards",0)
    private var best = prefs.getInt("best",0)
    private var totalRuns = prefs.getInt("runs",0)
    private var soundOn = prefs.getBoolean("sound",true)
    private var reducedMotion = prefs.getBoolean("reduced",false)
    private var screen = Screen.MENU
    private var lane = 0
    private var score = 0
    private var combo = 0
    private var elapsed = 0f
    private var spawn = 0f
    private var scoreClock = 0f
    private var shield = 0f
    private var slow = 0f
    private var dailyRun = false
    private var lastFrame = 0L
    private var active = true
    private var widthPx = 0f
    private var heightPx = 0f
    private var tone: ToneGenerator? = try { ToneGenerator(AudioManager.STREAM_MUSIC,35) } catch (_: Exception) { null }

    init { isFocusable = true; postInvalidateOnAnimation() }
    fun pauseForLifecycle() { if (screen == Screen.RUN) screen = Screen.PAUSE; active = false }
    fun resumeForLifecycle() { active = true; lastFrame = SystemClock.uptimeMillis(); postInvalidateOnAnimation() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        widthPx = width.toFloat(); heightPx = height.toFloat()
        if (widthPx <= 0f || heightPx <= 0f) return
        val now = SystemClock.uptimeMillis()
        val dt = if (lastFrame == 0L) 0f else min(.04f,(now-lastFrame)/1000f)
        lastFrame = now
        if (active && screen == Screen.RUN) update(dt)
        drawSpace(canvas)
        when(screen) {
            Screen.MENU -> drawMenu(canvas)
            Screen.RUN -> drawRun(canvas)
            Screen.PAUSE -> { drawRun(canvas); overlay(canvas,"PAUSED","Tap to continue","RESUME") }
            Screen.RESULT -> { drawRun(canvas); overlay(canvas,"RIFT COLLAPSED","SCORE  $score     BEST  $best","RETRY") }
            Screen.HANGAR -> drawHangar(canvas)
            Screen.SETTINGS -> drawSettings(canvas)
        }
        if (active) postInvalidateOnAnimation()
    }

    private fun laneX(value:Int) = widthPx * if(value==0) .30f else .70f
    private fun beginRun(daily:Boolean) {
        dailyRun=daily; lane=0; score=0; combo=0; elapsed=0f; spawn=0f; scoreClock=0f; shield=0f; slow=0f
        hazards.clear(); drops.clear(); screen=Screen.RUN; beep(1)
    }
    private fun update(frame:Float) {
        val dt=frame * if(slow>0f) .55f else 1f
        elapsed+=dt; spawn+=dt; shield=max(0f,shield-dt); slow=max(0f,slow-dt)
        val speed=heightPx*(.43f+min(.40f,elapsed*.003f))*dt
        hazards.forEach { it.y+=speed; it.angle+=it.spin*dt }
        drops.forEach { it.y+=speed }
        hazards.removeAll { it.y>heightPx+80f }; drops.removeAll { it.y>heightPx+60f }
        if(spawn>=max(.52f,1.12f-elapsed*.0035f)) {
            spawn=0f
            val danger=random.nextInt(2)
            hazards+=Hazard(-70f,danger,0f,if(random.nextBoolean()) 1.5f else -1.5f)
            if(random.nextFloat()<.78f) drops+=Drop(-145f,1-danger,Pickup.SHARD)
            if(random.nextFloat()<.15f) drops+=Drop(-235f,random.nextInt(2),if(random.nextBoolean()) Pickup.SHIELD else Pickup.SLOW)
        }
        val py=heightPx*.78f
        val collision=hazards.filter { it.lane==lane && it.y in (py-34f..py+34f) }
        if(collision.isNotEmpty()) {
            if(shield>0f) { shield=0f; hazards.removeAll(collision.toSet()); beep(2) }
            else { finishRun(); return }
        }
        val caught=drops.filter { it.lane==lane && it.y in (py-42f..py+42f) }
        caught.forEach {
            when(it.kind) {
                Pickup.SHARD -> { shards++; combo++; score+=10+min(40,combo*2); beep(1) }
                Pickup.SHIELD -> { shield=8f; beep(2) }
                Pickup.SLOW -> { slow=5f; beep(2) }
            }
        }
        drops.removeAll(caught.toSet())
        scoreClock += dt
        while (scoreClock >= .125f) { score++; scoreClock -= .125f }
    }
    private fun finishRun() {
        screen=Screen.RESULT; totalRuns++; if(score>best) best=score
        prefs.edit().putInt("best",best).putInt("shards",shards).putInt("runs",totalRuns).apply(); beep(3)
    }
    private fun beep(kind:Int) {
        if(!soundOn) return
        try { tone?.startTone(when(kind) { 1->ToneGenerator.TONE_PROP_BEEP; 2->ToneGenerator.TONE_PROP_ACK; else->ToneGenerator.TONE_PROP_NACK },65) } catch (_:Exception) {}
    }
    private fun drawSpace(c:Canvas) {
        paint.shader=LinearGradient(0f,0f,widthPx,heightPx,intArrayOf(0xFF050817.toInt(),0xFF100D2A.toInt(),0xFF061522.toInt()),null,Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,widthPx,heightPx,paint); paint.shader=null
        val drift=if(reducedMotion) 0f else elapsed*20f
        stars.forEach { s ->
            val y=(s[1]*heightPx+drift*s[2])%heightPx
            paint.color=Color.argb((75+s[2]*65).toInt().coerceIn(0,170),130,210,255)
            c.drawCircle(s[0]*widthPx,y,s[2],paint)
        }
        paint.color=0x2260CFFF.toInt(); paint.strokeWidth=2f
        c.drawLine(widthPx/2f,0f,widthPx/2f,heightPx,paint)
        for(i in 0..1) {
            val x=laneX(i); paint.color=0x3360DFFF.toInt(); c.drawLine(x,heightPx*.12f,x,heightPx*.92f,paint)
            paint.color=0x1260DFFF.toInt(); c.drawCircle(x,heightPx*.5f,widthPx*.19f,paint)
        }
    }
    private fun drawRun(c:Canvas) {
        hazards.forEach { h ->
            val x=laneX(h.lane); val r=widthPx*.105f
            paint.style=Paint.Style.STROKE; paint.strokeWidth=13f; paint.color=0x66FF477F; c.drawCircle(x,h.y,r,paint)
            paint.color=0xFFFF568D.toInt(); paint.strokeWidth=5f
            c.save(); c.rotate(Math.toDegrees(h.angle.toDouble()).toFloat(),x,h.y)
            c.drawArc(x-r,h.y-r,x+r,h.y+r,-55f,110f,false,paint); c.drawLine(x-r*.78f,h.y,x+r*.78f,h.y,paint)
            c.restore(); paint.style=Paint.Style.FILL
        }
        drops.forEach { d ->
            val x=laneX(d.lane); val color=when(d.kind) { Pickup.SHARD->0xFF55EFFF.toInt(); Pickup.SHIELD->0xFF72FFAD.toInt(); Pickup.SLOW->0xFFB88AFF.toInt() }
            paint.color=Color.argb(55,Color.red(color),Color.green(color),Color.blue(color)); c.drawCircle(x,d.y,25f,paint); paint.color=color
            if(d.kind==Pickup.SHARD) { val path=Path().apply { moveTo(x,d.y-13); lineTo(x+10,d.y); lineTo(x,d.y+13); lineTo(x-10,d.y); close() }; c.drawPath(path,paint) }
            else { c.drawCircle(x,d.y,12f,paint); paint.color=0xFF071020.toInt(); c.drawCircle(x,d.y,5f,paint) }
        }
        val px=laneX(lane); val py=heightPx*.78f; val color=colors[selected]
        paint.color=Color.argb(65,Color.red(color),Color.green(color),Color.blue(color)); c.drawCircle(px,py,43f,paint)
        paint.color=color; c.drawCircle(px,py,21f,paint); paint.color=Color.WHITE; c.drawCircle(px-6f,py-6f,5f,paint)
        if(shield>0f) { paint.style=Paint.Style.STROKE; paint.strokeWidth=4f; paint.color=0xFF72FFAD.toInt(); c.drawCircle(px,py,36f,paint); paint.style=Paint.Style.FILL }
        label(c,"SCORE  $score",26f,52f,22f,Color.WHITE,Paint.Align.LEFT)
        label(c,"BEST  $best",widthPx-26f,52f,15f,0xFF9EB5D4.toInt(),Paint.Align.RIGHT)
        label(c,"◆ $shards",26f,83f,16f,0xFF62EFFF.toInt(),Paint.Align.LEFT)
        if(combo>1) label(c,"COMBO x$combo",widthPx/2f,112f,16f,0xFFFFD36A.toInt(),Paint.Align.CENTER)
        label(c,"Ⅱ",widthPx-30f,100f,27f,Color.WHITE,Paint.Align.CENTER)
        label(c,"TAP LEFT / RIGHT TO SHIFT",widthPx/2f,heightPx-30f,11f,0xFF7793B6.toInt(),Paint.Align.CENTER)
    }
    private fun drawMenu(c:Canvas) {
        label(c,"R I F T",widthPx/2f,heightPx*.24f,58f,0xFF67E9FF.toInt(),Paint.Align.CENTER)
        label(c,"NATIVE ORBITAL SURVIVAL",widthPx/2f,heightPx*.24f+36f,12f,0xFF8BA9CC.toInt(),Paint.Align.CENTER)
        label(c,"BEST  $best       SHARDS  $shards",widthPx/2f,heightPx*.39f,15f,Color.WHITE,Paint.Align.CENTER)
        button(c,"START RUN",heightPx*.49f); button(c,"DAILY RIFT",heightPx*.58f); button(c,"HANGAR",heightPx*.67f); button(c,"SETTINGS",heightPx*.76f)
        label(c,"TWO LANES. ONE CHANCE. KEEP MOVING.",widthPx/2f,heightPx*.9f,10f,0xFF7187A8.toInt(),Paint.Align.CENTER)
    }
    private fun overlay(c:Canvas,title:String,subtitle:String,action:String) {
        paint.color=0xD0030614.toInt(); c.drawRect(0f,0f,widthPx,heightPx,paint)
        label(c,title,widthPx/2f,heightPx*.39f,32f,0xFF70EFFF.toInt(),Paint.Align.CENTER)
        label(c,subtitle,widthPx/2f,heightPx*.47f,15f,Color.WHITE,Paint.Align.CENTER)
        button(c,action,heightPx*.58f); if(screen==Screen.RESULT) button(c,"MAIN MENU",heightPx*.69f)
    }
    private fun drawHangar(c:Canvas) {
        label(c,"HANGAR",widthPx/2f,heightPx*.14f,34f,0xFF70EFFF.toInt(),Paint.Align.CENTER)
        label(c,"SHARDS  $shards",widthPx/2f,heightPx*.20f,15f,Color.WHITE,Paint.Align.CENTER)
        names.forEachIndexed { i,name ->
            val cy=heightPx*(.31f+i*.085f); paint.color=if(i==selected) 0xFF17445A.toInt() else 0xFF111C35.toInt()
            c.drawRoundRect(RectF(widthPx*.12f,cy-27f,widthPx*.88f,cy+27f),14f,14f,paint)
            paint.color=colors[i]; c.drawCircle(widthPx*.22f,cy,12f,paint)
            label(c,name,widthPx*.34f,cy+5f,14f,Color.WHITE,Paint.Align.LEFT)
            val status=if(unlocked.contains(i.toString())) { if(i==selected) "EQUIPPED" else "SELECT" } else costs[i].toString()+" ◆"
            label(c,status,widthPx*.82f,cy+5f,12f,0xFF8FEFFF.toInt(),Paint.Align.RIGHT)
        }
        label(c,"TAP A SKIN TO SELECT OR UNLOCK",widthPx/2f,heightPx*.88f,10f,0xFF8BA9CC.toInt(),Paint.Align.CENTER)
        button(c,"BACK",heightPx*.95f)
    }
    private fun drawSettings(c:Canvas) {
        label(c,"SETTINGS",widthPx/2f,heightPx*.2f,35f,0xFF70EFFF.toInt(),Paint.Align.CENTER)
        button(c,"SOUND  "+(if(soundOn) "ON" else "OFF"),heightPx*.42f)
        button(c,"REDUCED MOTION  "+(if(reducedMotion) "ON" else "OFF"),heightPx*.54f)
        label(c,"RUNS  $totalRuns",widthPx/2f,heightPx*.68f,14f,Color.WHITE,Paint.Align.CENTER)
        button(c,"BACK",heightPx*.82f)
    }
    private fun button(c:Canvas,value:String,cy:Float) {
        paint.color=0xFF17364F.toInt(); c.drawRoundRect(RectF(widthPx*.16f,cy-27f,widthPx*.84f,cy+27f),15f,15f,paint)
        paint.color=0xFF4BDFFF.toInt(); paint.style=Paint.Style.STROKE; paint.strokeWidth=1.4f
        c.drawRoundRect(RectF(widthPx*.16f,cy-27f,widthPx*.84f,cy+27f),15f,15f,paint); paint.style=Paint.Style.FILL
        label(c,value,widthPx/2f,cy+6f,15f,Color.WHITE,Paint.Align.CENTER)
    }
    private fun label(c:Canvas,value:String,x:Float,y:Float,size:Float,color:Int,align:Paint.Align) {
        type.textSize=size; type.color=color; type.textAlign=align; c.drawText(value,x,y,type)
    }
    override fun onTouchEvent(event:MotionEvent):Boolean {
        if(event.action!=MotionEvent.ACTION_UP) return true
        val x=event.x; val y=event.y
        when(screen) {
            Screen.MENU -> when {
                y in heightPx*.45f..heightPx*.535f -> beginRun(false)
                y in heightPx*.535f..heightPx*.625f -> beginRun(true)
                y in heightPx*.625f..heightPx*.715f -> screen=Screen.HANGAR
                y in heightPx*.715f..heightPx*.81f -> screen=Screen.SETTINGS
            }
            Screen.RUN -> if(y<140f && x>widthPx*.72f) screen=Screen.PAUSE else lane=if(x<widthPx/2f) 0 else 1
            Screen.PAUSE -> if(y in heightPx*.53f..heightPx*.64f) screen=Screen.RUN else screen=Screen.MENU
            Screen.RESULT -> when {
                y in heightPx*.53f..heightPx*.64f -> beginRun(dailyRun)
                y in heightPx*.64f..heightPx*.75f -> screen=Screen.MENU
            }
            Screen.HANGAR -> {
                if(y>heightPx*.9f) screen=Screen.MENU
                else names.indices.forEach { i ->
                    val cy=heightPx*(.31f+i*.085f)
                    if(y in (cy-30f)..(cy+30f)) {
                        if(!unlocked.contains(i.toString()) && shards>=costs[i]) { shards-=costs[i]; unlocked.add(i.toString()) }
                        if(unlocked.contains(i.toString())) selected=i
                        prefs.edit().putInt("shards",shards).putInt("skin",selected).putStringSet("owned",unlocked).apply()
                    }
                }
            }
            Screen.SETTINGS -> when {
                y in heightPx*.37f..heightPx*.48f -> { soundOn=!soundOn; prefs.edit().putBoolean("sound",soundOn).apply() }
                y in heightPx*.49f..heightPx*.60f -> { reducedMotion=!reducedMotion; prefs.edit().putBoolean("reduced",reducedMotion).apply() }
                y>heightPx*.76f -> screen=Screen.MENU
            }
        }
        invalidate(); return true
    }
    override fun onDetachedFromWindow() { tone?.release(); tone=null; super.onDetachedFromWindow() }
}
