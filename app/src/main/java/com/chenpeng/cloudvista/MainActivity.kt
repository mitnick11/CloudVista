package com.chenpeng.cloudvista


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import java.util.ArrayDeque

class MainActivity : AppCompatActivity() {

    private lateinit var ivScenery: ImageView
    private lateinit var btnNext: Button
    private lateinit var btnSave: Button
    private lateinit var btnMyGallery: Button

    private var currentUrl: String = ""
    private val urlQueue = ArrayDeque<String>()     //双端队列：用来做缓冲池

    //  优化1：把缓冲数量从 5 改成 3，减轻网络压力
    private val BUFFER_SIZE = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ivScenery = findViewById(R.id.ivScenery)
        btnNext = findViewById(R.id.btnNext)
        btnSave = findViewById(R.id.btnSave)
        btnMyGallery = findViewById(R.id.btnMyGallery)

        initBuffer()

        btnNext.setOnClickListener { showNextImage() }
        btnSave.setOnClickListener { saveToFavorites(currentUrl) }
        btnMyGallery.setOnClickListener {
            startActivity(Intent(this, GalleryActivity::class.java))
        }
    }

    private fun initBuffer() {
        // 1. 优先加载第一张
        currentUrl = generateUrl()
        loadImageToView(currentUrl)

        // 优化2：延迟 2秒 再开始预加载后面的
        // 这样能保证第一张图有全部的网速
        ivScenery.postDelayed({
            repeat(BUFFER_SIZE) {
                val nextUrl = generateUrl()
                urlQueue.add(nextUrl)
                preloadImage(nextUrl)
            }
        }, 2000)
    }

    private fun showNextImage() {
        if (urlQueue.isEmpty()) {
            val tempUrl = generateUrl()
            loadImageToView(tempUrl)
        } else {
            //消费者：直接从队头拿一张已经下载好的图显示
            val readyUrl = urlQueue.removeFirst()
            currentUrl = readyUrl
            loadImageToView(readyUrl)

            //生产者：立刻生成一个新的URL，加入队尾
            val newUrl = generateUrl()
            urlQueue.add(newUrl)
            //补货：告诉Glide去下载这张新图
            preloadImage(newUrl)
        }
    }

    private fun loadImageToView(url: String) {
        Glide.with(this)
            .load(url)
            .transition(DrawableTransitionOptions.withCrossFade(200))
            .placeholder(android.R.color.darker_gray) // 加载中显示灰色
            .error(android.R.drawable.stat_notify_error) //加载失败显示一个小红叉或感叹号
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(ivScenery)
    }

    private fun preloadImage(url: String) {
        Glide.with(this)
            .load(url)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .preload()
    }

    private fun generateUrl(): String {
        // 这里的 randomSeed 保证了每次生成的数字不一样
        val randomSeed = (1..100000).random()
        return "https://picsum.photos/seed/$randomSeed/1080/1920"
    }

    private fun saveToFavorites(url: String) {
        //打开名为 "MyFavs" 的小型数据库
        val sharedPref = getSharedPreferences("MyFavs", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        //生成 Key（用当前时间戳，保证不重复）
        val key = System.currentTimeMillis().toString()
        //写入数据：Key是时间，Value是网址
        editor.putString(key, url)
        editor.apply()          //提交保存
        Toast.makeText(this, "收藏成功！", Toast.LENGTH_SHORT).show()
    }
}