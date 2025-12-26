package com.chenpeng.cloudvista

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class GalleryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        val container = findViewById<LinearLayout>(R.id.container)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnClear = findViewById<Button>(R.id.btnClear)

        // 1. 返回按钮逻辑
        btnBack.setOnClickListener {
            finish() // 关闭当前页面，返回上一页
        }

        // 2. 清空按钮逻辑
        btnClear.setOnClickListener {
            //打开数据库
            val sharedPref = getSharedPreferences("MyFavs", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply() // 删掉本地存的所有数据
            container.removeAllViews() // 删掉界面上显示的图片
            Toast.makeText(this, "收藏夹已清空", Toast.LENGTH_SHORT).show()
        }

        // 3. 加载图片逻辑
        val sharedPref = getSharedPreferences("MyFavs", Context.MODE_PRIVATE)
        val allEntries = sharedPref.all

        if (allEntries.isEmpty()) {
            Toast.makeText(this, "暂时没有收藏哦", Toast.LENGTH_SHORT).show()
        }

        //遍历数据（有多少条数据，就循环多少次）
        for ((_, value) in allEntries) {
            val url = value.toString()      //拿到图片网址
            val imageView = ImageView(this) //凭空造一个 ImageView 对象
            //给这个新图片设置布局参数：高度、宽度
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                800
            )
            params.setMargins(0, 0, 0, 40)    //设置下边距
            imageView.layoutParams = params
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP

            //用 Glide 下载图片并贴上去
            Glide.with(this).load(url).into(imageView)
            container.addView(imageView)       //把造好的图片，塞进 XML 里的那个空容器里
        }
    }
}