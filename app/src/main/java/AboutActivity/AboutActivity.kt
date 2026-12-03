
package com.example.duitmate

    import android.os.Bundle
    import android.widget.Button
    import android.widget.TextView
    import android.content.Intent
    import android.net.Uri
    import androidx.appcompat.app.AppCompatActivity

    class AboutActivity : AppCompatActivity() {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.mainactivity3)

            val tvGithub = findViewById<TextView>(R.id.tvGithub)
            val btnBack = findViewById<Button>(R.id.btnBackAbout)

            tvGithub.setOnClickListener {
                val githubUrl = "https://github.com/2025238318-dev/DuitMate"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl))
                startActivity(intent)
            }

            btnBack.setOnClickListener {
                finish()
            }
        }
    }