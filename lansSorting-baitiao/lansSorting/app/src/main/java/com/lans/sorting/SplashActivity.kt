package com.lans.sorting

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lans.particleview.ParticleView


class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
//        window.statusBarColor = ContextCompat.getColor(this,R.color.tool_bar)
        window.statusBarColor = Color.parseColor("#2E2E2E")
         val mPvGithub:ParticleView =  findViewById(R.id.pv_bldbuy)
        mPvGithub.startAnim()
        mPvGithub.setOnParticleAnimListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }


    }


}